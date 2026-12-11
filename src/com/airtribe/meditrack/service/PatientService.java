package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.validator.Validator;

import java.util.List;
import java.util.Objects;

public class PatientService implements Searchable<Patient> {

    private final Repository<Patient> patientRepository;

    public PatientService(Repository<Patient> patientRepository) {
        this.patientRepository = Objects.requireNonNull(patientRepository, "Patient repository must not be null");
    }

    public Patient registerPatient(
            String name,
            String mobileNo,
            String email,
            int age,
            String bloodGroup,
            String medicalHistory,
            List<String> allergies
    ) {
        String cleanName = Validator.requireNonBlank(name, "Name");
        String cleanMobile = Validator.requireValidPhone(mobileNo);
        String cleanEmail = Validator.requireValidEmail(email);
        int validAge = Validator.requireValidAge(age);
        String cleanBloodGroup = Validator.requireValidBloodGroup(bloodGroup);
        String cleanHistory = (medicalHistory == null) ? "" : medicalHistory.trim();
        List<String> cleanAllergies = (allergies == null)
                ? List.of()
                : allergies.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        Patient patient = new Patient(
                cleanName,
                cleanMobile,
                cleanEmail,
                validAge,
                cleanBloodGroup,
                cleanHistory,
                cleanAllergies
        );
        return patientRepository.add(patient);
    }

    public Patient getPatientById(String patientId) {
        String cleanId = Validator.requireNonBlank(patientId, "Patient ID");
        return patientRepository.findById(cleanId)
                .orElseThrow(() -> new InvalidDataException("No patient found with ID: " + cleanId));
    }

    public List<Patient> searchByName(String name) {
        String query = Validator.requireNonBlank(name, "Name").toLowerCase();
        return patientRepository.filter(p -> p.getName().toLowerCase().contains(query));
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public boolean removePatient(String patientId) {
        String cleanId = Validator.requireNonBlank(patientId, "Patient ID");
        return patientRepository.removeById(cleanId);
    }

    // In PatientService
    @Override
    public List<Patient> search(String query) {
        String cleanQuery = Validator.requireNonBlank(query, "Search query").toLowerCase();
        return patientRepository.filter(p ->
                p.getId().toLowerCase().contains(cleanQuery)
                        || p.getName().toLowerCase().contains(cleanQuery)
                        || p.getBloodGroup().toLowerCase().equals(cleanQuery)
        );
    }
}