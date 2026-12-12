# MediTrack — Clinic & Appointment Management System

MediTrack is a console-based clinic management application written in Java. It demonstrates clean Object-Oriented Programming (OOP) principles, layered architecture, custom exception handling, generic in-memory repositories, classic Gang of Four (GoF) design patterns, Java 8+ Streams & Lambdas, and CSV-based file persistence.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Directory Structure](#directory-structure)
3. [Architecture & Layer Responsibilities](#architecture--layer-responsibilities)
4. [Object-Oriented Design & Domain Model](#object-oriented-design--domain-model)
5. [Design Patterns Implemented](#design-patterns-implemented)
6. [Java Streams & Lambdas](#java-streams--lambdas)
7. [Validation & Custom Exception Handling](#validation--custom-exception-handling)
8. [CSV Persistence & `--loadData` Startup](#csv-persistence----loaddata-startup)
9. [Prerequisites, Build & Run Instructions](#prerequisites-build--run-instructions)
10. [CLI Navigation Guide](#cli-navigation-guide)

---

## Project Overview

MediTrack enables clinic staff to manage day-to-day operations from an interactive, nested command-line interface:

* **Patient Management:** Register patients with contact details, blood group, medical history, and allergies; list all patients; search by ID, name, or blood group.
* **Doctor Management:** Register doctors with specializations and consultation fees; list all doctors; search by ID, name, or specialization.
* **Appointment Scheduling:** Book appointments with future-date validation and automatic doctor slot-conflict detection; confirm or cancel existing appointments with real-time observer notifications.
* **Billing & Payments:** Generate itemized bills (`STANDARD`, `DISCOUNTED`, `EMERGENCY`) with configurable tax calculation (`Constants.TAX_RATE`), prevent billing on cancelled or duplicate appointments, and mark bills as paid.
* **Data Persistence:** Save and reload `patients.csv`, `doctors.csv`, and `appointments.csv` inside the `resources/` folder without ID collisions.

---

## Directory Structure

```text
+---resources
|       appointments.csv
|       doctors.csv
|       patients.csv
|
\---src
    \---com
        \---airtribe
            \---meditrack
                |   Main.java
                |
                +---constant
                |       AppointmentStatus.java
                |       BillType.java
                |       Constants.java
                |       Specialization.java
                |
                +---entity
                |       Appointment.java
                |       AppointmentObserver.java
                |       Bill.java
                |       BillFactory.java
                |       BillSummary.java
                |       ConsoleAppointmentReminder.java
                |       DiscountedBill.java
                |       Doctor.java
                |       EmergencyBill.java
                |       MedicalEntity.java
                |       Patient.java
                |       Payable.java
                |       Person.java
                |       Searchable.java
                |
                +---exception
                |       AppointmentNotFoundException.java
                |       InvalidDataException.java
                |
                +---repository
                |       Repository.java
                |
                +---service
                |       AppointmentService.java
                |       BillingService.java
                |       DoctorService.java
                |       PatientService.java
                |
                +---util
                |       CSVUtil.java
                |       DateUtil.java
                |       IdGenerator.java
                |
                \---validator
                        Validator.java
```

---

## Architecture & Layer Responsibilities

MediTrack follows a clean separation of concerns across dedicated packages:

| Package | Responsibility |
| :--- | :--- |
| `com.airtribe.meditrack` | Application entry point (`Main.java`) containing the nested CLI menu loops, startup `--loadData` handling, and top-level error recovery. |
| `constant` | Application-wide constants (`Constants.java` for `TAX_RATE`, `DATE_TIME_FORMAT`, and `resources/` CSV file paths) and domain enums (`AppointmentStatus`, `BillType`, `Specialization`). |
| `entity` | Core domain models, inheritance hierarchy (`MedicalEntity` $\rightarrow$ `Person` $\rightarrow$ `Patient`/`Doctor`), polymorphic `Bill` hierarchy, behavioral contracts (`Payable`, `Searchable<T>`), and pattern components (`BillFactory`, `AppointmentObserver`, `ConsoleAppointmentReminder`). |
| `exception` | Domain-specific unchecked exceptions (`InvalidDataException`, `AppointmentNotFoundException`) for predictable validation and lookup error handling. |
| `repository` | Generic thread-safe data access layer (`Repository<T>`) backed by `ConcurrentHashMap`. |
| `service` | Business logic, conflict checking, lifecycle transitions, stream aggregations, and observer notifications (`PatientService`, `DoctorService`, `AppointmentService`, `BillingService`). |
| `util` | Cross-cutting utilities for CSV serialization/deserialization (`CSVUtil`), date/time parsing and formatting (`DateUtil`), and unique ID generation (`IdGenerator`). |
| `validator` | Centralized input sanitization and rule enforcement (`Validator`). |

---

## Object-Oriented Design & Domain Model

### 1. Inheritance & Polymorphism
* **`MedicalEntity` (Abstract Base Class):** Encapsulates shared entity identity (`id`) and summary/display contracts across persisted domain objects.
* **`Person` (Abstract Subclass of `MedicalEntity`):** Encapsulates common demographic attributes (`name`, `mobileNo`, `email`, `age`, `bloodGroup`) inherited by both `Patient` and `Doctor`.
* **`Patient` & `Doctor`:** Extend `Person` with role-specific attributes (`medicalHistory` and defensive-copied `allergies` on `Patient`; `specialization` and `consultationFees` on `Doctor`).
* **`Bill` Hierarchy (`Bill`, `DiscountedBill`, `EmergencyBill`, `BillSummary`):** Demonstrates polymorphic billing calculation where subclasses customize fee adjustments while sharing base tax and payment state behavior.

### 2. Interfaces & Contracts
* **`Payable`:** Implemented by `Bill` to standardize billing operations (`calculateTotalAmount()`, `markPaid()`, `isPaid()`).
* **`Searchable<T>`:** Generic search contract implemented by `PatientService`, `DoctorService`, and `AppointmentService` to support flexible query-based lookups across entities.

---

## Design Patterns Implemented

1. **Singleton Pattern — `IdGenerator` (`util.IdGenerator`)**
   * Uses thread-safe lazy initialization to maintain centralized sequential ID counters across the application.
   * Exposes `syncCounter(int)` so that when CSV records are loaded via `--loadData`, the generator advances past existing numeric IDs and prevents ID collisions on subsequent registrations.

2. **Factory Pattern — `BillFactory` (`entity.BillFactory`)**
   * Encapsulates instantiation logic for different `BillType` variants (`STANDARD`, `DISCOUNTED`, `EMERGENCY`), injecting `Constants.TAX_RATE` and base consultation fees cleanly without exposing subclass constructors to `BillingService`.

3. **Observer Pattern — `AppointmentObserver` & `ConsoleAppointmentReminder` (`entity`)**
   * `AppointmentObserver` is a `@FunctionalInterface` notified by `AppointmentService` whenever an appointment changes state (`BOOKED`, `CONFIRMED`, `CANCELLED`).
   * `ConsoleAppointmentReminder` subscribes to `AppointmentService` on startup to print real-time console notifications whenever appointments are booked, confirmed, or cancelled.

---

## Java Streams & Lambdas

Java 8+ Streams and Lambda expressions are used throughout the repository and service layers:

* **Generic Predicate Filtering (`Repository<T>.filter(Predicate<T>)`):** Uses `store.values().stream().filter(predicate).toList()` along with method references (`Patient::getId`, `Doctor::getId`, `Appointment::getId`, `Bill::getId`) for ID extraction.
* **Data Sanitization (`PatientService` & `CSVUtil`):** Uses `.stream()`, `.map(String::trim)`, and `.filter(s -> !s.isEmpty())` to clean patient allergy lists during registration and CSV parsing.
* **Conflict Detection & Search (`AppointmentService`, `PatientService`, `DoctorService`):** Evaluates doctor schedule overlaps and case-insensitive search queries via lambda predicates.
* **Analytics & Aggregations (`BillingService`, `DoctorService`, `AppointmentService`):**
  * `BillingService.getTotalCollectedRevenue()` & `getPendingAmount()` use `.filter(Bill::isPaid)` and `.mapToDouble(Bill::calculateTotalAmount).sum()`.
  * `DoctorService.getAverageConsultationFee()` uses `.mapToLong(Doctor::getConsultationFees).average()`.
  * `AppointmentService.getAppointmentCountByDoctor()` uses `Collectors.groupingBy(..., Collectors.counting())`.

---

## Validation & Custom Exception Handling

All user inputs and CSV rows pass through `Validator`:

* **Non-blank & Format Checks:** Validates non-empty strings, 10-digit mobile numbers, valid email patterns, valid blood groups (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`), positive ages, and positive consultation fees.
* **Temporal & Business Rules:**
  * Rejects past timestamps when booking appointments (`requireFutureOrPresent`).
  * Prevents double-booking the same doctor at an identical timestamp unless the prior appointment was `CANCELLED`.
  * Blocks generating bills for `CANCELLED` appointments or generating duplicate bills for the same appointment.
  * Prevents paying an already paid bill.
* **Graceful CLI Recovery:** `Main.java` catches `InvalidDataException`, `AppointmentNotFoundException`, `NumberFormatException`, and `IllegalArgumentException` inside the interactive loop, printing clear `[Error]` messages without terminating the session.

---

## CSV Persistence & `--loadData` Startup

`CSVUtil` handles reading and writing CSV files inside the `resources/` directory:

* **Resource Safety:** All file I/O uses `try-with-resources` (`BufferedReader` and `BufferedWriter`).
* **Delimiter Strategy:** Fields are separated by commas and parsed with `String.split(",", -1)`. Multi-valued patient allergies are joined with `|` (e.g., `Penicillin|Dust`) to preserve clean comma splitting.
* **Relational Reconstruction:**
  * `resources/patients.csv` and `resources/doctors.csv` are loaded first.
  * `resources/appointments.csv` resolves `patientId` and `doctorId` references against the loaded `Patient` and `Doctor` objects and parses timestamps using `Constants.DATE_TIME_FORMAT` (`"yyyy-MM-dd HH:mm"`).
* **Startup Flag:** Passing `--loadData` on the command line loads existing CSV records into the repositories at startup. Choosing **Save & Exit (`0`)** or **Save Data to CSV** persists the current in-memory state back to `resources/`.

---

## Prerequisites, Build & Run Instructions

### Prerequisites
* **Java Development Kit (JDK):** Java 17 or higher recommended (`List.of()`, `Stream.toList()`, switch expressions).

### 1. Compile the Project

From the project root directory:

**Linux / macOS (bash/zsh):**
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName)
```

### 2. Run the Application

**Start a fresh session (empty repositories):**
```bash
java -cp out com.airtribe.meditrack.Main
```

**Start and load existing CSV data from `resources/`:**
```bash
java -cp out com.airtribe.meditrack.Main --loadData
```

---

## CLI Navigation Guide

MediTrack uses a two-level nested console menu so every module is isolated and easy to navigate:

```text
================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
```

### Module Submenus

* **1. Patient Menu:**
  * `1. Register Patient` — Prompts for name, mobile, email, age, blood group, medical history, and comma-separated allergies.
  * `2. List All Patients` — Displays summaries of all registered patients.
  * `3. Search Patients` — Searches by patient ID, name, or blood group.
  * `0. Back to Main Menu`
* **2. Doctor Menu:**
  * `1. Register Doctor` — Prompts for doctor details, `Specialization` enum value, and consultation fee.
  * `2. List All Doctors` — Displays summaries of all registered doctors.
  * `3. Search Doctors` — Searches by doctor ID, name, or specialization.
  * `0. Back to Main Menu`
* **3. Appointment Menu:**
  * `1. Book Appointment` — Books an appointment using Patient ID, Doctor ID, and timestamp (`yyyy-MM-dd HH:mm`), triggering `ConsoleAppointmentReminder`.
  * `2. Confirm Appointment` — Transitions a `BOOKED` appointment to `CONFIRMED`.
  * `3. Cancel Appointment` — Transitions an appointment to `CANCELLED` and frees the doctor's time slot.
  * `4. List All Appointments` — Displays all appointments and their current statuses.
  * `0. Back to Main Menu`
* **4. Billing & Persistence Menu:**
  * `1. Generate Bill` — Creates a `STANDARD`, `DISCOUNTED`, or `EMERGENCY` bill for an active appointment.
  * `2. Pay Bill` — Marks an unpaid bill as paid via `Payable.markPaid()`.
  * `3. Save Data to CSV` — Writes current patients, doctors, and appointments to `resources/*.csv`.
  * `4. Reload Data from CSV` — Reloads records from `resources/*.csv`.
  * `0. Back to Main Menu`