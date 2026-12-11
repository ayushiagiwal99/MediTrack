package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.Constants;

import java.util.List;
import java.util.Objects;

public class Patient extends Person {
    private String medicalHistory;
    private List<String> allergies;

    public Patient(String name, String mobileNo, String email, int age, String bloodGroup, String medicalHistory, List<String> allergies) {
        super(Constants.PATIENT_PREFIX, name, mobileNo, email, age, bloodGroup);
        this.medicalHistory = medicalHistory;
        this.allergies = allergies;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public List<String> getAllergies() {
        return allergies;
    }

    public void setAllergies(List<String> allergies) {
        this.allergies = allergies;
    }

    @Override
    public String getSummary() {
        String allergyText = allergies.isEmpty() ? "None" : String.join(", ", allergies);
        return super.getSummary()
                + String.format(
                ", Role=Patient, History=%s, Allergies=[%s]",
                medicalHistory.isEmpty() ? "None" : medicalHistory,
                allergyText
        );
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Patient patient = (Patient) o;
        return Objects.equals(medicalHistory, patient.medicalHistory) && Objects.equals(allergies, patient.allergies);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), medicalHistory, allergies);
    }

    @Override
    public Patient clone() {
        return (Patient) super.clone();
    }
}
