package edu.sst.homerepairservicehub.dto;

import java.util.Set;

/**
 * Response DTO representing a RepairRequest.
 */
public record RepairRequestResponse(
        Long id,
        String title,
        String description,
        Set<String> categoryTags,
        Long customerId
) {
}
