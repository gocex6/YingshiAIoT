package com.ezviz.aiot.safety.notification.repository;

import com.ezviz.aiot.safety.notification.entity.MessageTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageTemplateRepository extends JpaRepository<MessageTemplateEntity, Long> {
    List<MessageTemplateEntity> findByDeletedAtIsNullOrderByIdAsc();
    Optional<MessageTemplateEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<MessageTemplateEntity> findByTemplateCodeAndDeletedAtIsNull(String templateCode);
}
