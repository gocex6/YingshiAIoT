package com.ezviz.aiot.safety.ezviz.controller;

import com.ezviz.aiot.safety.ezviz.dto.AlarmTypeMappingRequest;
import com.ezviz.aiot.safety.ezviz.dto.AlarmTypeMappingResponse;
import com.ezviz.aiot.safety.ezviz.service.EzvizAlarmTypeMappingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ezviz/alarm-type-mappings")
public class EzvizAlarmTypeMappingController {

    private final EzvizAlarmTypeMappingService service;

    public EzvizAlarmTypeMappingController(EzvizAlarmTypeMappingService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlarmTypeMappingResponse> list() {
        return service.list();
    }

    @PutMapping("/{id}")
    public AlarmTypeMappingResponse update(@PathVariable Long id, @Valid @RequestBody AlarmTypeMappingRequest request) {
        return service.update(id, request);
    }
}
