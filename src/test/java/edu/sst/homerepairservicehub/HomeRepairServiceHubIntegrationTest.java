package edu.sst.homerepairservicehub;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HomeRepairServiceHubIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static Long samProfileId;
    private static Long tapListingId;

    @Test
    @Order(1)
    void createProfileAndRepairRequestSampleData() throws Exception {
        String profilePayload = """
                {
                  "name": "Sam Patel",
                  "email": "sam@example.test",
                  "description": "Customer in North District",
                  "areaTags": ["north-district"]
                }
                """;

        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Sam Patel"))
                .andExpect(jsonPath("$.email").value("sam@example.test"))
                .andExpect(jsonPath("$.description").value("Customer in North District"))
                .andExpect(jsonPath("$.areaTags", hasSize(1)))
                .andReturn();

        JsonNode profileJson = objectMapper.readTree(profileResult.getResponse().getContentAsString());
        samProfileId = profileJson.get("id").asLong();

        String listingPayload = """
                {
                  "title": "Leaking kitchen tap",
                  "description": "Kitchen tap leaks at the base",
                  "categoryTags": ["plumbing"],
                  "customerId": %d
                }
                """.formatted(samProfileId);

        MvcResult listingResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listingPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Leaking kitchen tap"))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base"))
                .andExpect(jsonPath("$.categoryTags", containsInAnyOrder("plumbing")))
                .andExpect(jsonPath("$.customerId").value(samProfileId))
                .andReturn();

        JsonNode listingJson = objectMapper.readTree(listingResult.getResponse().getContentAsString());
        tapListingId = listingJson.get("id").asLong();
    }

    @Test
    @Order(2)
    void listGetAndSearchByTagIncludingMixedCaseAndEmptySearch() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/profiles/{id}", samProfileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sam@example.test"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "north-district"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(samProfileId));

        mockMvc.perform(get("/api/profiles/search").param("tag", "NORTH-DISTRICT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "unknown-tag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/{id}", tapListingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Leaking kitchen tap"));

        mockMvc.perform(get("/api/listings/search").param("tag", "plumbing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(tapListingId));

        mockMvc.perform(get("/api/listings/search").param("tag", "PLUMBING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(tapListingId));

        mockMvc.perform(get("/api/listings/search").param("tag", "electrical"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", samProfileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(tapListingId));
    }

    @Test
    @Order(3)
    void putAndPatchPreserveUnchangedAndNullFields() throws Exception {
        String putProfile = """
                {
                  "name": "Sam Patel",
                  "email": "sam@example.test",
                  "description": "Customer in North District (updated)",
                  "areaTags": ["north-district", "central"]
                }
                """;
        mockMvc.perform(put("/api/profiles/{id}", samProfileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putProfile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(samProfileId))
                .andExpect(jsonPath("$.areaTags", containsInAnyOrder("north-district", "central")));

        // PATCH changing only name; explicit null email/description/areaTags must leave stored values unchanged
        String patchProfile = """
                {
                  "name": "Samuel Patel",
                  "email": null,
                  "description": null,
                  "areaTags": null
                }
                """;
        mockMvc.perform(patch("/api/profiles/{id}", samProfileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchProfile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Samuel Patel"))
                .andExpect(jsonPath("$.email").value("sam@example.test"))
                .andExpect(jsonPath("$.description").value("Customer in North District (updated)"))
                .andExpect(jsonPath("$.areaTags", containsInAnyOrder("north-district", "central")));

        String putListing = """
                {
                  "title": "Leaking kitchen tap (urgent)",
                  "description": "Kitchen tap leaks at the base when opened",
                  "categoryTags": ["plumbing", "kitchen"],
                  "customerId": %d
                }
                """.formatted(samProfileId);
        mockMvc.perform(put("/api/listings/{id}", tapListingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putListing))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tapListingId))
                .andExpect(jsonPath("$.categoryTags", containsInAnyOrder("plumbing", "kitchen")));

        String patchListing = """
                {
                  "title": "Leaking kitchen mixer tap",
                  "description": null
                }
                """;
        mockMvc.perform(patch("/api/listings/{id}", tapListingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchListing))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Leaking kitchen mixer tap"))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base when opened"))
                .andExpect(jsonPath("$.customerId").value(samProfileId));
    }

    @Test
    @Order(4)
    void errorCasesReturn400And404And409() throws Exception {
        // 400 invalid input
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"description\":\"\",\"areaTags\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest());

        // 404 missing records and unknown owner
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Broken hinge",
                                  "description": "Door hinge loose",
                                  "categoryTags": ["carpentry"],
                                  "customerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // 409 duplicate email (case-insensitive) on create, replace, and patch
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate Sam",
                                  "email": "SAM@EXAMPLE.TEST",
                                  "description": "Another user",
                                  "areaTags": ["south"]
                                }
                                """))
                .andExpect(status().isConflict());

        MvcResult secondProfile = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Rivera",
                                  "email": "alex@example.test",
                                  "description": "Customer in South District",
                                  "areaTags": ["south-district"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Long alexId = objectMapper.readTree(secondProfile.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/profiles/{id}", alexId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Rivera",
                                  "email": "SAM@example.test",
                                  "description": "Customer in South District",
                                  "areaTags": ["south-district"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", alexId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"sam@example.test\"}"))
                .andExpect(status().isConflict());
    }
}
