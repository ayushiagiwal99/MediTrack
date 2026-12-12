package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.entity.AppointmentObserver;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.validator.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AppointmentService {

    private final Repository<Appointment> appointmentRepository;
    private final Repository<Patient> patientRepository;
    private final Repository<Doctor> doctorRepository;
    private final List<AppointmentObserver> observers = new ArrayList<>();

    public AppointmentService(
            Repository<Appointment> appointmentRepository,
            Repository<Patient> patientRepository,
            Repository<Doctor> doctorRepository
    ) {
        this.appointmentRepository = Objects.requireNonNull(appointmentRepository, "Appointment repository must not be null");
        this.patientRepository = Objects.requireNonNull(patientRepository, "Patient repository must not be null");
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "Doctor repository must not be null");
    }

    public void addObserver(AppointmentObserver observer) {
        observers.add(Objects.requireNonNull(observer, "Observer must not be null"));
    }

    public void removeObserver(AppointmentObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(AppointmentStatus eventType, Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentEvent(eventType, appointment);
        }
    }

    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime appointmentTime
    ) {
        List<String> errors = new ArrayList<>();

        String cleanPatientId = null;
        try {
            cleanPatientId = Validator.requireNonBlank(patientId, "Patient ID");
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        String cleanDoctorId = null;
        try {
            cleanDoctorId = Validator.requireNonBlank(doctorId, "Doctor ID");
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        LocalDateTime validTime = null;
        try {
            validTime = Validator.requireFutureOrPresent(appointmentTime, "Appointment time");
        } catch (InvalidDataException ex) {
            errors.add(ex.getMessage());
        }

        Patient patient = null;
        if (cleanPatientId != null) {
            patient = patientRepository.findById(cleanPatientId).orElse(null);
            if (patient == null) {
                errors.add("No patient found with ID: " + cleanPatientId);
            }
        }

        Doctor doctor = null;
        if (cleanDoctorId != null) {
            doctor = doctorRepository.findById(cleanDoctorId).orElse(null);
            if (doctor == null) {
                errors.add("No doctor found with ID: " + cleanDoctorId);
            }
        }

        if (cleanDoctorId != null && validTime != null) {
            final String doctorIdForCheck = cleanDoctorId;
            final LocalDateTime timeForCheck = validTime;

            boolean conflict = !appointmentRepository.filter(a ->
                    a.getDoctor().getId().equals(doctorIdForCheck)
                            && a.getAppointmentTime().equals(timeForCheck)
                            && a.getStatus() != AppointmentStatus.CANCELLED
            ).isEmpty();

            if (conflict) {
                errors.add("Doctor is already booked at " + validTime);
            }
        }

        if (!errors.isEmpty()) {
            throw new InvalidDataException("Validation failed:\n - " + String.join("\n - ", errors));
        }

        Appointment appointment = new Appointment(patient, doctor, validTime, AppointmentStatus.CREATED);
        Appointment saved = appointmentRepository.add(appointment);
        notifyObservers(AppointmentStatus.CREATED, saved);
        return saved;
    }

    public Appointment getAppointmentById(String appointmentId) {
        String cleanId = Validator.requireNonBlank(appointmentId, "Appointment ID");
        return appointmentRepository.findById(cleanId)
                .orElseThrow(() -> new AppointmentNotFoundException("No appointment found with ID: " + cleanId));
    }

    public Appointment confirmAppointment(String appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot confirm a cancelled appointment");
        }
        appointment.confirm();
        notifyObservers(AppointmentStatus.CONFIRMED, appointment);
        return appointment;
    }

    public Appointment cancelAppointment(String appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        appointment.cancel();
        notifyObservers(AppointmentStatus.CANCELLED, appointment);
        return appointment;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}