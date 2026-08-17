package com.ezviz.aiot.safety.rule.repository;

import com.ezviz.aiot.safety.rule.entity.AiRuleBindingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiRuleBindingRepository extends JpaRepository<AiRuleBindingEntity, Long> {
    List<AiRuleBindingEntity> findByPolicyIdAndDeletedAtIsNull(Long policyId);

    Optional<AiRuleBindingEntity> findFirstByPolicyIdAndTargetTypeAndTargetIdOrderByIdDesc(Long policyId, String targetType, Long targetId);

    long countByTargetTypeAndTargetIdAndDeletedAtIsNull(String targetType, Long targetId);
}
