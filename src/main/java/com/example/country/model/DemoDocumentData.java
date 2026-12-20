package com.example.country.model;

import java.time.LocalDate;

public class DemoDocumentData {
    private String passportId;
    private LocalDate birthDate;
    private LocalDate expiryDate;
    private boolean photoSubmitted;

    public DemoDocumentData() {}

    public String getPassportId() {
        return passportId;
    }
    public void setPassportId(String passportId) {
        this.passportId = passportId;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isPhotoSubmitted() {
        return photoSubmitted;
    }
    public void setPhotoSubmitted(boolean photoSubmitted) {
        this.photoSubmitted = photoSubmitted;
    }

}
