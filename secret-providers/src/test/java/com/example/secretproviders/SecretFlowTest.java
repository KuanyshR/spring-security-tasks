package com.example.secretproviders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecretFlowTest {

    @Autowired
    MockMvc mvc;

    @Test
    @WithMockUser(authorities = "STANDARD")
    void secretCanBeReadExactlyOnce() throws Exception {
        MvcResult created = mvc.perform(post("/secrets").param("text", "top secret").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String link = (String) created.getFlashMap().get("link");
        String path = URI.create(link).getPath();

        // opening the link does not consume the secret
        mvc.perform(get(path)).andExpect(status().isOk());
        mvc.perform(get(path)).andExpect(status().isOk());

        // first reveal works
        mvc.perform(post(path).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("top secret")));

        // afterwards it is gone
        mvc.perform(post(path).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "STANDARD")
    void unknownTokenIsNotFound() throws Exception {
        mvc.perform(get("/s/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "SOMETHING_ELSE")
    void usersWithoutStandardPermissionAreForbidden() throws Exception {
        mvc.perform(get("/")).andExpect(status().isForbidden());
        mvc.perform(post("/secrets").param("text", "x").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void anonymousUsersAreSentToLogin() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
