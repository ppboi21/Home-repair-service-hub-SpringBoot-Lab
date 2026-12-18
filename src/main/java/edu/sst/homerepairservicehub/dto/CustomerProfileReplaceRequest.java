package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/**
 * Request payload for full replacement (PUT) of an existing CustomerProfile.
 */
public record CustomerProfileReplaceRequest(
        @NotBlank(message = "name must not be blank")
        String name,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        String email,

        @NotBlank(message = "description must not be blank")
        String description,

        @NotNull(message = "areaTags must not be null")
        Set<@NotBlank(message = "areaTags entries must not be blank") String> areaTags
) {
}
