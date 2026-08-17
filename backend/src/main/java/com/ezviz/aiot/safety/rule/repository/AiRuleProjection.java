package com.ezviz.aiot.safety.rule.repository;

import java.math.BigDecimal;

public interface AiRuleProjection {
    Long getId();
    String getPolicyCode();
    String getPolicyName();
    String getDetectType();
    BigDecimal getThreshold();
    String getAlarmLevel();
    Integer getCooldownSeconds();
    String getStatus();
    String getTargetType();
    Long getTargetId();
    String getTargetName();
}
