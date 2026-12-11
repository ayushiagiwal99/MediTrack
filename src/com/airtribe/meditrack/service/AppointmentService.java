package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.validator.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class AppointmentService {

    private final Repository<Appointment> appointmentRepository;
    private final Repository<Patient> patientRepository;
    private final Repository<Doctor> doctorRepository;

    public AppointmentService(
            Repository<Appointment> appointmentRepository,
            Repository<Patient> patientRepository,
            Repository<Doctor> doctorRepository
    ) {
        this.appointmentRepository = Objects.requireNonNull(appointmentRepository, "Appointment repository must not be null");
        this.patientRepository = Objects.requireNonNull(patientRepository, "Patient repository must not be null");
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "Doctor repository must not be null");
    }

    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime appointmentTime) {
        return bookAppointment(patientId, doctorId, appointmentTime, AppointmentStatus.PENDING);
    }

    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    ) {
        String cleanPatientId = Validator.requireNonBlank(patientId, "Patient ID");
        String cleanDoctorId = Validator.requireNonBlank(doctorId, "Doctor ID");
        LocalDateTime validTime = Validator.requireFutureOrPresent(appointmentTime, "Appointment time");

        if (status == null) {
            throw new InvalidDataException("Appointment status must not be null");
        }
        if (status == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot book a new appointment with CANCELLED status");
        }

        Patient patient = patientRepository.findById(cleanPatientId)
                .orElseThrow(() -> new InvalidDataException("No patient found with ID: " + cleanPatientId));

        Doctor doctor = doctorRepository.findById(cleanDoctorId)
                .orElseThrow(() -> new InvalidDataException("No doctor found with ID: " + cleanDoctorId));

        boolean conflict = !appointmentRepository.filter(a ->
                a.getDoctor().getId().equals(cleanDoctorId)
                        && a.getAppointmentTime().equals(validTime)
                        && a.getStatus() != AppointmentStatus.CANCELLED
        ).isEmpty();

        if (conflict) {
            throw new InvalidDataException(
                    "Doctor is already booked at " + validTime
            );
        }

        Appointment appointment = new Appointment(patient, doctor, validTime, status);
        return appointmentRepository.add(appointment);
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
        return appointment;
    }

    public Appointment cancelAppointment(String appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        appointment.cancel();
        return appointment;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}