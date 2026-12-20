package com.example.country.repository;

import com.example.country.model.VisaData;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JdbcVisaRepository implements VisaRepository {
    private final JdbcTemplate db;
    private final RowMapper<VisaData> mapper = new BeanPropertyRowMapper<>(VisaData.class);

    public JdbcVisaRepository(JdbcTemplate db) { this.db = db; }

    public List<VisaData> all() {
        return db.query("SELECT * FROM visas ORDER BY country_id, visa_type", mapper);
    }

    public List<VisaData> byCountry(String id) {
        return db.query("SELECT * FROM visas WHERE country_id=? ORDER BY visa_type", mapper, id);
    }

    public List<VisaData> affordable(double maxFee) {
        return db.query("SELECT * FROM visas WHERE fee_usd<=? ORDER BY fee_usd, country_id", mapper, maxFee);
    }

    public List<String> types() {
        return db.queryForList("SELECT name FROM visa_types ORDER BY name", String.class);
    }

    private void registerType(String type) {
        db.update("MERGE INTO visa_types(name) KEY(name) VALUES (?)", type);
    }

    public void insert(VisaData v) {
        registerType(v.getVisaType());
        db.update("INSERT INTO visas(country_id,visa_type,validity_days,fee_usd) VALUES (?,?,?,?)",
            v.getCountryId(), v.getVisaType(), v.getValidityDays(), v.getFeeUsd());
    }

    public int update(String originalType, VisaData v) {
        registerType(v.getVisaType());
        return db.update("""
            UPDATE visas SET visa_type=?, validity_days=?, fee_usd=?
            WHERE country_id=? AND visa_type=?
            """, v.getVisaType(), v.getValidityDays(), v.getFeeUsd(), v.getCountryId(), originalType);
    }

    public int delete(String id, String type) {
        return db.update("DELETE FROM visas WHERE country_id=? AND visa_type=?", id, type);
    }
}
