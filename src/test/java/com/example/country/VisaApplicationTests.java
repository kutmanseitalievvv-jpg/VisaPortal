package com.example.country;

import com.example.country.model.VisaApplicationForm;
import com.example.country.service.VisaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:visaWebTest;DB_CLOSE_DELAY=-1", "visa.admin.password=test-password"})
@AutoConfigureMockMvc
@Transactional
class VisaApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired VisaService service;

    @Test
    void rejectsMissingLoginAndWrongCredentials() throws Exception {
        String path = "/api/visa-applications/admin/login";
        for (String body : new String[]{
                "{\"password\":\"test-password\"}",
                "{\"username\":\"wrong\",\"password\":\"test-password\"}",
                "{\"username\":\"admin\",\"password\":\"wrong\"}"}) {
            mvc.perform(post(path).header("X-Visa-Action", "1")
                            .contentType("application/json").content(body))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/api/visa-applications/admin/list")).andExpect(status().isUnauthorized());
    }

    @Test
    void submitAndApprove() throws Exception {
        var form = new VisaApplicationForm("Алия Светлова", "Kyrgyzstan", "C001", "Tourist Visa", "Туризм");
        String reference = service.submit(form).getReference();
        String decision = "/api/visa-applications/admin/" + reference + "/decision";
        mvc.perform(get("/api/visa-applications/" + reference))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(post(decision).header("X-Visa-Action", "1").contentType("application/json").content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isUnauthorized());
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/visa-applications/admin/login")
                        .header("X-Visa-Action", "1").contentType("application/json").content("{\"username\":\"admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/visa-applications/admin/list").session(session)).andExpect(status().isOk());
        mvc.perform(post(decision).session(session).contentType("application/json").content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post(decision).session(session).header("X-Visa-Action", "1").contentType("application/json").content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(get("/api/visa-applications/" + reference)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(post(decision).session(session).header("X-Visa-Action", "1").contentType("application/json").content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/visa-applications/admin/logout").session(session).header("X-Visa-Action", "1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsUnknownVisa() throws Exception {
        mvc.perform(post("/api/visa-applications").contentType("application/json")
                .content("{\"applicantName\":\"Алия Светлова\",\"citizenship\":\"Kyrgyzstan\",\"countryId\":\"C001\",\"visaType\":\"Unknown\",\"purpose\":\"Demo\"}"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void acceptsOnlyPortalFiles() throws Exception {
        byte[] sample;
        try (var input = new ClassPathResource("static/document.png").getInputStream()) {
            sample = input.readAllBytes();
        }
        byte[] portrait;
        try (var input = new ClassPathResource("static/photo.png").getInputStream()) {
            portrait = input.readAllBytes();
        }
        MockMultipartFile photo = new MockMultipartFile("photo", "photo.png", "image/png", portrait);
        MockMultipartFile file = new MockMultipartFile("document", "document.png", "image/png", sample);
        mvc.perform(multipart("/api/visa-applications/with-document").file(file).file(photo)
                        .header("X-Visa-Action", "1")
                        .param("applicantName", "Алия Светлова").param("citizenship", "Kyrgyzstan")
                        .param("countryId", "C001").param("visaType", "Tourist Visa").param("purpose", "Туризм")
                        .param("passportId", "000001").param("birthDate", "2000-01-01").param("expiryDate", "2099-12-31"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"));
        MockMultipartFile invalid = new MockMultipartFile("document", "invalid.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/visa-applications/with-document").file(invalid).file(photo)
                        .header("X-Visa-Action", "1")
                        .param("applicantName", "Алия Светлова").param("citizenship", "Kyrgyzstan")
                        .param("countryId", "C001").param("visaType", "Tourist Visa").param("purpose", "Туризм")
                        .param("passportId", "000001").param("birthDate", "2000-01-01").param("expiryDate", "2099-12-31"))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/visa-applications/with-document").file(file)
                        .header("X-Visa-Action", "1")
                        .param("applicantName", "Алия Светлова").param("citizenship", "Kyrgyzstan")
                        .param("countryId", "C001").param("visaType", "Tourist Visa").param("purpose", "Туризм")
                        .param("passportId", "000001").param("birthDate", "2000-01-01").param("expiryDate", "2099-12-31"))
                .andExpect(status().isBadRequest());
        MockMultipartFile invalidPhoto = new MockMultipartFile("photo", "invalid.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/visa-applications/with-document").file(file).file(invalidPhoto)
                        .header("X-Visa-Action", "1")
                        .param("applicantName", "Алия Светлова").param("citizenship", "Kyrgyzstan")
                        .param("countryId", "C001").param("visaType", "Tourist Visa").param("purpose", "Туризм")
                        .param("passportId", "000001").param("birthDate", "2000-01-01").param("expiryDate", "2099-12-31"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/visa-applications/admin/example/document")).andExpect(status().isUnauthorized());
    }
}
