package com.ezviz.aiot.safety.organization.controller;

import com.ezviz.aiot.safety.common.dto.StatusUpdateRequest;
import com.ezviz.aiot.safety.organization.dto.AreaRequest;
import com.ezviz.aiot.safety.organization.dto.AreaResponse;
import com.ezviz.aiot.safety.organization.dto.ElectronicFenceRequest;
import com.ezviz.aiot.safety.organization.dto.ElectronicFenceResponse;
import com.ezviz.aiot.safety.organization.dto.PersonnelRequest;
import com.ezviz.aiot.safety.organization.dto.PersonnelResponse;
import com.ezviz.aiot.safety.organization.dto.TeamRequest;
import com.ezviz.aiot.safety.organization.dto.TeamResponse;
import com.ezviz.aiot.safety.organization.service.OrganizationManagementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api")
public class OrganizationController {
    private final OrganizationManagementService service;

    public OrganizationController(OrganizationManagementService service) {
        this.service = service;
    }

    @GetMapping("/personnel")
    public List<PersonnelResponse> listPersonnel(@RequestParam Long projectId, @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        return service.listPersonnel(projectId, keyword, status);
    }
    @PostMapping("/personnel")
    public PersonnelResponse createPersonnel(@Valid @RequestBody PersonnelRequest request) { return service.createPersonnel(request); }
    @PutMapping("/personnel/{id}")
    public PersonnelResponse updatePersonnel(@PathVariable Long id, @Valid @RequestBody PersonnelRequest request) { return service.updatePersonnel(id, request); }
    @PatchMapping("/personnel/{id}/status")
    public void updatePersonnelStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updatePersonnelStatus(id, request.status()); }
    @DeleteMapping("/personnel/{id}")
    public void deletePersonnel(@PathVariable Long id) { service.deletePersonnel(id); }

    @GetMapping("/teams")
    public List<TeamResponse> listTeams(@RequestParam Long projectId, @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        return service.listTeams(projectId, keyword, status);
    }
    @PostMapping("/teams")
    public TeamResponse createTeam(@Valid @RequestBody TeamRequest request) { return service.createTeam(request); }
    @PutMapping("/teams/{id}")
    public TeamResponse updateTeam(@PathVariable Long id, @Valid @RequestBody TeamRequest request) { return service.updateTeam(id, request); }
    @PatchMapping("/teams/{id}/status")
    public void updateTeamStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updateTeamStatus(id, request.status()); }
    @DeleteMapping("/teams/{id}")
    public void deleteTeam(@PathVariable Long id) { service.deleteTeam(id); }

    @GetMapping("/areas")
    public List<AreaResponse> listAreas(@RequestParam Long projectId, @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        return service.listAreas(projectId, keyword, status);
    }
    @GetMapping("/areas/tree")
    public List<AreaResponse> areaTree(@RequestParam Long projectId) { return service.areaTree(projectId); }
    @PostMapping("/areas")
    public AreaResponse createArea(@Valid @RequestBody AreaRequest request) { return service.createArea(request); }
    @PutMapping("/areas/{id}")
    public AreaResponse updateArea(@PathVariable Long id, @Valid @RequestBody AreaRequest request) { return service.updateArea(id, request); }
    @PatchMapping("/areas/{id}/status")
    public void updateAreaStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updateAreaStatus(id, request.status()); }
    @DeleteMapping("/areas/{id}")
    public void deleteArea(@PathVariable Long id) { service.deleteArea(id); }

    @GetMapping("/electronic-fences")
    public List<ElectronicFenceResponse> listFences(@RequestParam Long projectId, @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        return service.listFences(projectId, keyword, status);
    }
    @PostMapping("/electronic-fences")
    public ElectronicFenceResponse createFence(@Valid @RequestBody ElectronicFenceRequest request) { return service.createFence(request); }
    @PutMapping("/electronic-fences/{id}")
    public ElectronicFenceResponse updateFence(@PathVariable Long id, @Valid @RequestBody ElectronicFenceRequest request) { return service.updateFence(id, request); }
    @PatchMapping("/electronic-fences/{id}/status")
    public void updateFenceStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updateFenceStatus(id, request.status()); }
    @DeleteMapping("/electronic-fences/{id}")
    public void deleteFence(@PathVariable Long id) { service.deleteFence(id); }
}
