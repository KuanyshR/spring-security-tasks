package com.example.secureapp;

import com.example.secureapp.security.LoginAttemptService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LoginFlowTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    LoginAttemptService attempts;

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/login").with(csrf()).param("email", email).param("password", password));
    }

    @Test
    void seededUserCanLogIn() throws Exception {
        login("alice@example.com", "Alice#2026")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        login("carol@example.com", "wrong").andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void blocksUserAfterThreeFailuresEvenWithCorrectPassword() throws Exception {
        login("bob@example.com", "bad1").andExpect(redirectedUrl("/login?error"));
        login("bob@example.com", "bad2").andExpect(redirectedUrl("/login?error"));
        login("bob@example.com", "bad3").andExpect(redirectedUrl("/login?locked"));

        // correct password is refused while blocked
        login("bob@example.com", "Bob#2026").andExpect(redirectedUrl("/login?locked"));
        assertThat(attempts.isBlocked("bob@example.com")).isTrue();

        // and the admin endpoint lists the blocked user
        mvc.perform(get("/admin/blocked-users")
                        .with(user("carol@example.com").authorities(new SimpleGrantedAuthority("VIEW_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("bob@example.com"));
    }
}
