package com.ezviz.aiot.safety.ezviz.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.ezviz.dto.AlarmTypeMappingRequest;
import com.ezviz.aiot.safety.ezviz.dto.AlarmTypeMappingResponse;
import com.ezviz.aiot.safety.ezviz.entity.EzvizAlarmTypeMappingEntity;
import com.ezviz.aiot.safety.ezviz.repository.EzvizAlarmTypeMappingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EzvizAlarmTypeMappingService {

    private final EzvizAlarmTypeMappingRepository repository;

    public EzvizAlarmTypeMappingService(EzvizAlarmTypeMappingRepository repository) {
        this.repository = repository;
    }

    public Optional<EzvizAlarmTypeMappingEntity> findEnabled(String externalType) {
        if (externalType == null || externalType.isBlank()) {
            return Optional.empty();
        }
        return repository.findByExternalTypeIgnoreCaseAndEnabledTrueAndDeletedAtIsNull(externalType.trim());
    }

    public List<AlarmTypeMappingResponse> list() {
        return repository.findByDeletedAtIsNullOrderByExternalTypeAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AlarmTypeMappingResponse update(Long id, AlarmTypeMappingRequest request) {
        EzvizAlarmTypeMappingEntity mapping = repository.findById(id)
                .filter(entity -> entity.getDeletedAt() == null)
                .orElseThrow(() -> new BusinessException("MAPPING_NOT_FOUND", "Alarm type mapping not found", HttpStatus.NOT_FOUND));
        mapping.setExternalName(request.externalName().trim());
        mapping.setMappedEventType(request.mappedEventType().trim());
        mapping.setAlarmLevel(request.alarmLevel().trim());
        mapping.setEnabled(request.enabled());
        mapping.setSourceVersion(request.sourceVersion());
        return toResponse(repository.save(mapping));
    }

    private AlarmTypeMappingResponse toResponse(EzvizAlarmTypeMappingEntity entity) {
        return new AlarmTypeMappingResponse(
                entity.getId(),
                entity.getExternalType(),
                entity.getExternalName(),
                entity.getMappedEventType(),
                entity.getAlarmLevel(),
                entity.getEnabled(),
                entity.getSourceVersion()
        );
    }
}
