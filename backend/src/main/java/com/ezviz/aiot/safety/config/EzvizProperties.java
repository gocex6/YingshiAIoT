package com.ezviz.aiot.safety.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ezviz")
public record EzvizProperties(
        String apiBaseUrl,
        String appKey,
        String appSecret,
        String accessToken,
        Boolean accessTokenFallbackEnabled,
        Integer liveProtocol,
        Integer playbackProtocol,
        String webhookSecret,
        String alarmListPath
) {

    public String resolvedApiBaseUrl() {
        if (apiBaseUrl == null || apiBaseUrl.isBlank()) {
            return "https://open.ys7.com";
        }
        return apiBaseUrl.replaceAll("/+$", "");
    }

    public boolean hasAccessToken() {
        return accessToken != null && !accessToken.isBlank();
    }

    public boolean hasAppCredentials() {
        return appKey != null && !appKey.isBlank() && appSecret != null && !appSecret.isBlank();
    }

    public boolean isAccessTokenFallbackEnabled() {
        return Boolean.TRUE.equals(accessTokenFallbackEnabled);
    }

    public int resolvedLiveProtocol() {
        return liveProtocol == null ? 2 : liveProtocol;
    }

    public int resolvedPlaybackProtocol() {
        return playbackProtocol == null ? 2 : playbackProtocol;
    }

    public boolean hasWebhookSecret() {
        return webhookSecret != null && !webhookSecret.isBlank();
    }

    public String resolvedAlarmListPath() {
        if (alarmListPath == null || alarmListPath.isBlank()) {
            return "/api/lapp/alarm/list";
        }
        return alarmListPath.startsWith("/") ? alarmListPath : "/" + alarmListPath;
    }
}
