# MediTrack — Setup & Execution Guide

This guide covers everything needed to set up, compile, run, and interact with the **MediTrack** console application across Windows, macOS, and Linux.

---

## 1. Prerequisites

Ensure the following tools are installed on your system:

1. **Java Development Kit (JDK) 17 or higher** (uses `List.of()`, `Stream.toList()`, and switch expressions).
2. **Terminal / Shell:** PowerShell or Command Prompt on Windows; Bash or Zsh on macOS/Linux.

### Verify Java Installation

Open a terminal and run:

```bash
java -version
javac -version
```

Expected output (version `17` or newer):

```text
java version "17.0.x" ...
javac 17.0.x
```

---

## 2. Compiling the Application

From the project root directory (`MediTrack/`), compile all `.java` source files into an `out/` directory.

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName)
```

### Windows (Command Prompt)

```cmd
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
del sources.txt
```

### Linux / macOS (Bash / Zsh)

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

If compilation succeeds with zero errors, compiled `.class` files will appear under `out/com/airtribe/meditrack/...`.

---

## 3. Running the Application

### Mode A: Fresh Session (Empty In-Memory Repositories)

Starts the application without loading existing CSV records:

```bash
java -cp out com.airtribe.meditrack.Main
```

### Mode B: Load Persisted CSV Data (`--loadData`)

Starts the application and preloads existing records from `resources/patients.csv`, `resources/doctors.csv`, and `resources/appointments.csv` (automatically syncing `IdGenerator` counters so new IDs do not collide):

```bash
java -cp out com.airtribe.meditrack.Main --loadData
```

---

## 4. Sample Running Application Console Walkthrough

Below is an end-to-end sample console session showing startup, registering a patient and doctor, booking/confirming an appointment with observer notifications, generating/paying a bill, and saving to CSV.

```text
$ java -cp out com.airtribe.meditrack.Main --loadData
Loaded 0 patients, 0 doctors, and 0 appointments.

================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
Select module: 1

--- Patient Menu ---
1. Register Patient
2. List All Patients
3. Search Patients
0. Back to Main Menu
Choose operation: 1
Name: Aarav Sharma
Mobile number: 9876543210
Email: aarav.sharma@example.com
Age: 32
Blood group: O+
Medical history: Mild seasonal asthma
Allergies (comma-separated, or blank): Penicillin, Dust
Registered patient: Patient[id=PAT-1, name=Aarav Sharma, age=32, bloodGroup=O+, mobile=9876543210]

--- Patient Menu ---
1. Register Patient
2. List All Patients
3. Search Patients
0. Back to Main Menu
Choose operation: 0

================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
Select module: 2

--- Doctor Menu ---
1. Register Doctor
2. List All Doctors
3. Search Doctors
0. Back to Main Menu
Choose operation: 1
Name: Dr. Meera Nair
Mobile number: 9123456780
Email: meera.nair@meditrack.com
Age: 41
Blood group: A+
Specializations: [CARDIOLOGY, DERMATOLOGY, GENERAL_MEDICINE, NEUROLOGY, ORTHOPEDICS, PEDIATRICS]
Specialization: CARDIOLOGY
Consultation fee: 800
Registered doctor: Doctor[id=DOC-2, name=Dr. Meera Nair, specialization=CARDIOLOGY, fee=800]

--- Doctor Menu ---
1. Register Doctor
2. List All Doctors
3. Search Doctors
0. Back to Main Menu
Choose operation: 0

================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
Select module: 3

--- Appointment Menu ---
1. Book Appointment
2. Confirm Appointment
3. Cancel Appointment
4. List All Appointments
0. Back to Main Menu
Choose operation: 1
Patient ID: PAT-1
Doctor ID: DOC-2
Appointment time (yyyy-MM-dd HH:mm): 2026-12-20 10:30
[REMINDER] Appointment APT-3 is BOOKED for patient Aarav Sharma with Dr. Meera Nair at 2026-12-20 10:30.
Booked appointment: Appointment[id=APT-3, patient=Aarav Sharma, doctor=Dr. Meera Nair, time=2026-12-20 10:30, status=BOOKED]

