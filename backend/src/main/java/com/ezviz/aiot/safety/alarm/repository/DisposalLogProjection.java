package com.ezviz.aiot.safety.alarm.repository;

import java.time.LocalDateTime;

public interface DisposalLogProjection {
    Long getId();
    String getActionType();
    String getActionNote();
    String getAttachmentJson();
    LocalDateTime getOperatedAt();
    String getOperatorName();
}
