package com.example.country;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:countryWebTest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class CountryWebTests {
    @Autowired MockMvc mvc;

    @Test
    void rendersPortal() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Japan")))
                .andExpect(content().string(containsString("Canada")))
                .andExpect(content().string(containsString("Student Visa")))
                .andExpect(content().string(not(containsString("DEMO ·"))))
                .andExpect(content().string(not(containsString("Учебный проект"))))
                .andExpect(content().string(not(containsString("href=\"/admin"))));
        mvc.perform(get("/admin")).andExpect(status().isOk())
                .andExpect(view().name("admin"))
                .andExpect(content().string(containsString("id=\"username\"")))
                .andExpect(content().string(containsString("id=\"password\"")));
        mvc.perform(get("/admin.html")).andExpect(status().isOk()).andExpect(view().name("admin"));
    }

    @Test
    void onlyAdminCanManageCountries() throws Exception {
        mvc.perform(get("/ui/countries")).andExpect(redirectedUrl("/admin"));
        mvc.perform(post("/ui/countries/delete/C001").param("token", "wrong"))
                .andExpect(status().isUnauthorized());

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("visaAdmin", true);
        mvc.perform(get("/ui/countries").session(session))
                .andExpect(status().isOk()).andExpect(view().name("countries"));
        mvc.perform(get("/ui/countries/new").session(session))
                .andExpect(status().isOk()).andExpect(view().name("country-form"));
        mvc.perform(get("/ui/countries/edit/C001").session(session))
                .andExpect(status().isOk()).andExpect(view().name("country-form"));
        String token = (String) session.getAttribute("countryFormToken");
        mvc.perform(post("/ui/countries/delete/C001").session(session).param("token", "wrong"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/ui/countries/save").session(session)
                .param("token", token).param("editing", "false")
                .param("id", "WEBTEST")
                .param("name", "Demo Country").param("capital", "Demo City")
                .param("continent", "Demo"))
                .andExpect(redirectedUrl("/ui/countries"));
        mvc.perform(get("/api/countries/WEBTEST"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Demo Country"));
        mvc.perform(post("/ui/countries/save").session(session)
                .param("token", token).param("editing", "true")
                .param("id", "WEBTEST")
                .param("name", "Demo Country").param("capital", "Updated City")
                .param("continent", "Demo"))
                .andExpect(redirectedUrl("/ui/countries"));
        mvc.perform(get("/api/countries/WEBTEST"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.capital").value("Updated City"));
        mvc.perform(post("/ui/countries/delete/WEBTEST").session(session).param("token", token))
                .andExpect(redirectedUrl("/ui/countries"));
        mvc.perform(get("/api/countries/WEBTEST")).andExpect(status().isNotFound());
    }
}
