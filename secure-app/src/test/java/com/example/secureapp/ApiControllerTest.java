package com.example.secureapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    @WithMockUser(authorities = "VIEW_INFO")
    void infoReturnsRandomStats() throws Exception {
        mvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("MVC application"))
                .andExpect(jsonPath("$.randomNumber").isNumber())
                .andExpect(jsonPath("$.requestId").isString());
    }

    @Test
    void infoRequiresLogin() throws Exception {
        mvc.perform(get("/info"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(authorities = "VIEW_ADMIN")
    void infoRequiresViewInfoPermission() throws Exception {
        mvc.perform(get("/info")).andExpect(status().isForbidden());
    }

    @Test
    void aboutIsPublic() throws Exception {
        mvc.perform(get("/about")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "VIEW_ADMIN")
    void adminAllowedWithViewAdmin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "VIEW_INFO")
    void adminForbiddenWithoutViewAdmin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/blocked-users")).andExpect(status().isForbidden());
    }
}
