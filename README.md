# Healthcare Management System - Part 2

**Student:** Jeet Swaminarayan  
**Module:** 6COM2008 - Software Architecture  
**Tutor:** Dr. John Kanyaru  
**University:** University of Hertfordshire

---

## What This Project Does

This is my implementation of a Healthcare Management System for the Part 2 assignment. It's a Java application that manages patients, appointments, prescriptions, and referrals using proper software architecture patterns.

The system uses **MVC (Model-View-Controller)** pattern to organize the code and **Singleton pattern** for managing referrals. Everything is built with plain Java and Swing GUI - no databases or external libraries.

---

## Architecture & Design Patterns

### MVC Pattern Structure

I organized the code into three main layers:

**Model (`src/model/`)**
- Patient, Doctor (abstract class)
- GeneralPractitioner, SpecialistDoctor
- Appointment, Prescription, Referral
- MedicalRecord, Facility, Nurse, AdminStaff

**View (`src/view/`)**
- MainFrame
- PatientPanel, AppointmentPanel, PrescriptionPanel, ReferralPanel

**Controller (`src/controller/`)**
- PatientController, AppointmentController
- PrescriptionController, ReferralController
- ReferralManager (Singleton)

---

## Singleton Pattern - ReferralManager

The `ReferralManager` class ensures only one instance manages referrals system-wide:

```java
ReferralManager manager = ReferralManager.getInstance();
```

This guarantees:
- Single referral queue
- Centralized email generation
- Consistent audit trail

---

## Object-Oriented Principles Used

- **Inheritance** – Doctor → GP / Specialist
- **Composition** – Patient contains MedicalRecord
- **Aggregation** – AdminStaff manages Appointment
- **Encapsulation** – Private fields with getters/setters

---

## Project Structure

```
HealthcareManagementSystem/
├── src/
│   ├── MainApplication.java
│   ├── model/
│   ├── controller/
│   ├── view/
│   └── util/
├── data/
└── output/
```

---

## How to Run

1. Open IntelliJ IDEA
2. File → Open → select project folder
3. Ensure Java SDK 8+ is configured
4. Run `MainApplication.java`
5. GUI opens with Patients, Appointments, Prescriptions, Referrals

---

## Features Implemented

### CRUD Operations

**Patients**
- Add, edit, delete, view
- Saved to `data/patients.csv`

**Appointments**
- Add, edit, delete, view
- Saved to `data/appointments.csv`

**Prescriptions**
- Add, edit, delete, view
- Saved to `data/prescriptions.csv`
- Output copy in `output/new_prescriptions.csv`

**Referrals**
- Add, edit, delete
- Generate referral email
- Saved to `data/referrals.csv`
- Email output in `output/new_referrals.txt`

---

## File Persistence

| Action | File |
|------|------|
| Patients | data/patients.csv |
| Appointments | data/appointments.csv |
| Prescriptions | data/prescriptions.csv |
| Referrals | data/referrals.csv |
| Referral Emails | output/new_referrals.txt |

---

## Technologies Used

- Java 8
- Java Swing
- CSV File Storage
- MVC & Singleton Patterns

---

## Known Limitations

- No authentication
- CSV-based storage only
- No real email sending
- Limited input validation

---

## Assignment Deliverables

- All `.java` source files
- Git log screenshots
- Reflective report
- README documentation
