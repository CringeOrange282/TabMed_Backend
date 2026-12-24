package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class AuthControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldFailValidationOnShortPassword() throws Exception {
        RegisterRequest request = new RegisterRequest("javaworld@gmail.com", "123", Role.PATIENT);
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

    @Test
    void shouldCompleteFullAuthFlow() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("javaworld@gmail.com", "123456", Role.PATIENT);
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest))).andExpect(status().isOk());

        LoginRequest loginRequest = new LoginRequest("javaworld@gmail.com", "123456");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))).andExpect(status().isOk()).andReturn();

        String responseJson = loginResult.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseJson, AuthResponse.class);

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + authResponse.accessToken()))
                .andExpect(status().isOk());

        RefreshTokenRequest refreshTokenRequest = new RefreshTokenRequest(authResponse.refreshToken());
        MvcResult refreshTokenResult = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshTokenRequest))).andExpect(status().isOk()).andReturn();
        String refreshTokenResultJson = refreshTokenResult.getResponse().getContentAsString();
        TokenRefreshResponse tokenRefreshResponse = objectMapper.readValue(refreshTokenResultJson, TokenRefreshResponse.class);
        RefreshTokenRequest logoutRequest = new RefreshTokenRequest(tokenRefreshResponse.refreshToken());
        mockMvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logoutRequest))).andExpect(status().isNoContent());

    }
}