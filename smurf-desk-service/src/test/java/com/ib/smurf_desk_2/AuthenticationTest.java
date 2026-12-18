package com.ib.smurf_desk_2;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void bearerAuthentication() throws Exception {
        mvc.perform(get("/api/v1/smurfs")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-user\",\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-user\",\"password\":\"test-password\"}"))
            .andExpect(status().isOk()).andReturn();
        var matcher = Pattern.compile("\\\"accessToken\\\":\\\"([^\\\"]+)\\\"")
            .matcher(login.getResponse().getContentAsString());
        assertTrue(matcher.find());
        String token = matcher.group(1);
        mvc.perform(get("/api/v1/smurfs").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
        mvc.perform(get("/api/v1/smurfs").header("Authorization", "Bearer invalid"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/departments").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Test\"}"))
            .andExpect(status().isCreated());
    }
}
