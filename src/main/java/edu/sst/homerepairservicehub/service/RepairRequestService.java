package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic and DTO mapping for RepairRequest operations.
 */
@Service
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        CustomerProfile owner = getOwnerOrThrow(request.customerId());

        RepairRequest entity = new RepairRequest();
        entity.setTitle(request.title().trim());
        entity.setDescription(request.description().trim());
        entity.setCategoryTags(cleanTags(request.categoryTags()));
        entity.setOwner(owner);

        return toResponse(repairRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(getRequestOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest entity = getRequestOrThrow(id);
        CustomerProfile owner = getOwnerOrThrow(request.customerId());

        entity.setTitle(request.title().trim());
        entity.setDescription(request.description().trim());
        entity.setCategoryTags(cleanTags(request.categoryTags()));
        entity.setOwner(owner);

        return toResponse(repairRequestRepository.save(entity));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest entity = getRequestOrThrow(id);

        if (request.title() != null) {
            entity.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            entity.setDescription(request.description().trim());
        }
        if (request.categoryTags() != null) {
            entity.setCategoryTags(cleanTags(request.categoryTags()));
        }
        if (request.customerId() != null) {
            entity.setOwner(getOwnerOrThrow(request.customerId()));
        }

        return toResponse(repairRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }
        return repairRequestRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + ownerId);
        }
        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private RepairRequest getRequestOrThrow(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found with id: " + id));
    }

    private CustomerProfile getOwnerOrThrow(Long customerId) {
        return customerProfileRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + customerId));
    }

    private Set<String> cleanTags(Set<String> tags) {
        Set<String> cleaned = new HashSet<>();
        for (String tag : tags) {
            cleaned.add(tag.trim());
        }
        return cleaned;
    }

    private RepairRequestResponse toResponse(RepairRequest entity) {
        return new RepairRequestResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                Set.copyOf(entity.getCategoryTags()),
                entity.getOwner().getId()
        );
    }
}
