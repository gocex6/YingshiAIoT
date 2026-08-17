package com.ezviz.aiot.safety.rule.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.rule.dto.AiRuleRequest;
import com.ezviz.aiot.safety.rule.entity.AiPolicyEntity;
import com.ezviz.aiot.safety.rule.repository.AiPolicyRepository;
import com.ezviz.aiot.safety.rule.repository.AiRuleBindingRepository;
import com.ezviz.aiot.safety.rule.repository.AiRuleProjection;
import com.ezviz.aiot.safety.security.CurrentUser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiRuleServiceTest {

    private final AiPolicyRepository policyRepository = mock(AiPolicyRepository.class);
    private final AiRuleBindingRepository bindingRepository = mock(AiRuleBindingRepository.class);
    private final AuditTrailService auditTrailService = mock(AuditTrailService.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final AiRuleService service = new AiRuleService(policyRepository, bindingRepository, auditTrailService, currentUser);

    @Test
    void createRuleBindsDeviceAndWritesAuditLog() {
        AiRuleRequest request = new AiRuleRequest("安全帽检测", "HELMET", BigDecimal.valueOf(0.85), "IMPORTANT", 300, "DEVICE", 1L, "ENABLED");
        when(policyRepository.countDevice(1L, 1L)).thenReturn(1L);
        when(bindingRepository.findByPolicyIdAndDeletedAtIsNull(10L)).thenReturn(List.of());
        when(bindingRepository.findFirstByPolicyIdAndTargetTypeAndTargetIdOrderByIdDesc(10L, "DEVICE", 1L)).thenReturn(Optional.empty());
        when(policyRepository.save(any(AiPolicyEntity.class))).thenAnswer(invocation -> {
            AiPolicyEntity entity = invocation.getArgument(0);
            entity.setId(10L);
            return entity;
        });
        when(policyRepository.findRuleList(1L)).thenReturn(List.of(ruleProjection(10L)));

        var response = service.createRule(1L, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.targetType()).isEqualTo("DEVICE");
        verify(bindingRepository).save(any());
        verify(auditTrailService).record(eq(1L), eq(null), eq("AI_RULE"), eq("CREATE_RULE"), any(), any(), eq("SUCCESS"));
    }

    @Test
    void createRuleRejectsMissingTarget() {
        AiRuleRequest request = new AiRuleRequest("安全帽检测", "HELMET", BigDecimal.valueOf(0.85), "IMPORTANT", 300, "DEVICE", 999L, "ENABLED");
        when(policyRepository.countDevice(1L, 999L)).thenReturn(0L);

        assertThatThrownBy(() -> service.createRule(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("AI rule target not found");
    }

    private AiRuleProjection ruleProjection(Long id) {
        return new AiRuleProjection() {
            @Override public Long getId() { return id; }
            @Override public String getPolicyCode() { return "POLICY-1"; }
            @Override public String getPolicyName() { return "安全帽检测"; }
            @Override public String getDetectType() { return "HELMET"; }
            @Override public BigDecimal getThreshold() { return BigDecimal.valueOf(0.85); }
            @Override public String getAlarmLevel() { return "IMPORTANT"; }
            @Override public Integer getCooldownSeconds() { return 300; }
            @Override public String getStatus() { return "ENABLED"; }
            @Override public String getTargetType() { return "DEVICE"; }
            @Override public Long getTargetId() { return 1L; }
            @Override public String getTargetName() { return "A2入口枪机"; }
        };
    }
}
