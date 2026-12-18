package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.Set;

/**
 * Request payload for partial update (PATCH) of a RepairRequest.
 * Null fields are treated as "not supplied" and leave stored values unchanged.
 */
public record RepairRequestPatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "title must not be blank when provided")
        String title,

        @Pattern(regexp = ".*\\S.*", message = "description must not be blank when provided")
        String description,

        Set<@NotBlank(message = "categoryTags entries must not be blank") String> categoryTags,

        Long customerId
) {
}
