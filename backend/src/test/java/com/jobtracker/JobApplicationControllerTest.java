package com.jobtracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:jobtracker_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "cors.allowed-origins=http://localhost:5173,https://*.vercel.app"
})
class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JobApplicationRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void healthAndRootEndpointsReturnUp() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("CONNECTED"));
    }

    @Test
    void fullCrudLifecycleWorks() throws Exception {
        JobApplication payload = new JobApplication();
        payload.setCompany("Acme Corp");
        payload.setRole("Backend Engineer");
        payload.setAppliedDate(LocalDate.of(2026, 12, 20));
        payload.setStatus("APPLIED");
        payload.setNotes("Referred by friend");

        // Create
        MvcResult createdResult = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.company").value("Acme Corp"))
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();

        JobApplication created = objectMapper.readValue(
                createdResult.getResponse().getContentAsString(), JobApplication.class);

        // Read list & single
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].company").value("Acme Corp"));

        mockMvc.perform(get("/api/applications/{id}", created.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Backend Engineer"));

        // Update
        created.setStatus("INTERVIEW");
        created.setNotes("Round 1 scheduled");
        mockMvc.perform(put("/api/applications/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"))
                .andExpect(jsonPath("$.notes").value("Round 1 scheduled"));

        // Delete
        mockMvc.perform(delete("/api/applications/{id}", created.getId()))
                .andExpect(status().isNoContent());

        // Verify deleted returns 404
        mockMvc.perform(get("/api/applications/{id}", created.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validationRejectsInvalidPayloadAndReturns400() throws Exception {
        String badJson = "{\"company\":\"\",\"role\":\"Engineer\",\"appliedDate\":\"2026-12-20\",\"status\":\"UNKNOWN\"}";

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.company").exists())
                .andExpect(jsonPath("$.fields.status").exists());
    }

    @Test
    void corsAllowsConfiguredVercelOriginPattern() throws Exception {
        mockMvc.perform(options("/api/applications")
                        .header("Origin", "https://job-tracker-demo.vercel.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://job-tracker-demo.vercel.app"));
    }
}
