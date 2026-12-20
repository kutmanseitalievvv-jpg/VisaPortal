package com.example.country.repository;

import com.example.country.model.VisaData;
import java.util.List;

public interface VisaRepository {
    List<VisaData> all();
    List<VisaData> byCountry(String id);
    List<VisaData> affordable(double maxFee);
    List<String> types();
    void insert(VisaData visa);
    int update(String originalType, VisaData visa);
    int delete(String countryId, String type);
}
