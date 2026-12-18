package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.Set;

/**
 * Request payload for partial update (PATCH) of a CustomerProfile.
 * Null fields are treated as "not supplied" and leave stored values unchanged.
 */
public record CustomerProfilePatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "name must not be blank when provided")
        String name,

        @Pattern(regexp = ".*\\S.*", message = "email must not be blank when provided")
        @Email(message = "email must be a valid email address")
        String email,

        @Pattern(regexp = ".*\\S.*", message = "description must not be blank when provided")
        String description,

        Set<@NotBlank(message = "areaTags entries must not be blank") String> areaTags
) {
}
