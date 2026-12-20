package com.example.country.controller;

import com.example.country.model.CountryData;
import com.example.country.model.CountryStatistics;
import com.example.country.service.CountryJdbcService;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/countries")
public class CountryController {
    private final CountryJdbcService service;

    public CountryController(CountryJdbcService service) {
        this.service = service;
    }

    @GetMapping
    public List<CountryData> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")
    public List<CountryData> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String capital,
            @RequestParam(required = false) String continent) {
        return service.search(name, capital, continent);
    }

    @GetMapping("/statistics")
    public CountryStatistics statistics() {
        return service.statistics();
    }

    @GetMapping("/{id}")
    public CountryData getById(@PathVariable String id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CountryData create(@RequestBody CountryData data, HttpServletRequest request) {
        VisaController.requireAdmin(request);
        VisaController.checkAction(request);
        return service.create(data);
    }

    @PutMapping("/{id}")
    public CountryData update(@PathVariable String id, @RequestBody CountryData data, HttpServletRequest request) {
        VisaController.requireAdmin(request);
        VisaController.checkAction(request);
        return service.update(id, data);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, HttpServletRequest request) {
        VisaController.requireAdmin(request);
        VisaController.checkAction(request);
        service.delete(id);
    }
}
