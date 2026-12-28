package com.vfk.javawebapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthTests {
    @Autowired
    MockMvc mvc;

    @Test
    void protectedRouteNeedsToken() throws Exception {
        mvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void sixthLoginIsBlocked() throws Exception {
        var login = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"no@test.com\",\"password\":\"wrongpass\"}");
        for (int i = 0; i < 5; i++) {
            mvc.perform(login).andExpect(status().isUnauthorized());
        }
        mvc.perform(login).andExpect(status().isTooManyRequests());
    }
}
