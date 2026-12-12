package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.constant.Specialization;

import java.util.Objects;

public class Doctor extends Person {
    private Specialization specialization;
    private long consultationFees;

    public Doctor(String name, String mobileNo, String email, int age, String bloodGroup, Specialization specialization, long consultationFees) {
        super(Constants.DOCTOR_PREFIX, name, mobileNo, email, age, bloodGroup);
        this.specialization = specialization;
        this.consultationFees = consultationFees;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public long getConsultationFees() {
        return consultationFees;
    }

    public void setConsultationFees(long consultationFees) {
        this.consultationFees = consultationFees;
    }

    @Override
    public String getSummary() {
        return super.getSummary()
                + String.format(
                ", Role=Doctor, Specialization=%s, Fee=%d",
                specialization,
                consultationFees
        );
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Doctor doctor = (Doctor) o;
        return consultationFees == doctor.consultationFees && specialization == doctor.specialization;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), specialization, consultationFees);
    }

    @Override
    public Doctor clone() {
        return (Doctor) super.clone();
    }
}
