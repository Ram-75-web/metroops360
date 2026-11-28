package com.metroops360.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.metroops360.demo.dto.CreateRecordRequest;
import com.metroops360.demo.dto.LoginRequest;
import com.metroops360.demo.dto.LoginResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MetroRecordControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String obtainToken(String username, String password) throws Exception {
        LoginRequest loginRequest = new LoginRequest(username, password);

        String responseContent = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        LoginResponse loginResponse = objectMapper.readValue(responseContent, LoginResponse.class);
        return loginResponse.getToken();
    }

    @Test
    @DisplayName("Unauthenticated request to /api/records is rejected")
    void unauthenticatedRequestRejected() throws Exception {
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Login with valid admin credentials succeeds")
    void adminLoginSucceeds() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin", "admin123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Create record with validation failure returns 400 Bad Request")
    void createRecordValidationFailureReturns400() throws Exception {
        String adminToken = obtainToken("admin", "admin123");

        CreateRecordRequest invalidRequest = new CreateRecordRequest("", "");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.recordName").exists())
                .andExpect(jsonPath("$.fieldErrors.stationCode").exists());
    }

    @Test
    @DisplayName("Operator attempting to delete Miyapur record returns 403 Forbidden")
    void operatorCannotDeleteOtherStationRecord() throws Exception {
        String operatorToken = obtainToken("operator1", "operator123");

        // Record 2 in DB is Miyapur inspection
        mockMvc.perform(delete("/api/records/2")
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("You cannot delete records belonging to another station"));
    }

    @Test
    @DisplayName("Search records with pagination and station filtering succeeds")
    void searchRecordsWithPaginationSucceeds() throws Exception {
        String adminToken = obtainToken("admin", "admin123");

        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("stationCode", "AMEERPET")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.pageNo").value(0));
    }
}
