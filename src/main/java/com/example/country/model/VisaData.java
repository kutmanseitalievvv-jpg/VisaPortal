package com.example.country.model;

public class VisaData {
    private String countryId;
    private String visaType;
    private Integer validityDays;
    private Double feeUsd;

    public VisaData() {}

    public String getCountryId() {
        return countryId;
    }
    public void setCountryId(String countryId) {
        this.countryId = countryId;
    }
    public String getVisaType() {
        return visaType;
    }
    public void setVisaType(String visaType) {
        this.visaType = visaType;
    }
    public Integer getValidityDays() {
        return validityDays;
    }
    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }
    public Double getFeeUsd() {
        return feeUsd;
    }
    public void setFeeUsd(Double feeUsd) {
        this.feeUsd = feeUsd;
    }
}
