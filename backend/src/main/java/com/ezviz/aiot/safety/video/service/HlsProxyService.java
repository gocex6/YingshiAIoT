package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.ezviz.aiot.safety.video.dto.EzvizVideoAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class HlsProxyService {

    private static final Logger log = LoggerFactory.getLogger(HlsProxyService.class);
    private static final Pattern TS_URL_PATTERN = Pattern.compile("(https?://[^\\s,]+?\\.ts(?:\\?[^\\s,]*)?)");

    private final VideoService videoService;
    private final VideoSessionService videoSessionService;
    private final EzvizMediaClient mediaClient;
    private final EzvizDeviceClient deviceClient;

    public HlsProxyService(VideoService videoService, VideoSessionService videoSessionService,
                           EzvizMediaClient mediaClient, EzvizDeviceClient deviceClient) {
        this.videoService = videoService;
        this.videoSessionService = videoSessionService;
        this.mediaClient = mediaClient;
        this.deviceClient = deviceClient;
    }

    public String getProxiedPlaylist(Long pointId) {
        var point = videoService.findPointProjection(pointId);

        // Auto-disable encryption before fetching stream
        try {
            deviceClient.disableVideoEncryption(point.getDeviceSerial());
        } catch (Exception e) {
            log.debug("Encryption disable for {} (may already be off): {}", point.getDeviceSerial(), e.getMessage());
        }

        String accessCode = videoSessionService.getValidCodeByPointId(pointId);

        EzvizVideoAddress address = mediaClient.getLiveAddress(
                point.getDeviceSerial(),
                point.getChannelNo(),
                1,
                accessCode
        );

        String rawM3u8 = fetchUrl(address.url());
        return rewritePlaylist(rawM3u8, pointId);
    }

    public String getPlaybackProxiedPlaylist(Long pointId, String startTime, String endTime, int quality) {
        var point = videoService.findPointProjection(pointId);

        // Auto-disable encryption before fetching playback stream
        try {
            deviceClient.disableVideoEncryption(point.getDeviceSerial());
        } catch (Exception e) {
            log.debug("Encryption disable for {} (may already be off): {}", point.getDeviceSerial(), e.getMessage());
        }

        String accessCode = videoSessionService.getValidCodeByPointId(pointId);

        EzvizVideoAddress address;
        try {
            address = mediaClient.getCloudVodAddress(
                    point.getDeviceSerial(),
                    point.getChannelNo(),
                    startTime,
                    endTime
            );
        } catch (Exception vodEx) {
            log.warn("Cloud VOD proxy failed, fallback to v2: {}", vodEx.getMessage());
            address = mediaClient.getPlaybackAddress(
                    point.getDeviceSerial(),
                    point.getChannelNo(),
                    startTime,
                    endTime,
                    quality,
                    accessCode
            );
        }

        String rawM3u8 = fetchUrl(address.url());
        return rewritePlaylist(rawM3u8, pointId);
    }

    public StreamingResponseBody proxyTsSegment(Long pointId, String encodedUrl) {
        String tsUrl = new String(Base64.getUrlDecoder().decode(encodedUrl), StandardCharsets.UTF_8);
        return outputStream -> {
            try (InputStream in = URI.create(tsUrl).toURL().openStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    outputStream.write(buf, 0, n);
                }
            } catch (Exception e) {
                log.error("Failed to proxy TS segment for pointId={}", pointId, e);
                throw new BusinessException("HLS_PROXY_ERROR", "Failed to fetch video segment", HttpStatus.BAD_GATEWAY);
            }
        };
    }

    private String fetchUrl(String url) {
        try {
            try (InputStream in = URI.create(url).toURL().openStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            log.error("Failed to fetch HLS playlist from {}", url, e);
            throw new BusinessException("HLS_PROXY_ERROR", "Failed to fetch video stream", HttpStatus.BAD_GATEWAY);
        }
    }

    private String rewritePlaylist(String m3u8, Long pointId) {
        Matcher m = TS_URL_PATTERN.matcher(m3u8);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String tsUrl = m.group(1);
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(tsUrl.getBytes(StandardCharsets.UTF_8));
            m.appendReplacement(sb, "/api/video/stream/" + pointId + "/ts?u=" + encoded);
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
