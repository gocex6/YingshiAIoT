package com.ezviz.aiot.safety.ezviz.repository;

import com.ezviz.aiot.safety.ezviz.entity.EzvizTokenCacheEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EzvizTokenCacheRepository extends JpaRepository<EzvizTokenCacheEntity, Long> {

    Optional<EzvizTokenCacheEntity> findByTokenTypeAndDeletedAtIsNull(String tokenType);
}
