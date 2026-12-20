package com.example.country;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:countryTestDB;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class CountryApiTests {
    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;

    private MockHttpSession admin() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("visaAdmin", true);
        return session;
    }

    @Test
    void catalogChangesRequireAdminAndActionHeader() throws Exception {
        mockMvc.perform(delete("/api/countries/C001")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/countries/C001").session(admin())).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/countries/C001")).andExpect(status().isOk());
    }

    private static final String NEW_COUNTRY = """
      {"id":"C020","name":"Test Country","capital":"Test City",
       "continent":"Asia"}
      """;

    @Test
    void seedsExpandedCatalog() {
        Integer n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM countries", Integer.class);
        Integer visas = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM visas", Integer.class);
        assertThat(n).isEqualTo(24);
        assertThat(visas).isEqualTo(146);
        assertThat(jdbcTemplate.queryForObject("SELECT MIN(n) FROM (SELECT COUNT(*) AS n FROM visas GROUP BY country_id)", Integer.class)).isEqualTo(6);
    }


    @Test
    void readsAndSearchesCountries() throws Exception {
        mockMvc.perform(get("/api/countries/C001"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Japan"));
        mockMvc.perform(get("/api/countries/search").param("capital", "tokyo"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value("C001"));
        mockMvc.perform(get("/api/countries/C999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void allCrudOperationsWork() throws Exception {
        mockMvc.perform(post("/api/countries").session(admin()).header("X-Visa-Action", "1")
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_COUNTRY))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/countries/C020"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Test Country"));
        mockMvc.perform(put("/api/countries/C020").session(admin()).header("X-Visa-Action", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_COUNTRY.replace("Test City", "New Test City")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.capital").value("New Test City"));
        mockMvc.perform(delete("/api/countries/C020").session(admin()).header("X-Visa-Action", "1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/countries/C020"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputAndDuplicateId() throws Exception {
        mockMvc.perform(post("/api/countries").session(admin()).header("X-Visa-Action", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_COUNTRY.replace("Test Country", "")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/countries").session(admin()).header("X-Visa-Action", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_COUNTRY.replace("C020", "C001")))
                .andExpect(status().isConflict());
    }

    @Test
    void statisticsAndOldVisaRecords() throws Exception {
        mockMvc.perform(get("/api/countries/statistics"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.countryCount").value(24));
        mockMvc.perform(get("/api/countries/C001/visas"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].visaType").value(org.hamcrest.Matchers.hasItem("Tourist Visa")));
    }

    @Test
    void manageVisa() throws Exception {
        String path = "/api/countries/C001/visas";
        String body = """
            {"visaType":"Research Visa","validityDays":30,"feeUsd":20}
            """;
        mockMvc.perform(post(path).session(admin()).header("X-Visa-Action","1")
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mockMvc.perform(put(path).param("type","Research Visa").session(admin()).header("X-Visa-Action","1")
                .contentType(MediaType.APPLICATION_JSON).content(body.replace("30","60")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.validityDays").value(60));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT validity_days FROM visas WHERE country_id='C001' AND visa_type='Research Visa'",
                Integer.class)).isEqualTo(60);
        mockMvc.perform(delete(path).param("type","Research Visa").session(admin()).header("X-Visa-Action","1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(path).param("type","Research Visa").session(admin()).header("X-Visa-Action","1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void protectVisaChanges() throws Exception {
        String path = "/api/countries/C001/visas";
        mockMvc.perform(delete(path).param("type","Tourist Visa")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(path).session(admin()).param("type","Tourist Visa"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/ui/countries/C001/visas")).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/ui/countries/C001/visas/delete").session(admin())
                .param("type","Tourist Visa").param("token","wrong")).andExpect(status().isForbidden());
    }

    @Test
    void invalidVisa() throws Exception {
        mockMvc.perform(put("/api/countries/C001/visas").session(admin()).header("X-Visa-Action","1")
                .param("type","Tourist Visa").contentType(MediaType.APPLICATION_JSON)
                .content("{\"visaType\":\"Tourist Visa\",\"validityDays\":0,\"feeUsd\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sameTypeInSeveralCountries() {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(DISTINCT c.id) FROM countries c
                JOIN visas v ON c.id=v.country_id JOIN visa_types t ON t.name=v.visa_type
                WHERE t.name='Tourist Visa'
                """, Integer.class);
        assertThat(count).isGreaterThan(1);
    }
}
