package com.example.country.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class VisaNotFoundException extends ResponseStatusException {
    public VisaNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Виза не найдена");
    }
}
