package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.constant.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.Searchable;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.validator.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DoctorService implements Searchable<Doctor> {

    private final Repository<Doctor> doctorRepository;

    public DoctorService(Repository<Doctor> doctorRepository) {
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "Doctor repository must not be null");
    }

    public Doctor registerDoctor(
            String name,
            String mobileNo,
            String email,
            int age,
            String bloodGroup,
            Specialization specialization,
            long consultationFees
    ) {
        List<String> errors = new ArrayList<>();

        String cleanName = null;
        try {
            cleanName = Validator.requireNonBlank(name, "Name");
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        String cleanMobile = null;
        try {
            cleanMobile = Validator.requireValidPhone(mobileNo);
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        String cleanEmail = null;
        try {
            cleanEmail = Validator.requireValidEmail(email);
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        int validAge = 0;
        try {
            validAge = Validator.requireValidAge(age);
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        String cleanBloodGroup = null;
        try {
            cleanBloodGroup = Validator.requireValidBloodGroup(bloodGroup);
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        if (specialization == null) {
            errors.add("Specialization must not be null");
        }

        if (consultationFees <= 0) {
            errors.add("Consultation fees must be greater than zero, got: " + consultationFees);
        }

        if (!errors.isEmpty()) {
            throw new InvalidDataException("Validation failed:\n - " + String.join("\n - ", errors));
        }

        Doctor doctor = new Doctor(
                cleanName,
                cleanMobile,
                cleanEmail,
                validAge,
                cleanBloodGroup,
                specialization,
                consultationFees
        );
        return doctorRepository.add(doctor);
    }

    public Doctor getDoctorById(String doctorId) {
        String cleanId = Validator.requireNonBlank(doctorId, "Doctor ID");
        return doctorRepository.findById(cleanId)
                .orElseThrow(() -> new InvalidDataException("No doctor found with ID: " + cleanId));
    }

    public List<Doctor> findBySpecialization(Specialization specialization) {
        if (specialization == null) {
            throw new InvalidDataException("Specialization must not be null");
        }
        return doctorRepository.filter(d -> d.getSpecialization() == specialization);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public boolean removeDoctor(String doctorId) {
        String cleanId = Validator.requireNonBlank(doctorId, "Doctor ID");
        return doctorRepository.removeById(cleanId);
    }

    // In DoctorService
    @Override
    public List<Doctor> search(String query) {
        String cleanQuery = Validator.requireNonBlank(query, "Search query").toLowerCase();
        return doctorRepository.filter(d ->
                d.getId().toLowerCase().contains(cleanQuery)
                        || d.getName().toLowerCase().contains(cleanQuery)
                        || d.getSpecialization().name().toLowerCase().contains(cleanQuery)
        );
    }
}