package com.tokenledger.tenant.controller;
import java.util.List;
import java.util.stream.Collectors;
import com.tokenledger.tenant.dto.CreateOrganizationRequest;
import com.tokenledger.tenant.dto.OrganizationResponse;
import com.tokenledger.tenant.entity.Organization;
import com.tokenledger.tenant.service.OrganizationService;
import com.tokenledger.tenant.dto.UpdateOrganizationRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request) {

        Organization organization = organizationService.createOrganization(
                request.name(),
                request.slug()
        );

        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getSlug(),
                organization.getCreatedAt()
        );
    }
    @GetMapping
public List<OrganizationResponse> getAllOrganizations() {

    return organizationService.getAllOrganizations()
            .stream()
            .map(organization -> new OrganizationResponse(
                    organization.getId(),
                    organization.getName(),
                    organization.getSlug(),
                    organization.getCreatedAt()
            ))
            .toList();
}
@GetMapping("/{id}")
public OrganizationResponse getOrganizationById(@PathVariable Long id) {

    Organization organization = organizationService.getOrganizationById(id);

    return new OrganizationResponse(
            organization.getId(),
            organization.getName(),
            organization.getSlug(),
            organization.getCreatedAt()
    );
}
@PutMapping("/{id}")
public OrganizationResponse updateOrganization(
        @PathVariable Long id,
        @Valid @RequestBody UpdateOrganizationRequest request) {

    Organization organization = organizationService.updateOrganization(id, request);

    return new OrganizationResponse(
            organization.getId(),
            organization.getName(),
            organization.getSlug(),
            organization.getCreatedAt()
    );
}
@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deleteOrganization(@PathVariable Long id) {

    organizationService.deleteOrganization(id);
}
}