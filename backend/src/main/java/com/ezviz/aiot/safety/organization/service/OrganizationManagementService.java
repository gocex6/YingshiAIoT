package com.ezviz.aiot.safety.organization.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.organization.dto.AreaRequest;
import com.ezviz.aiot.safety.organization.dto.AreaResponse;
import com.ezviz.aiot.safety.organization.dto.ElectronicFenceRequest;
import com.ezviz.aiot.safety.organization.dto.ElectronicFenceResponse;
import com.ezviz.aiot.safety.organization.dto.PersonnelRequest;
import com.ezviz.aiot.safety.organization.dto.PersonnelResponse;
import com.ezviz.aiot.safety.organization.dto.TeamRequest;
import com.ezviz.aiot.safety.organization.dto.TeamResponse;
import com.ezviz.aiot.safety.organization.entity.ConstructionAreaEntity;
import com.ezviz.aiot.safety.organization.entity.ElectronicFenceEntity;
import com.ezviz.aiot.safety.organization.entity.PersonnelEntity;
import com.ezviz.aiot.safety.organization.entity.TeamEntity;
import com.ezviz.aiot.safety.organization.repository.ConstructionAreaRepository;
import com.ezviz.aiot.safety.organization.repository.ElectronicFenceRepository;
import com.ezviz.aiot.safety.organization.repository.PersonnelRepository;
import com.ezviz.aiot.safety.organization.repository.TeamRepository;
import com.ezviz.aiot.safety.rule.repository.AiRuleBindingRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrganizationManagementService {
    private final PersonnelRepository personnelRepository;
    private final TeamRepository teamRepository;
    private final ConstructionAreaRepository areaRepository;
    private final ElectronicFenceRepository fenceRepository;
    private final DeviceRepository deviceRepository;
    private final CameraPointRepository cameraPointRepository;
    private final AiRuleBindingRepository aiRuleBindingRepository;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;

    public OrganizationManagementService(PersonnelRepository personnelRepository,
                                         TeamRepository teamRepository,
                                         ConstructionAreaRepository areaRepository,
                                         ElectronicFenceRepository fenceRepository,
                                         DeviceRepository deviceRepository,
                                         CameraPointRepository cameraPointRepository,
                                         AiRuleBindingRepository aiRuleBindingRepository,
                                         AuditTrailService auditTrailService,
                                         CurrentUser currentUser) {
        this.personnelRepository = personnelRepository;
        this.teamRepository = teamRepository;
        this.areaRepository = areaRepository;
        this.fenceRepository = fenceRepository;
        this.deviceRepository = deviceRepository;
        this.cameraPointRepository = cameraPointRepository;
        this.aiRuleBindingRepository = aiRuleBindingRepository;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
    }

    public List<PersonnelResponse> listPersonnel(Long projectId, String keyword, String status) {
        Map<Long, String> teams = teamRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .collect(Collectors.toMap(TeamEntity::getId, TeamEntity::getTeamName));
        return personnelRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .filter(item -> matches(item.getName(), keyword) || matches(item.getPersonnelNo(), keyword))
                .filter(item -> status == null || status.isBlank() || status.equals(item.getStatus()))
                .map(item -> new PersonnelResponse(item.getId(), item.getProjectId(), item.getTeamId(), teams.get(item.getTeamId()), item.getUserId(), item.getPersonnelNo(), item.getName(), item.getPhone(), item.getRoleType(), item.getCertificateNo(), item.getStatus()))
                .toList();
    }

    @Transactional
    public PersonnelResponse createPersonnel(PersonnelRequest request) {
        if (personnelRepository.existsByProjectIdAndPersonnelNoAndDeletedAtIsNull(request.projectId(), request.personnelNo())) {
            throw new BusinessException("PERSONNEL_NO_EXISTS", "Personnel no already exists", HttpStatus.BAD_REQUEST);
        }
        PersonnelEntity entity = new PersonnelEntity();
        apply(entity, request);
        PersonnelEntity saved = personnelRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "PERSONNEL_MANAGEMENT", "CREATE", "Create personnel " + request.personnelNo(), request.personnelNo(), "SUCCESS");
        return listPersonnel(request.projectId(), request.personnelNo(), null).stream().filter(item -> item.id().equals(saved.getId())).findFirst().orElseThrow();
    }

    @Transactional
    public PersonnelResponse updatePersonnel(Long id, PersonnelRequest request) {
        PersonnelEntity entity = getPersonnel(id);
        apply(entity, request);
        personnelRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "PERSONNEL_MANAGEMENT", "UPDATE", "Update personnel " + entity.getPersonnelNo(), entity.getPersonnelNo(), "SUCCESS");
        return listPersonnel(request.projectId(), request.personnelNo(), null).stream().filter(item -> item.id().equals(id)).findFirst().orElseThrow();
    }

    @Transactional
    public void updatePersonnelStatus(Long id, String status) {
        PersonnelEntity entity = getPersonnel(id);
        entity.setStatus(status);
        personnelRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "PERSONNEL_MANAGEMENT", "UPDATE_STATUS", "Update personnel status " + entity.getPersonnelNo() + " -> " + status, status, "SUCCESS");
    }

    @Transactional
    public void deletePersonnel(Long id) {
        PersonnelEntity entity = getPersonnel(id);
        entity.setDeletedAt(LocalDateTime.now());
        personnelRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "PERSONNEL_MANAGEMENT", "DELETE", "Delete personnel " + entity.getPersonnelNo(), entity.getPersonnelNo(), "SUCCESS");
    }

    public List<TeamResponse> listTeams(Long projectId, String keyword, String status) {
        return teamRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .filter(item -> matches(item.getTeamName(), keyword) || matches(item.getTeamCode(), keyword))
                .filter(item -> status == null || status.isBlank() || status.equals(item.getStatus()))
                .map(item -> new TeamResponse(item.getId(), item.getProjectId(), item.getTeamCode(), item.getTeamName(), item.getLeaderName(), item.getLeaderPhone(), item.getStatus()))
                .toList();
    }

    @Transactional
    public TeamResponse createTeam(TeamRequest request) {
        if (teamRepository.existsByProjectIdAndTeamCodeAndDeletedAtIsNull(request.projectId(), request.teamCode())) {
            throw new BusinessException("TEAM_CODE_EXISTS", "Team code already exists", HttpStatus.BAD_REQUEST);
        }
        TeamEntity entity = new TeamEntity();
        apply(entity, request);
        TeamEntity saved = teamRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "TEAM_MANAGEMENT", "CREATE", "Create team " + request.teamCode(), request.teamCode(), "SUCCESS");
        return new TeamResponse(saved.getId(), saved.getProjectId(), saved.getTeamCode(), saved.getTeamName(), saved.getLeaderName(), saved.getLeaderPhone(), saved.getStatus());
    }

    @Transactional
    public TeamResponse updateTeam(Long id, TeamRequest request) {
        TeamEntity entity = getTeam(id);
        apply(entity, request);
        teamRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "TEAM_MANAGEMENT", "UPDATE", "Update team " + entity.getTeamCode(), entity.getTeamCode(), "SUCCESS");
        return new TeamResponse(entity.getId(), entity.getProjectId(), entity.getTeamCode(), entity.getTeamName(), entity.getLeaderName(), entity.getLeaderPhone(), entity.getStatus());
    }

    @Transactional
    public void updateTeamStatus(Long id, String status) {
        TeamEntity entity = getTeam(id);
        entity.setStatus(status);
        teamRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "TEAM_MANAGEMENT", "UPDATE_STATUS", "Update team status " + entity.getTeamCode(), status, "SUCCESS");
    }

    @Transactional
    public void deleteTeam(Long id) {
        TeamEntity entity = getTeam(id);
        if (personnelRepository.countByTeamIdAndStatusAndDeletedAtIsNull(id, "ACTIVE") > 0) {
            throw new BusinessException("TEAM_HAS_ACTIVE_PERSONNEL", "Active personnel still belong to this team", HttpStatus.CONFLICT);
        }
        entity.setDeletedAt(LocalDateTime.now());
        teamRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "TEAM_MANAGEMENT", "DELETE", "Delete team " + entity.getTeamCode(), entity.getTeamCode(), "SUCCESS");
    }

    public List<AreaResponse> listAreas(Long projectId, String keyword, String status) {
        return areaRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .filter(item -> matches(item.getAreaName(), keyword) || matches(item.getAreaCode(), keyword))
                .filter(item -> status == null || status.isBlank() || status.equals(item.getStatus()))
                .map(item -> new AreaResponse(item.getId(), item.getProjectId(), item.getParentId(), item.getAreaCode(), item.getAreaName(), item.getRiskLevel(), item.getDescription(), item.getStatus(), List.of()))
                .toList();
    }

    public List<AreaResponse> areaTree(Long projectId) {
        List<ConstructionAreaEntity> areas = areaRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId);
        Map<Long, AreaResponse> nodes = areas.stream().collect(Collectors.toMap(ConstructionAreaEntity::getId,
                item -> new AreaResponse(item.getId(), item.getProjectId(), item.getParentId(), item.getAreaCode(), item.getAreaName(), item.getRiskLevel(), item.getDescription(), item.getStatus(), new ArrayList<>())));
        List<AreaResponse> roots = new ArrayList<>();
        for (AreaResponse node : nodes.values()) {
            if (node.parentId() == null) roots.add(node);
            else {
                AreaResponse parent = nodes.get(node.parentId());
                if (parent != null) parent.children().add(node);
            }
        }
        return roots;
    }

    @Transactional
    public AreaResponse createArea(AreaRequest request) {
        if (areaRepository.existsByProjectIdAndAreaCodeAndDeletedAtIsNull(request.projectId(), request.areaCode())) {
            throw new BusinessException("AREA_CODE_EXISTS", "Area code already exists", HttpStatus.BAD_REQUEST);
        }
        ConstructionAreaEntity entity = new ConstructionAreaEntity();
        apply(entity, request);
        ConstructionAreaEntity saved = areaRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "AREA_MANAGEMENT", "CREATE", "Create area " + request.areaCode(), request.areaCode(), "SUCCESS");
        return new AreaResponse(saved.getId(), saved.getProjectId(), saved.getParentId(), saved.getAreaCode(), saved.getAreaName(), saved.getRiskLevel(), saved.getDescription(), saved.getStatus(), List.of());
    }

    @Transactional
    public AreaResponse updateArea(Long id, AreaRequest request) {
        ConstructionAreaEntity entity = getArea(id);
        apply(entity, request);
        areaRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "AREA_MANAGEMENT", "UPDATE", "Update area " + entity.getAreaCode(), entity.getAreaCode(), "SUCCESS");
        return new AreaResponse(entity.getId(), entity.getProjectId(), entity.getParentId(), entity.getAreaCode(), entity.getAreaName(), entity.getRiskLevel(), entity.getDescription(), entity.getStatus(), List.of());
    }

    @Transactional
    public void updateAreaStatus(Long id, String status) {
        ConstructionAreaEntity entity = getArea(id);
        entity.setStatus(status);
        areaRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "AREA_MANAGEMENT", "UPDATE_STATUS", "Update area status " + entity.getAreaCode(), status, "SUCCESS");
    }

    @Transactional
    public void deleteArea(Long id) {
        ConstructionAreaEntity entity = getArea(id);
        if (deviceRepository.countByAreaIdAndDeletedAtIsNull(id) > 0
                || cameraPointRepository.countByAreaIdAndDeletedAtIsNull(id) > 0
                || fenceRepository.countByAreaIdAndDeletedAtIsNull(id) > 0
                || aiRuleBindingRepository.countByTargetTypeAndTargetIdAndDeletedAtIsNull("AREA", id) > 0
                || areaRepository.countByParentIdAndDeletedAtIsNull(id) > 0) {
            throw new BusinessException("AREA_HAS_REFERENCES", "Area is still referenced by other resources", HttpStatus.CONFLICT);
        }
        entity.setDeletedAt(LocalDateTime.now());
        areaRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "AREA_MANAGEMENT", "DELETE", "Delete area " + entity.getAreaCode(), entity.getAreaCode(), "SUCCESS");
    }

    public List<ElectronicFenceResponse> listFences(Long projectId, String keyword, String status) {
        Map<Long, String> areas = areaRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .collect(Collectors.toMap(ConstructionAreaEntity::getId, ConstructionAreaEntity::getAreaName));
        return fenceRepository.findByProjectIdAndDeletedAtIsNullOrderByIdAsc(projectId).stream()
                .filter(item -> matches(item.getFenceName(), keyword) || matches(item.getFenceCode(), keyword))
                .filter(item -> status == null || status.isBlank() || status.equals(item.getStatus()))
                .map(item -> new ElectronicFenceResponse(item.getId(), item.getProjectId(), item.getAreaId(), areas.get(item.getAreaId()), item.getFenceCode(), item.getFenceName(), item.getRiskType(), item.getGeometryJson(), item.getStatus()))
                .toList();
    }

    @Transactional
    public ElectronicFenceResponse createFence(ElectronicFenceRequest request) {
        if (fenceRepository.existsByProjectIdAndFenceCodeAndDeletedAtIsNull(request.projectId(), request.fenceCode())) {
            throw new BusinessException("FENCE_CODE_EXISTS", "Fence code already exists", HttpStatus.BAD_REQUEST);
        }
        ElectronicFenceEntity entity = new ElectronicFenceEntity();
        apply(entity, request);
        ElectronicFenceEntity saved = fenceRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "FENCE_MANAGEMENT", "CREATE", "Create fence " + request.fenceCode(), request.fenceCode(), "SUCCESS");
        return new ElectronicFenceResponse(saved.getId(), saved.getProjectId(), saved.getAreaId(), areaRepository.findByIdAndDeletedAtIsNull(saved.getAreaId()).map(ConstructionAreaEntity::getAreaName).orElse(null), saved.getFenceCode(), saved.getFenceName(), saved.getRiskType(), saved.getGeometryJson(), saved.getStatus());
    }

    @Transactional
    public ElectronicFenceResponse updateFence(Long id, ElectronicFenceRequest request) {
        ElectronicFenceEntity entity = getFence(id);
        apply(entity, request);
        fenceRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "FENCE_MANAGEMENT", "UPDATE", "Update fence " + entity.getFenceCode(), entity.getFenceCode(), "SUCCESS");
        return new ElectronicFenceResponse(entity.getId(), entity.getProjectId(), entity.getAreaId(), areaRepository.findByIdAndDeletedAtIsNull(entity.getAreaId()).map(ConstructionAreaEntity::getAreaName).orElse(null), entity.getFenceCode(), entity.getFenceName(), entity.getRiskType(), entity.getGeometryJson(), entity.getStatus());
    }

    @Transactional
    public void updateFenceStatus(Long id, String status) {
        ElectronicFenceEntity entity = getFence(id);
        entity.setStatus(status);
        fenceRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "FENCE_MANAGEMENT", "UPDATE_STATUS", "Update fence status " + entity.getFenceCode(), status, "SUCCESS");
    }

    @Transactional
    public void deleteFence(Long id) {
        ElectronicFenceEntity entity = getFence(id);
        entity.setDeletedAt(LocalDateTime.now());
        fenceRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "FENCE_MANAGEMENT", "DELETE", "Delete fence " + entity.getFenceCode(), entity.getFenceCode(), "SUCCESS");
    }

    private PersonnelEntity getPersonnel(Long id) {
        return personnelRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new BusinessException("PERSONNEL_NOT_FOUND", "Personnel not found", HttpStatus.NOT_FOUND));
    }
    private TeamEntity getTeam(Long id) {
        return teamRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new BusinessException("TEAM_NOT_FOUND", "Team not found", HttpStatus.NOT_FOUND));
    }
    private ConstructionAreaEntity getArea(Long id) {
        return areaRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new BusinessException("AREA_NOT_FOUND", "Area not found", HttpStatus.NOT_FOUND));
    }
    private ElectronicFenceEntity getFence(Long id) {
        return fenceRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new BusinessException("FENCE_NOT_FOUND", "Fence not found", HttpStatus.NOT_FOUND));
    }

    private boolean matches(String source, String keyword) {
        return keyword == null || keyword.isBlank() || (source != null && source.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT)));
    }
    private void apply(PersonnelEntity entity, PersonnelRequest request) {
        entity.setProjectId(request.projectId());
        entity.setTeamId(request.teamId());
        entity.setUserId(request.userId());
        entity.setPersonnelNo(request.personnelNo());
        entity.setName(request.name());
        entity.setPhone(request.phone());
        entity.setRoleType(request.roleType());
        entity.setCertificateNo(request.certificateNo());
        entity.setStatus(request.status());
    }
    private void apply(TeamEntity entity, TeamRequest request) {
        entity.setProjectId(request.projectId());
        entity.setTeamCode(request.teamCode());
        entity.setTeamName(request.teamName());
        entity.setLeaderName(request.leaderName());
        entity.setLeaderPhone(request.leaderPhone());
        entity.setStatus(request.status());
    }
    private void apply(ConstructionAreaEntity entity, AreaRequest request) {
        entity.setProjectId(request.projectId());
        entity.setParentId(request.parentId());
        entity.setAreaCode(request.areaCode());
        entity.setAreaName(request.areaName());
        entity.setRiskLevel(request.riskLevel());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
    }
    private void apply(ElectronicFenceEntity entity, ElectronicFenceRequest request) {
        entity.setProjectId(request.projectId());
        entity.setAreaId(request.areaId());
        entity.setFenceCode(request.fenceCode());
        entity.setFenceName(request.fenceName());
        entity.setRiskType(request.riskType());
        entity.setGeometryJson(request.geometryJson());
        entity.setStatus(request.status());
    }
}
