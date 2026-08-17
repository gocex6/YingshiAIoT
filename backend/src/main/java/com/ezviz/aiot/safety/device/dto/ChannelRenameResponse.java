package com.ezviz.aiot.safety.device.dto;

public record ChannelRenameResponse(
        String deviceSerial,
        Integer channelNo,
        String channelName
) {}