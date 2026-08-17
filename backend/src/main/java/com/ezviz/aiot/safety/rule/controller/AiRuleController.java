package com.ezviz.aiot.safety.rule.controller;

import com.ezviz.aiot.safety.rule.dto.AiRuleRequest;
import com.ezviz.aiot.safety.rule.dto.AiRuleResponse;
import com.ezviz.aiot.safety.rule.dto.AiRuleStatusRequest;
import com.ezviz.aiot.safety.rule.service.AiRuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai-rules")
public class AiRuleController {

    private final AiRuleService aiRuleService;

    public AiRuleController(AiRuleService aiRuleService) {
        this.aiRuleService = aiRuleService;
    }

    @GetMapping
    public List<AiRuleResponse> listRules(@RequestParam(required = false) Long projectId) {
        return aiRuleService.listRules(projectId);
    }

    @PostMapping
    public AiRuleResponse createRule(@RequestParam(required = false) Long projectId, @Valid @RequestBody AiRuleRequest request) {
        return aiRuleService.createRule(projectId, request);
    }

    @PutMapping("/{id}")
    public AiRuleResponse updateRule(@PathVariable Long id, @Valid @RequestBody AiRuleRequest request) {
        return aiRuleService.updateRule(id, request);
    }

    @PatchMapping("/{id}/status")
    public AiRuleResponse updateStatus(@PathVariable Long id, @Valid @RequestBody AiRuleStatusRequest request) {
        return aiRuleService.updateStatus(id, request.status());
    }
}
