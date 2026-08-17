package com.ezviz.aiot.safety.rule.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.rule.dto.AiRuleRequest;
import com.ezviz.aiot.safety.rule.dto.AiRuleResponse;
import com.ezviz.aiot.safety.rule.entity.AiPolicyEntity;
import com.ezviz.aiot.safety.rule.entity.AiRuleBindingEntity;
import com.ezviz.aiot.safety.rule.repository.AiPolicyRepository;
import com.ezviz.aiot.safety.rule.repository.AiRuleBindingRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AiRuleService {

    private final AiPolicyRepository policyRepository;
    private final AiRuleBindingRepository bindingRepository;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;

    public AiRuleService(AiPolicyRepository policyRepository, AiRuleBindingRepository bindingRepository, AuditTrailService auditTrailService, CurrentUser currentUser) {
        this.policyRepository = policyRepository;
        this.bindingRepository = bindingRepository;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<AiRuleResponse> listRules(Long projectId) {
        Long normalizedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (normalizedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);
        return policyRepository.findRuleList(normalizedProjectId).stream()
                .map(item -> new AiRuleResponse(
                        item.getId(),
                        item.getPolicyCode(),
                        item.getPolicyName(),
                        item.getDetectType(),
                        item.getThreshold(),
                        item.getAlarmLevel(),
                        item.getCooldownSeconds(),
                        item.getStatus(),
                        item.getTargetType(),
                        item.getTargetId(),
                        item.getTargetName()
                ))
                .toList();
    }

    @Transactional
    public AiRuleResponse createRule(Long projectId, AiRuleRequest request) {
        Long normalizedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (normalizedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);
        validateTarget(normalizedProjectId, request.targetType(), request.targetId());

        AiPolicyEntity policy = new AiPolicyEntity();
        policy.setProjectId(normalizedProjectId);
        policy.setPolicyCode("POLICY-" + System.nanoTime());
        apply(policy, request);
        policy = policyRepository.save(policy);
        replaceBinding(policy.getId(), request.targetType(), request.targetId(), request.status());
        auditTrailService.record(normalizedProjectId, null, "AI_RULE", "CREATE_RULE", "Create AI rule " + policy.getPolicyName(), toPayload(request), "SUCCESS");
        Long policyId = policy.getId();
        return listRules(normalizedProjectId).stream().filter(item -> item.id().equals(policyId)).findFirst().orElseThrow();
    }

    @Transactional
    public AiRuleResponse updateRule(Long id, AiRuleRequest request) {
        AiPolicyEntity policy = getPolicy(id);
        validateTarget(policy.getProjectId(), request.targetType(), request.targetId());
        apply(policy, request);
        policy = policyRepository.save(policy);
        replaceBinding(policy.getId(), request.targetType(), request.targetId(), request.status());
        auditTrailService.record(policy.getProjectId(), null, "AI_RULE", "UPDATE_RULE", "Update AI rule " + policy.getPolicyName(), toPayload(request), "SUCCESS");
        Long policyId = policy.getId();
        return listRules(policy.getProjectId()).stream().filter(item -> item.id().equals(policyId)).findFirst().orElseThrow();
    }

    @Transactional
    public AiRuleResponse updateStatus(Long id, String status) {
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException("INVALID_RULE_STATUS", "Rule status must be ENABLED or DISABLED", HttpStatus.BAD_REQUEST);
        }
        AiPolicyEntity policy = getPolicy(id);
        policy.setStatus(status);
        policyRepository.save(policy);
        bindingRepository.findByPolicyIdAndDeletedAtIsNull(policy.getId()).forEach(binding -> {
            binding.setStatus(status);
            bindingRepository.save(binding);
        });
        auditTrailService.record(policy.getProjectId(), null, "AI_RULE", "UPDATE_STATUS", "Update AI rule status to " + status, "{\"status\":\"" + status + "\"}", "SUCCESS");
        Long policyId = policy.getId();
        return listRules(policy.getProjectId()).stream().filter(item -> item.id().equals(policyId)).findFirst().orElseThrow();
    }

    private AiPolicyEntity getPolicy(Long id) {
        return policyRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException("AI_RULE_NOT_FOUND", "AI rule not found", HttpStatus.NOT_FOUND));
    }

    private void apply(AiPolicyEntity policy, AiRuleRequest request) {
        validateEnum(request.detectType(), List.of("HELMET", "REFLECTIVE_VEST", "SMOKE_FIRE", "AREA_INTRUSION", "PERSON"), "detectType");
        validateEnum(request.alarmLevel(), List.of("CRITICAL", "IMPORTANT", "NORMAL"), "alarmLevel");
        validateEnum(request.status(), List.of("ENABLED", "DISABLED"), "status");
        policy.setPolicyName(request.policyName());
        policy.setDetectType(request.detectType());
        policy.setThreshold(request.threshold());
        policy.setAlarmLevel(request.alarmLevel());
        policy.setCooldownSeconds(request.cooldownSeconds());
        policy.setStatus(request.status());
    }

    private void replaceBinding(Long policyId, String targetType, Long targetId, String status) {
        bindingRepository.findByPolicyIdAndDeletedAtIsNull(policyId).forEach(binding -> {
            binding.setDeletedAt(LocalDateTime.now());
            bindingRepository.save(binding);
        });
        AiRuleBindingEntity binding = bindingRepository
                .findFirstByPolicyIdAndTargetTypeAndTargetIdOrderByIdDesc(policyId, targetType, targetId)
                .orElseGet(AiRuleBindingEntity::new);
        if (binding.getId() == null) {
            binding.setPolicyId(policyId);
            binding.setTargetType(targetType);
            binding.setTargetId(targetId);
        }
        binding.setStatus(status);
        binding.setDeletedAt(null);
        bindingRepository.save(binding);
    }

    private void validateTarget(Long projectId, String targetType, Long targetId) {
        validateEnum(targetType, List.of("DEVICE", "AREA"), "targetType");
        long count = "DEVICE".equals(targetType)
                ? policyRepository.countDevice(projectId, targetId)
                : policyRepository.countArea(projectId, targetId);
        if (count == 0) {
            throw new BusinessException("AI_RULE_TARGET_NOT_FOUND", "AI rule target not found", HttpStatus.NOT_FOUND);
        }
    }

    private void validateEnum(String value, List<String> allowed, String field) {
        if (!allowed.contains(value)) {
            throw new BusinessException("INVALID_" + field.toUpperCase(), field + " is invalid", HttpStatus.BAD_REQUEST);
        }
    }

    private String toPayload(AiRuleRequest request) {
        return "{\"policyName\":\"" + request.policyName() + "\",\"targetType\":\"" + request.targetType() + "\",\"targetId\":" + request.targetId() + "}";
    }
}
