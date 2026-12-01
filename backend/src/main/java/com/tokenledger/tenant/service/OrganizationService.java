package com.tokenledger.tenant.service;
import java.util.List;
import java.util.stream.Collectors;
import com.tokenledger.tenant.entity.Organization;
import com.tokenledger.tenant.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import com.tokenledger.common.exception.ResourceNotFoundException;
import com.tokenledger.common.exception.DuplicateResourceException;
import com.tokenledger.tenant.dto.UpdateOrganizationRequest;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }
    public Organization getOrganizationById(Long id) {
    return organizationRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Organization not found with id: " + id
                    )
            );
}
    public List<Organization> getAllOrganizations() {
    return organizationRepository.findAll();
}

    public Organization createOrganization(String name, String slug) {

    if (organizationRepository.existsBySlug(slug)) {
        throw new DuplicateResourceException(
                "Organization slug already exists: " + slug
        );
    }

    Organization organization = new Organization(name, slug);

    return organizationRepository.save(organization);
}
public Organization updateOrganization(
        Long id,
        UpdateOrganizationRequest request) {

    Organization organization = getOrganizationById(id);

    if (!organization.getSlug().equals(request.slug())
            && organizationRepository.existsBySlug(request.slug())) {

        throw new DuplicateResourceException(
                "Organization slug already exists: " + request.slug()
        );
    }

    organization.setName(request.name());
    organization.setSlug(request.slug());

    return organizationRepository.save(organization);
}
public void deleteOrganization(Long id) {

    Organization organization = getOrganizationById(id);

    organizationRepository.delete(organization);
}
}
