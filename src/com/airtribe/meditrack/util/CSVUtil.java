package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.constant.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.validator.Validator;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class CSVUtil {

    private static final String ALLERGY_DELIMITER = "\\|";
    private static final String ALLERGY_JOIN = "|";

    private CSVUtil() {
        throw new AssertionError("CSVUtil should not be instantiated");
    }

    // ---------------- PATIENTS ----------------

    public static void savePatients(Path filePath, List<Patient> patients) {
        writeLines(filePath, patients, p -> String.join(",",
                p.getId(),
                sanitize(p.getName()),
                sanitize(p.getMobileNo()),
                sanitize(p.getEmail()),
                String.valueOf(p.getAge()),
                sanitize(p.getBloodGroup()),
                sanitize(p.getMedicalHistory()),
                String.join(ALLERGY_JOIN, sanitizeAllergies(p.getAllergies()))
        ));
    }

    public static List<Patient> loadPatients(Path filePath) {
        return readLines(filePath, line -> {
            String[] parts = line.split(",", -1);
            if (parts.length < 8) {
                throw new InvalidDataException("Invalid patient CSV row: " + line);
            }

            String id = Validator.requireNonBlank(parts[0], "Patient ID");
            String name = Validator.requireNonBlank(parts[1], "Name");
            String mobileNo = Validator.requireValidPhone(parts[2]);
            String email = Validator.requireValidEmail(parts[3]);
            int age = Validator.requireValidAge(Integer.parseInt(parts[4].trim()));
            String bloodGroup = Validator.requireValidBloodGroup(parts[5]);
            String medicalHistory = parts[6].trim();
            List<String> allergies = parts[7].trim().isEmpty()
                    ? List.of()
                    : Arrays.stream(parts[7].split(ALLERGY_DELIMITER))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            Patient patient = new Patient(name, mobileNo, email, age, bloodGroup, medicalHistory, allergies);
            patient.setId(id);
            syncIdGenerator(id);
            return patient;
        });
    }

    // ---------------- DOCTORS ----------------

    public static void saveDoctors(Path filePath, List<Doctor> doctors) {
        writeLines(filePath, doctors, d -> String.join(",",
                d.getId(),
                sanitize(d.getName()),
                sanitize(d.getMobileNo()),
                sanitize(d.getEmail()),
                String.valueOf(d.getAge()),
                sanitize(d.getBloodGroup()),
                d.getSpecialization().name(),
                String.valueOf(d.getConsultationFees())
        ));
    }

    public static List<Doctor> loadDoctors(Path filePath) {
        return readLines(filePath, line -> {
            String[] parts = line.split(",", -1);
            if (parts.length < 8) {
                throw new InvalidDataException("Invalid doctor CSV row: " + line);
            }

            String id = Validator.requireNonBlank(parts[0], "Doctor ID");
            String name = Validator.requireNonBlank(parts[1], "Name");
            String mobileNo = Validator.requireValidPhone(parts[2]);
            String email = Validator.requireValidEmail(parts[3]);
            int age = Validator.requireValidAge(Integer.parseInt(parts[4].trim()));
            String bloodGroup = Validator.requireValidBloodGroup(parts[5]);
            Specialization specialization = Specialization.valueOf(parts[6].trim().toUpperCase());
            long consultationFees = Long.parseLong(parts[7].trim());
            if (consultationFees <= 0) {
                throw new InvalidDataException("Consultation fees must be greater than zero: " + consultationFees);
            }

            Doctor doctor = new Doctor(name, mobileNo, email, age, bloodGroup, specialization, consultationFees);
            doctor.setId(id);
            syncIdGenerator(id);
            return doctor;
        });
    }

    // ---------------- APPOINTMENTS ----------------

    public static void saveAppointments(Path filePath, List<Appointment> appointments) {
        writeLines(filePath, appointments, a -> String.join(",",
                a.getId(),
                a.getPatient().getId(),
                a.getDoctor().getId(),
                DateUtil.formatDateTime(a.getAppointmentTime()),
                a.getStatus().name()
        ));
    }

    public static List<Appointment> loadAppointments(
            Path filePath,
            List<Patient> loadedPatients,
            List<Doctor> loadedDoctors
    ) {
        Map<String, Patient> patientById = loadedPatients.stream()
                .collect(Collectors.toMap(Patient::getId, Function.identity()));
        Map<String, Doctor> doctorById = loadedDoctors.stream()
                .collect(Collectors.toMap(Doctor::getId, Function.identity()));

        return readLines(filePath, line -> {
            String[] parts = line.split(",", -1);
            if (parts.length < 5) {
                throw new InvalidDataException("Invalid appointment CSV row: " + line);
            }

            String id = Validator.requireNonBlank(parts[0], "Appointment ID");
            String patientId = Validator.requireNonBlank(parts[1], "Patient ID");
            String doctorId = Validator.requireNonBlank(parts[2], "Doctor ID");
            LocalDateTime time = DateUtil.parseDateTime(parts[3].trim());
            AppointmentStatus status = AppointmentStatus.valueOf(parts[4].trim().toUpperCase());

            Patient patient = patientById.get(patientId);
            if (patient == null) {
                throw new InvalidDataException("Referenced patient not found while loading appointment: " + patientId);
            }

            Doctor doctor = doctorById.get(doctorId);
            if (doctor == null) {
                throw new InvalidDataException("Referenced doctor not found while loading appointment: " + doctorId);
            }

            Appointment appointment = new Appointment(patient, doctor, time, status);
            appointment.setId(id);
            syncIdGenerator(id);
            return appointment;
        });
    }

    // ---------------- SHARED HELPERS ----------------

    private static <T> void writeLines(Path filePath, List<T> items, Function<T, String> serializer) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                for (T item : items) {
                    writer.write(serializer.apply(item));
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            throw new InvalidDataException("Failed to write CSV file '" + filePath + "': " + ex.getMessage());
        }
    }

    private static <T> List<T> readLines(Path filePath, Function<String, T> parser) {
        if (!Files.exists(filePath)) {
            return List.of();
        }
        List<T> results = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    results.add(parser.apply(line));
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw new InvalidDataException("Failed to read CSV file '" + filePath + "': " + ex.getMessage());
        }
        return results;
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.replace(",", " ").trim();
    }

    private static List<String> sanitizeAllergies(List<String> allergies) {
        if (allergies == null || allergies.isEmpty()) {
            return List.of();
        }
        return allergies.stream()
                .map(s -> s == null ? "" : s.replace(",", " ").replace("|", "/").trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private static void syncIdGenerator(String id) {
        int dashIndex = id.lastIndexOf('-');
        if (dashIndex != -1 && dashIndex < id.length() - 1) {
            try {
                int numericPart = Integer.parseInt(id.substring(dashIndex + 1).trim());
                IdGenerator.getInstance().syncCounter(numericPart);
            } catch (NumberFormatException ignored) {
                // Non-numeric suffix
            }
        }
    }
}