--- Appointment Menu ---
1. Book Appointment
2. Confirm Appointment
3. Cancel Appointment
4. List All Appointments
0. Back to Main Menu
Choose operation: 2
Appointment ID: APT-3
[REMINDER] Appointment APT-3 is CONFIRMED for patient Aarav Sharma with Dr. Meera Nair at 2026-12-20 10:30.
Confirmed appointment: Appointment[id=APT-3, patient=Aarav Sharma, doctor=Dr. Meera Nair, time=2026-12-20 10:30, status=CONFIRMED]

--- Appointment Menu ---
1. Book Appointment
2. Confirm Appointment
3. Cancel Appointment
4. List All Appointments
0. Back to Main Menu
Choose operation: 0

================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
Select module: 4

--- Billing & Persistence Menu ---
1. Generate Bill
2. Pay Bill
3. Save Data to CSV
4. Reload Data from CSV
0. Back to Main Menu
Choose operation: 1
Appointment ID: APT-3
Bill types: [STANDARD, DISCOUNTED, EMERGENCY]
Bill type (STANDARD / DISCOUNTED / EMERGENCY): STANDARD
Generated bill: Bill[id=BILL-4, appointmentId=APT-3, totalAmount=896.00, paid=false]

--- Billing & Persistence Menu ---
1. Generate Bill
2. Pay Bill
3. Save Data to CSV
4. Reload Data from CSV
0. Back to Main Menu
Choose operation: 2
Bill ID: BILL-4
Paid bill: Bill[id=BILL-4, appointmentId=APT-3, totalAmount=896.00, paid=true]

--- Billing & Persistence Menu ---
1. Generate Bill
2. Pay Bill
3. Save Data to CSV
4. Reload Data from CSV
0. Back to Main Menu
Choose operation: 0

================ MEDITRACK MAIN MENU ================
1. Patient
2. Doctor
3. Appointment
4. Billing & Persistence
0. Save & Exit
=====================================================
Select module: 0
Data saved to /path/to/MediTrack/resources
Exiting MediTrack. Goodbye.
```

---

## 5. Verifying Persisted CSV Files

After exiting, inspect the generated CSV files inside `resources/`:

* **`resources/patients.csv`**
  ```csv
  PAT-1,Aarav Sharma,9876543210,aarav.sharma@example.com,32,O+,Mild seasonal asthma,Penicillin|Dust
  ```
* **`resources/doctors.csv`**
  ```csv
  DOC-2,Dr. Meera Nair,9123456780,meera.nair@meditrack.com,41,A+,CARDIOLOGY,800
  ```
* **`resources/appointments.csv`**
  ```csv
  APT-3,PAT-1,DOC-2,2026-12-20 10:30,CONFIRMED
  ```

Re-running `java -cp out com.airtribe.meditrack.Main --loadData` will reload all three records automatically.

---

## 6. Troubleshooting

| Issue | Cause & Fix |
| :--- | :--- |
| `javac: file not found` | Ensure you are running commands from the project root directory containing `src/` and `resources/`. |
| `[Error] Invalid date/time ... Expected format: yyyy-MM-dd HH:mm` | Enter appointment timestamps in 24-hour format with a space between date and time (e.g., `2026-12-20 14:00`), and ensure the timestamp is not in the past. |
| `[Error] Doctor is already booked at ...` | Another active (`BOOKED` or `CONFIRMED`) appointment already exists for that doctor at the exact same timestamp. Choose a different time slot or cancel the existing appointment first. |
| `[Error] No patient found with ID` / `No doctor found with ID` | Use **List All Patients** or **List All Doctors** in their respective submenus to verify the exact generated ID (e.g., `PAT-1`, `DOC-2`). |