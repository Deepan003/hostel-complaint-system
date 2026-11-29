package com.deepan.hostelcomplaints;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test: starts the whole app with the in-memory H2 database
 * and sends real HTTP-like requests through MockMvc, including security checks.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ComplaintApiTest {

    private static final String WARDEN = "warden@hostel.local";
    private static final String WARDEN_PASSWORD = "warden123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void fullComplaintLifeCycle() throws Exception {
        registerStudent("Asha", "asha@test.com", "secret123", "B-204");

        // 1. Student raises a complaint -> 201, status OPEN
        String body = mvc.perform(post("/api/complaints")
                        .with(httpBasic("asha@test.com", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Wi-Fi down", "description": "No internet on 2nd floor since morning", "category": "INTERNET"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.roomNumber").value("B-204"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        // 2. Student sees it in "my complaints"
        mvc.perform(get("/api/complaints/my").with(httpBasic("asha@test.com", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Wi-Fi down"));

        // 3. Warden moves it to IN_PROGRESS with a note
        mvc.perform(patch("/api/complaints/" + id + "/status")
                        .with(httpBasic(WARDEN, WARDEN_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "IN_PROGRESS", "note": "Router being replaced"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.wardenNote").value("Router being replaced"));

        // 4. Going backwards is rejected -> 400
        mvc.perform(patch("/api/complaints/" + id + "/status")
                        .with(httpBasic(WARDEN, WARDEN_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "OPEN"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentsCannotUseWardenEndpoints() throws Exception {
        registerStudent("Ravi", "ravi@test.com", "secret123", "C-310");

        mvc.perform(get("/api/complaints").with(httpBasic("ravi@test.com", "secret123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestsWithoutLoginAreRejected() throws Exception {
        mvc.perform(get("/api/complaints/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidRegistrationReturnsFieldErrors() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": "not-an-email", "password": "123", "roomNumber": "A-1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    void wardenSeesStatusSummary() throws Exception {
        String body = mvc.perform(get("/api/complaints/stats").with(httpBasic(WARDEN, WARDEN_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode stats = json.readTree(body);
        // all three statuses are always present
        org.junit.jupiter.api.Assertions.assertTrue(stats.has("OPEN"));
        org.junit.jupiter.api.Assertions.assertTrue(stats.has("IN_PROGRESS"));
        org.junit.jupiter.api.Assertions.assertTrue(stats.has("RESOLVED"));
    }

    private void registerStudent(String name, String email, String password, String room) throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "email": "%s", "password": "%s", "roomNumber": "%s"}
                                """.formatted(name, email, password, room)))
                .andExpect(status().isCreated());
    }
}
