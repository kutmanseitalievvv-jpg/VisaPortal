package com.example.country.service;

import com.example.country.model.CountryData;
import com.example.country.model.CountryStatistics;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class CountryJdbcService {

    private final JdbcTemplate jdbcTemplate;

    private final BeanPropertyRowMapper<CountryData> mapper =
            new BeanPropertyRowMapper<>(CountryData.class);

    public CountryJdbcService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CountryData> getAll() {
        String sql = "SELECT * FROM countries ORDER BY sort_order";
        return jdbcTemplate.query(sql, mapper);
    }

    public CountryData getById(String id) {
        String sql = "SELECT * FROM countries WHERE id = ?";

        List<CountryData> countries = jdbcTemplate.query(sql, mapper, id);

        if (countries.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Country not found");
        }
        return countries.get(0);
    }

    public CountryData create(CountryData country) {
        validate(country);

        String id = country.getId();

        checkId(id);
        String sql = "INSERT INTO countries (id, name, capital, continent) VALUES (?, ?, ?, ?)";

        try {
            jdbcTemplate.update(sql,
                    id,
                    country.getName(),
                    country.getCapital(),
                    country.getContinent());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "ID already exists");
        }
        return getById(id);
    }

    public CountryData update(String id, CountryData country) {
        validate(country);

        if (country.getId() != null && !id.equals(country.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "ID cannot be changed");
        }
        String sql = "UPDATE countries SET name = ?, capital = ?, continent = ? WHERE id = ?";

        int rows = jdbcTemplate.update(sql,
                country.getName(),
                country.getCapital(),
                country.getContinent(),
                id);

        if (rows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Country not found");
        }
        return getById(id);
    }

    public void delete(String id) {
        String sql = "DELETE FROM countries WHERE id = ?";

        int rows = jdbcTemplate.update(sql, id);

        if (rows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Country not found");
        }
    }

    public List<CountryData> search(String name, String capital,
                                    String continent) {
        String sql = "SELECT * FROM countries WHERE LOWER(name) LIKE ? AND LOWER(capital) LIKE ? AND LOWER(continent) LIKE ? ORDER BY sort_order";
        return jdbcTemplate.query(sql, mapper,
                pattern(name),
                pattern(capital),
                pattern(continent));
    }

    private String pattern(String text) {
        if (text == null) {
            return "%";
        }
        return "%" + text.toLowerCase(Locale.ROOT) + "%";
    }

    public CountryStatistics statistics() {
        String sql = "SELECT COUNT(*) AS country_count FROM countries";
        return jdbcTemplate.queryForObject(sql,
                new BeanPropertyRowMapper<>(CountryStatistics.class));
    }

    private void checkId(String id) {
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,100}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID");
        }
        if (id.equals("search") || id.equals("statistics")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID");
        }
    }

    private void validate(CountryData country) {

        if (country == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Country is required");
        }
        checkText(country.getName(), 255);
        checkText(country.getCapital(), 255);
        checkText(country.getContinent(), 255);
    }

    private void checkText(String text, int maxLength) {
        if (text == null || text.isBlank() || text.length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid text");
        }
    }

}
