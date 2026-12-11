package com.airtribe.meditrack;

import com.airtribe.meditrack.constant.BillType;
import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.constant.Specialization;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.BillingService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DateUtil;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Path RESOURCES_PATH = Path.of(Constants.RESOURCES_DIR);
    private static final Path PATIENTS_CSV = Path.of(Constants.PATIENTS_CSV_PATH);
    private static final Path DOCTORS_CSV = Path.of(Constants.DOCTORS_CSV_PATH);
    private static final Path APPOINTMENTS_CSV = Path.of(Constants.APPOINTMENTS_CSV_PATH);

    private final Repository<Patient> patientRepo = new Repository<>(Patient::getId);
    private final Repository<Doctor> doctorRepo = new Repository<>(Doctor::getId);
    private final Repository<Appointment> appointmentRepo = new Repository<>(Appointment::getId);
    private final Repository<Bill> billRepo = new Repository<>(Bill::getId);

    private final PatientService patientService = new PatientService(patientRepo);
    private final DoctorService doctorService = new DoctorService(doctorRepo);
    private final AppointmentService appointmentService =
            new AppointmentService(appointmentRepo, patientRepo, doctorRepo);
    private final BillingService billingService = new BillingService(billRepo, appointmentRepo);

    public static void main(String[] args) {
        new Main().run(args);
    }

    public void run(String[] args) {
        appointmentService.addObserver(new ConsoleAppointmentReminder());

        if (Arrays.asList(args).contains("--loadData")) {
            loadPersistedData();
        }

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMainMenu();
                String choice = prompt(scanner, "Select module: ");

                try {
                    switch (choice) {
                        case "1" -> patientMenu(scanner);
                        case "2" -> doctorMenu(scanner);
                        case "3" -> appointmentMenu(scanner);
                        case "4" -> billingAndDataMenu(scanner);
                        case "0" -> {
                            savePersistedData();
                            running = false;
                            System.out.println("Exiting MediTrack. Goodbye.");
                        }
                        default -> System.out.println("Invalid choice. Please select a valid module.");
                    }
                } catch (InvalidDataException | AppointmentNotFoundException ex) {
                    System.out.println("[Error] " + ex.getMessage());
                } catch (NumberFormatException ex) {
                    System.out.println("[Error] Please enter a valid number.");
                } catch (IllegalArgumentException ex) {
                    System.out.println("[Error] Invalid selection: " + ex.getMessage());
                }
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n================ MEDITRACK MAIN MENU ================");
        System.out.println("1. Patient");
        System.out.println("2. Doctor");
        System.out.println("3. Appointment");
        System.out.println("4. Billing & Persistence");
        System.out.println("0. Save & Exit");
        System.out.println("=====================================================");
    }

    // ---------------- PATIENT SUBMENU ----------------

    private void patientMenu(Scanner scanner) {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println("\n--- Patient Menu ---");
            System.out.println("1. Register Patient");
            System.out.println("2. List All Patients");
            System.out.println("3. Search Patients");
            System.out.println("0. Back to Main Menu");

            String choice = prompt(scanner, "Choose operation: ");
            switch (choice) {
                case "1" -> registerPatientFlow(scanner);
                case "2" -> listPatientsFlow();
                case "3" -> searchPatientsFlow(scanner);
                case "0" -> inSubmenu = false;
                default -> System.out.println("Invalid option in Patient menu.");
            }
        }
    }

    // ---------------- DOCTOR SUBMENU ----------------

    private void doctorMenu(Scanner scanner) {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println("\n--- Doctor Menu ---");
            System.out.println("1. Register Doctor");
            System.out.println("2. List All Doctors");
            System.out.println("3. Search Doctors");
            System.out.println("0. Back to Main Menu");

            String choice = prompt(scanner, "Choose operation: ");
            switch (choice) {
                case "1" -> registerDoctorFlow(scanner);
                case "2" -> listDoctorsFlow();
                case "3" -> searchDoctorsFlow(scanner);
                case "0" -> inSubmenu = false;
                default -> System.out.println("Invalid option in Doctor menu.");
            }
        }
    }

    // ---------------- APPOINTMENT SUBMENU ----------------

    private void appointmentMenu(Scanner scanner) {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println("\n--- Appointment Menu ---");
            System.out.println("1. Book Appointment");
            System.out.println("2. Confirm Appointment");
            System.out.println("3. Cancel Appointment");
            System.out.println("4. List All Appointments");
            System.out.println("0. Back to Main Menu");

            String choice = prompt(scanner, "Choose operation: ");
            switch (choice) {
                case "1" -> bookAppointmentFlow(scanner);
                case "2" -> confirmAppointmentFlow(scanner);
                case "3" -> cancelAppointmentFlow(scanner);
                case "4" -> listAppointmentsFlow();
                case "0" -> inSubmenu = false;
                default -> System.out.println("Invalid option in Appointment menu.");
            }
        }
    }

    // ---------------- BILLING & DATA SUBMENU ----------------

    private void billingAndDataMenu(Scanner scanner) {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println("\n--- Billing & Persistence Menu ---");
            System.out.println("1. Generate Bill");
            System.out.println("2. Pay Bill");
            System.out.println("3. Save Data to CSV");
            System.out.println("4. Reload Data from CSV");
            System.out.println("0. Back to Main Menu");

            String choice = prompt(scanner, "Choose operation: ");
            switch (choice) {
                case "1" -> generateBillFlow(scanner);
                case "2" -> payBillFlow(scanner);
                case "3" -> savePersistedData();
                case "4" -> loadPersistedData();
                case "0" -> inSubmenu = false;
                default -> System.out.println("Invalid option in Billing & Persistence menu.");
            }
        }
    }

    // ---------------- PERSISTENCE ----------------

    private void loadPersistedData() {
        List<Patient> patients = CSVUtil.loadPatients(PATIENTS_CSV);
        List<Doctor> doctors = CSVUtil.loadDoctors(DOCTORS_CSV);
        List<Appointment> appointments =
                CSVUtil.loadAppointments(APPOINTMENTS_CSV, patients, doctors);

        patients.forEach(patientRepo::add);
        doctors.forEach(doctorRepo::add);
        appointments.forEach(appointmentRepo::add);

        System.out.printf("Loaded %d patients, %d doctors, and %d appointments.%n",
                patients.size(), doctors.size(), appointments.size());
    }

    private void savePersistedData() {
        CSVUtil.savePatients(PATIENTS_CSV, patientService.getAllPatients());
        CSVUtil.saveDoctors(DOCTORS_CSV, doctorService.getAllDoctors());
        CSVUtil.saveAppointments(APPOINTMENTS_CSV, appointmentService.getAllAppointments());
        System.out.println("Data saved to " + RESOURCES_PATH.toAbsolutePath());
    }

    // ---------------- FLOW METHODS ----------------

    private void registerPatientFlow(Scanner scanner) {
        String name = prompt(scanner, "Name: ");
        String mobile = prompt(scanner, "Mobile number: ");
        String email = prompt(scanner, "Email: ");
        int age = Integer.parseInt(prompt(scanner, "Age: "));
        String bloodGroup = prompt(scanner, "Blood group: ");
        String history = prompt(scanner, "Medical history: ");
        String allergiesRaw = prompt(scanner, "Allergies (comma-separated, or blank): ");

        List<String> allergies = allergiesRaw.isBlank()
                ? List.of()
                : Arrays.stream(allergiesRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        Patient created = patientService.registerPatient(
                name, mobile, email, age, bloodGroup, history, allergies
        );
        System.out.println("Registered patient: " + created.getSummary());
    }

    private void listPatientsFlow() {
        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        patients.forEach(p -> System.out.println(p.getSummary()));
    }

    private void searchPatientsFlow(Scanner scanner) {
        String query = prompt(scanner, "Search query (ID, name, or blood group): ");
        List<Patient> matches = patientService.search(query);
        if (matches.isEmpty()) {
            System.out.println("No matching patients found.");
            return;
        }
        matches.forEach(p -> System.out.println(p.getSummary()));
    }

    private void registerDoctorFlow(Scanner scanner) {
        String name = prompt(scanner, "Name: ");
        String mobile = prompt(scanner, "Mobile number: ");
        String email = prompt(scanner, "Email: ");
        int age = Integer.parseInt(prompt(scanner, "Age: "));
        String bloodGroup = prompt(scanner, "Blood group: ");
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        String specInput = prompt(scanner, "Specialization: ").toUpperCase();
        Specialization specialization = Specialization.valueOf(specInput);
        long fees = Long.parseLong(prompt(scanner, "Consultation fee: "));

        Doctor created = doctorService.registerDoctor(
                name, mobile, email, age, bloodGroup, specialization, fees
        );
        System.out.println("Registered doctor: " + created.getSummary());
    }

    private void listDoctorsFlow() {
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        doctors.forEach(d -> System.out.println(d.getSummary()));
    }

    private void searchDoctorsFlow(Scanner scanner) {
        String query = prompt(scanner, "Search query (ID, name, or specialization): ");
        List<Doctor> matches = doctorService.search(query);
        if (matches.isEmpty()) {
            System.out.println("No matching doctors found.");
            return;
        }
        matches.forEach(d -> System.out.println(d.getSummary()));
    }

    private void bookAppointmentFlow(Scanner scanner) {
        String patientId = prompt(scanner, "Patient ID: ");
        String doctorId = prompt(scanner, "Doctor ID: ");
        String dateTimeStr = prompt(scanner, "Appointment time (yyyy-MM-dd HH:mm): ");
        LocalDateTime time = DateUtil.parseDateTime(dateTimeStr);

        Appointment created = appointmentService.bookAppointment(patientId, doctorId, time);
        System.out.println("Created appointment: " + created.getSummary());
    }

    private void confirmAppointmentFlow(Scanner scanner) {
        String appointmentId = prompt(scanner, "Appointment ID: ");
        Appointment updated = appointmentService.confirmAppointment(appointmentId);
        System.out.println("Confirmed appointment: " + updated.getSummary());
    }

    private void cancelAppointmentFlow(Scanner scanner) {
        String appointmentId = prompt(scanner, "Appointment ID: ");
        Appointment updated = appointmentService.cancelAppointment(appointmentId);
        System.out.println("Cancelled appointment: " + updated.getSummary());
    }

    private void listAppointmentsFlow() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(a -> System.out.println(a.getSummary()));
    }

    private void generateBillFlow(Scanner scanner) {
        String appointmentId = prompt(scanner, "Appointment ID: ");
        System.out.println("Bill types: " + Arrays.toString(BillType.values()));
        String typeInput = prompt(scanner, "Bill type (STANDARD / DISCOUNTED / EMERGENCY): ").toUpperCase();
        BillType billType = BillType.valueOf(typeInput);

        Bill bill = billingService.generateBill(appointmentId, billType);
        System.out.println("Generated bill: " + bill.getSummary());
    }

    private void payBillFlow(Scanner scanner) {
        String billId = prompt(scanner, "Bill ID: ");
        Bill bill = billingService.payBill(billId);
        System.out.println("Paid bill: " + bill.getSummary());
    }

    private String prompt(Scanner scanner, String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}