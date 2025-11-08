package com.clinic.clinic_management.repository;

import com.clinic.clinic_management.entity.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PatientJdbcRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int save(Patient patient) {
        String sql = "INSERT INTO patient (name, date_of_birth, contact, username, password) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                patient.getName(),
                patient.getDateOfBirth(),
                patient.getContact(),
                patient.getUsername(),
                patient.getPassword());
    }

    public Patient findByUsername(String username) {
        String sql = "SELECT * FROM patient WHERE username = ?";
        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Patient.class), username);
    }
}
