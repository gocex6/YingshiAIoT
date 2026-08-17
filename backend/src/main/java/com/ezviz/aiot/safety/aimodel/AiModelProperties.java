package com.ezviz.aiot.safety.aimodel;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-model")
public class AiModelProperties {

    /** Python AI 推理服务地址 */
    private String baseUrl = "http://localhost:8000";

    /** 是否启用本地模型检测 */
    private boolean enabled = true;

    /** 默认置信度阈值 */
    private double defaultConfidence = 0.5;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public double getDefaultConfidence() {
        return defaultConfidence;
    }

    public void setDefaultConfidence(double defaultConfidence) {
        this.defaultConfidence = defaultConfidence;
    }
}
