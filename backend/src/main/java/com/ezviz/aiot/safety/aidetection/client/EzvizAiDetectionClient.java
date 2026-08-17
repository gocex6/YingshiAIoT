package com.ezviz.aiot.safety.aidetection.client;

import com.fasterxml.jackson.databind.JsonNode;

public interface EzvizAiDetectionClient {

    JsonNode detect(String algorithmName, String image, String deviceSerial);

    default JsonNode detectFire(String image, String deviceSerial) {
        return detect("fire_smoke_detection", image, deviceSerial);
    }

    default JsonNode detectHelmet(String image, String deviceSerial) {
        return detect("helmet_detection", image, deviceSerial);
    }

    default JsonNode detectVest(String image, String deviceSerial) {
        return detect("refectives_clothes_detection", image, deviceSerial);
    }
}
