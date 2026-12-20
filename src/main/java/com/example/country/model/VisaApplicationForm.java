package com.example.country.model;


public class VisaApplicationForm {
    private String applicantName;
    private String citizenship;
    private String countryId;
    private String visaType;
    private String purpose;

    public VisaApplicationForm() {}

    public VisaApplicationForm(String applicantName, String citizenship, String countryId, String visaType, String purpose) {
        this.applicantName = applicantName;
        this.citizenship = citizenship;
        this.countryId = countryId;
        this.visaType = visaType;
        this.purpose = purpose;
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

}
