package com.example.country.model;

import java.time.LocalDateTime;

public class VisaApplicationData {
    private String reference;
    private String applicantName;
    private String citizenship;
    private String countryId;
    private String countryName;
    private String visaType;
    private String purpose;
    private int validityDays;
    private double feeUsd;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime decidedAt;

    public VisaApplicationData() {}

    public String getReference() {
        return reference;
    }
    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getApplicantName() {
        return applicantName;
    }
    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getCitizenship() {
        return citizenship;
    }
    public void setCitizenship(String citizenship) {
        this.citizenship = citizenship;
    }

    public String getCountryId() {
        return countryId;
    }
    public void setCountryId(String countryId) {
        this.countryId = countryId;
    }

    public String getCountryName() {
        return countryName;
    }
    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getVisaType() {
        return visaType;
    }
    public void setVisaType(String visaType) {
        this.visaType = visaType;
    }

    public String getPurpose() {
        return purpose;
    }
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public int getValidityDays() {
        return validityDays;
    }
    public void setValidityDays(int validityDays) {
        this.validityDays = validityDays;
    }

    public double getFeeUsd() {
        return feeUsd;
    }
    public void setFeeUsd(double feeUsd) {
        this.feeUsd = feeUsd;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
    public void setDecidedAt(LocalDateTime decidedAt) {
        this.decidedAt = decidedAt;
    }

}
