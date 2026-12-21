package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment extends MedicalEntity {
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status;

    public Appointment(Patient patient, Doctor doctor, LocalDateTime appointmentTime, AppointmentStatus status) {
        super(Constants.APPOINTMENT_PREFIX);
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    @Override
    public String getSummary() {
        return super.getSummary()
                + String.format(
                ", Patient=%s (%s), Doctor=%s (%s), Time=%s, Status=%s",
                patient.getName(),
                patient.getId(),
                doctor.getName(),
                doctor.getId(),
                appointmentTime,
                status
        );
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public void confirm() {
        if (this.status == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot confirm a cancelled appointment: " + getId());
        }
        this.status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        if (this.status == AppointmentStatus.COMPLETED) {
            throw new InvalidDataException("Cannot cancel a completed appointment: " + getId());
        }
        this.status = AppointmentStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(patient, that.patient) && Objects.equals(doctor, that.doctor) && Objects.equals(appointmentTime, that.appointmentTime) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), patient, doctor, appointmentTime, status);
    }

    @Override
    public Appointment clone() {
        Appointment copy = (Appointment) super.clone();
        if (this.patient != null) {
            copy.patient = this.patient.clone();
        }
        if (this.doctor != null) {
            copy.doctor = this.doctor.clone();
        }
        return copy;
    }
}
