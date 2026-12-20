package com.example.country.controller;

import com.example.country.model.DemoDocumentData;
import com.example.country.model.VisaApplicationData;
import com.example.country.model.VisaApplicationForm;
import com.example.country.model.VisaData;
import com.example.country.service.VisaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class VisaController {
    private final VisaService service;
    private final String adminUsername;
    private final String adminPassword;

    public VisaController(VisaService service,
                          @Value("${visa.admin.username:}") String adminUsername,
                          @Value("${visa.admin.password:}") String adminPassword) {
        this.service = service;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @GetMapping("/api/countries/{id}/visas")
    public List<VisaData> forCountry(@PathVariable String id) {
        return service.getCountryVisas(id);
    }

    @GetMapping("/api/visas/affordable")
    public List<VisaData> affordable(@RequestParam double maxFee) {
        return service.affordable(maxFee);
    }

    @PostMapping("/api/countries/{id}/visas")
    @ResponseStatus(HttpStatus.CREATED)
    public VisaData create(@PathVariable String id, @RequestBody VisaData data, HttpServletRequest request) {
        requireAdmin(request);
        checkAction(request);
        return service.addVisa(id, data);
    }

    @PutMapping("/api/countries/{id}/visas")
    public VisaData update(@PathVariable String id, @RequestParam String type,
                           @RequestBody VisaData data, HttpServletRequest request) {
        requireAdmin(request);
        checkAction(request);
        return service.updateVisa(id, type, data);
    }

    @DeleteMapping("/api/countries/{id}/visas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @RequestParam String type, HttpServletRequest request) {
        requireAdmin(request);
        checkAction(request);
        service.deleteVisa(id, type);
    }

    @PostMapping("/api/visa-applications")
    @ResponseStatus(HttpStatus.CREATED)
    public VisaApplicationData submit(@RequestBody VisaApplicationForm form) {
        return service.submit(form);
    }

    @PostMapping(value = "/api/visa-applications/with-document", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public VisaApplicationData submitWithDocument(
            @RequestParam String applicantName, @RequestParam String citizenship,
            @RequestParam String countryId, @RequestParam String visaType,
            @RequestParam String purpose, @RequestParam String passportId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam MultipartFile document, @RequestParam MultipartFile photo, HttpServletRequest request) throws IOException {
        checkAction(request);
        VisaApplicationForm form = new VisaApplicationForm(applicantName, citizenship, countryId, visaType, purpose);
        return service.submitWithDocument(form, passportId, birthDate, expiryDate, document, photo);
    }

    @GetMapping("/api/visa-applications/admin/{reference}/document")
    public DemoDocumentData document(@PathVariable String reference, HttpServletRequest request,
                                     HttpServletResponse response) {
        requireAdmin(request);
        response.setHeader("Cache-Control", "no-store");
        return service.findDocument(reference);
    }

    @GetMapping("/api/visa-applications/{reference}")
    public VisaApplicationData track(@PathVariable String reference, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return service.find(reference);
    }

    @PostMapping("/api/visa-applications/admin/login")
    public Map<String, Boolean> login(@RequestBody Map<String, String> body,
                                      HttpServletRequest request) {
        checkAction(request);
        if (adminUsername.isBlank() || adminPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Admin login unavailable");
        }
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        if (!adminUsername.equals(username) || password == null || !MessageDigest.isEqual(adminPassword.getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute("visaAdmin", true);
        return Map.of("authenticated", true);
    }

    @GetMapping("/api/visa-applications/admin/list")
    public List<VisaApplicationData> list(HttpServletRequest request, HttpServletResponse response) {
        requireAdmin(request);
        response.setHeader("Cache-Control", "no-store");
        return service.getAll();
    }

    @PostMapping("/api/visa-applications/admin/{reference}/decision")
    public VisaApplicationData decide(@PathVariable String reference,
                                      @RequestBody Map<String, String> body,
                                      HttpServletRequest request) {
        requireAdmin(request);
        checkAction(request);
        return service.decide(reference, body.get("status"));
    }

    @PostMapping("/api/visa-applications/admin/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        checkAction(request);
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    static void requireAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("visaAdmin"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin login required");
        }
    }

    static void checkAction(HttpServletRequest request) {
        if (!"1".equals(request.getHeader("X-Visa-Action"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing action header");
        }
    }
}
