package com.example.country.service;

import com.example.country.model.CountryData;
import com.example.country.repository.VisaRepository;
import com.example.country.model.DemoDocumentData;
import com.example.country.model.VisaApplicationData;
import com.example.country.model.VisaApplicationForm;
import com.example.country.model.VisaData;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VisaService {
    private final JdbcTemplate jdbcTemplate;
    private final CountryJdbcService countries;
    private final VisaRepository visas;

    private final BeanPropertyRowMapper<VisaApplicationData> applicationMapper =
            new BeanPropertyRowMapper<>(VisaApplicationData.class);

    public VisaService(JdbcTemplate jdbcTemplate, CountryJdbcService countries, VisaRepository visas) {
        this.visas = visas;
        this.jdbcTemplate = jdbcTemplate;
        this.countries = countries;
    }

    public List<VisaData> getCountryVisas(String countryId) {
        countries.getById(countryId);
        return visas.byCountry(countryId);
    }

    public List<VisaData> allVisas() {
        return visas.all();
    }

    public List<String> visaTypes() {
        return visas.types();
    }

    public List<VisaData> affordable(double maxFee) {
        if (!Double.isFinite(maxFee) || maxFee < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid maximum fee");
        }
        return visas.affordable(maxFee);
    }

    private void validateVisa(String countryId, VisaData visa) {
        countries.getById(countryId);
        if (visa == null || visa.getVisaType() == null || visa.getVisaType().isBlank()
                || visa.getVisaType().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите тип визы");
        }
        if (visa.getCountryId() != null && !countryId.equals(visa.getCountryId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Проверьте код страны");
        }
        if (visa.getValidityDays() == null || visa.getValidityDays() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Срок должен быть больше нуля");
        }
        Double fee = visa.getFeeUsd();
        if (fee == null || fee < 0 || !Double.isFinite(fee)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Проверьте сумму сбора");
        }
        visa.setCountryId(countryId);
        visa.setVisaType(visa.getVisaType().trim());
    }

    @Transactional
    public VisaData addVisa(String countryId, VisaData visa) {
        validateVisa(countryId, visa);
        try {
            visas.insert(visa);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Такая виза уже существует");
        }
        return visa;
    }

    @Transactional
    public VisaData updateVisa(String countryId, String oldType, VisaData visa) {
        validateVisa(countryId, visa);
        try {
            if (visas.update(oldType, visa) == 0) throw new VisaNotFoundException();
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Такая виза уже существует");
        }
        return visa;
    }

    public void deleteVisa(String countryId, String type) {
        if (visas.delete(countryId, type) == 0) throw new VisaNotFoundException();
    }

    public VisaApplicationData submit(VisaApplicationForm form) {
        if (form == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Application is required");
        }
        String name = checkText(form.getApplicantName(), 120);
        String citizenship = checkText(form.getCitizenship(), 100);
        String countryId = checkText(form.getCountryId(), 100);
        String visaType = checkText(form.getVisaType(), 255);
        String purpose = checkText(form.getPurpose(), 300);
        CountryData country = countries.getById(countryId);
        VisaData selectedVisa = null;
        for (VisaData visa : visas.byCountry(countryId)) {
            if (visaType.equals(visa.getVisaType())) {
                selectedVisa = visa;
                break;
            }
        }
        if (selectedVisa == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an available visa");
        }
        String reference = UUID.randomUUID().toString();
        String sql = "INSERT INTO web_visa_applications (reference, applicant_name, citizenship, country_id, country_name, visa_type, purpose, validity_days, fee_usd, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        jdbcTemplate.update(sql, reference, name, citizenship, countryId, country.getName(),
                visaType, purpose, selectedVisa.getValidityDays(), selectedVisa.getFeeUsd());
        return find(reference);
    }

    public VisaApplicationData find(String reference) {
        String sql = "SELECT * FROM web_visa_applications WHERE reference = ?";
        List<VisaApplicationData> list = jdbcTemplate.query(sql, applicationMapper, reference);
        if (list.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        }
        return list.get(0);
    }

    public List<VisaApplicationData> getAll() {
        String sql = "SELECT * FROM web_visa_applications ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, applicationMapper);
    }

    public VisaApplicationData decide(String reference, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid decision");
        }
        find(reference);
        String sql = "UPDATE web_visa_applications SET status = ?, decided_at = CURRENT_TIMESTAMP WHERE reference = ? AND status = 'PENDING'";
        int rows = jdbcTemplate.update(sql, status, reference);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Application already decided");
        }
        return find(reference);
    }

    private String checkText(String text, int maxLength) {
        if (text == null || text.isBlank() || text.length() > maxLength) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid application data");
        }
        return text.trim();
    }

    @Transactional
    public VisaApplicationData submitWithDocument(VisaApplicationForm form, String passportId,
                                      LocalDate birthDate, LocalDate expiryDate,
                                      MultipartFile document, MultipartFile photo) throws IOException {
        if (passportId == null || !passportId.matches("[0-9]{6}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use six digits");
        }
        if (birthDate == null || expiryDate == null || birthDate.isAfter(LocalDate.now())
                || !expiryDate.isAfter(LocalDate.now()) || !expiryDate.isAfter(birthDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid dates");
        }
        checkSample(document, "document.png");
        checkSample(photo, "photo.png");
        VisaApplicationData application = submit(form);
        String sql = "INSERT INTO web_demo_documents (reference, passport_id, birth_date, expiry_date, photo_submitted) VALUES (?, ?, ?, ?, TRUE)";
        jdbcTemplate.update(sql, application.getReference(), passportId, birthDate, expiryDate);
        return application;
    }

    private void checkSample(MultipartFile file, String fileName) throws IOException {
        byte[] sample;
        try (var input = new ClassPathResource("static/" + fileName).getInputStream()) {
            sample = input.readAllBytes();
        }
        if (file.isEmpty() || file.getSize() != sample.length
                || !Arrays.equals(file.getBytes(), sample)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Upload the supplied " + fileName + " only");
        }
    }

    public DemoDocumentData findDocument(String reference) {
        String sql = "SELECT passport_id, birth_date, expiry_date, photo_submitted FROM web_demo_documents WHERE reference = ?";
        List<DemoDocumentData> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(DemoDocumentData.class), reference);
        if (list.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }
        return list.get(0);
    }
}
