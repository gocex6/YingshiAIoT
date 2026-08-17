package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.SignalConsumerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SignalConsumerRepository extends JpaRepository<SignalConsumerEntity, Long> {
    Optional<SignalConsumerEntity> findByConsumerName(String consumerName);
    List<SignalConsumerEntity> findAllByOrderByCreatedAtDesc();
}
