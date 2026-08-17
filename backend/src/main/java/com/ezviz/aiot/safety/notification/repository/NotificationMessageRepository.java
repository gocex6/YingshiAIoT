package com.ezviz.aiot.safety.notification.repository;

import com.ezviz.aiot.safety.notification.entity.NotificationMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationMessageRepository extends JpaRepository<NotificationMessageEntity, Long> {
    List<NotificationMessageEntity> findByReceiverUserIdAndDeletedAtIsNullOrderByIdDesc(Long receiverUserId);
    List<NotificationMessageEntity> findByProjectIdAndDeletedAtIsNullOrderByIdDesc(Long projectId);
    Optional<NotificationMessageEntity> findByIdAndDeletedAtIsNull(Long id);
    long countByReceiverUserIdAndReadAtIsNullAndDeletedAtIsNull(Long receiverUserId);
}
