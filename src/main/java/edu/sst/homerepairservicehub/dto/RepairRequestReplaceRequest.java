package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/**
 * Request payload for full replacement (PUT) of an existing RepairRequest.
 */
public record RepairRequestReplaceRequest(
        @NotBlank(message = "title must not be blank")
        String title,

        @NotBlank(message = "description must not be blank")
        String description,

        @NotNull(message = "categoryTags must not be null")
        Set<@NotBlank(message = "categoryTags entries must not be blank") String> categoryTags,

        @NotNull(message = "customerId must not be null")
        Long customerId
) {
}
