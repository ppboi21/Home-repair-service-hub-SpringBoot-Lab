package edu.sst.homerepairservicehub.dto;

import java.util.Set;

/**
 * Response DTO representing a CustomerProfile.
 */
public record CustomerProfileResponse(
        Long id,
        String name,
        String email,
        String description,
        Set<String> areaTags
) {
}
