# HospitalPatientAdmissionSystem

# MediCare Hospital Patient Admission System

A console-based Java application built for the PROG6112 (Advanced Java) Portfolio of Evidence. MediCare Hospital is replacing its paper-based patient admission process with a system for one medical ward, covering patient records, bed allocation, and ward reporting.

## Features

- **Patient management** - register, search, update, delete, and list patients, with validation on every field and duplicate Patient ID prevention.
- **Bed management** - a 20-bed ward laid out as a 4 x 5 grid (B01-B20). Beds can only go to Inpatients, and the system blocks allocating an occupied bed or allocating when the ward is full.
- **Reports** - a formatted patient report, and a bed occupancy report showing available/occupied counts and occupancy percentage.
- **Patient categories** - an `Inpatient` class extends `Patient`, adding ward and bed number, and overrides `displayDetails()` to include that extra information.
- **Unit tests** - JUnit 5 tests covering patient CRUD, bed allocation/release, duplicate ID prevention, full-ward and occupied-bed prevention, and sorting by surname or Patient ID.

## Requirements

- JDK 17 or later
- Maven 3.6 or later

## Running the application

```
mvn compile exec:java -Dexec.mainClass="hospital.Main"
```

or build a runnable jar:

```
mvn package
java -jar target/HospitalPatientAdmissionSystem.jar
```

## Running the tests

```
mvn test
```

## Project structure

```
src/main/java/hospital/
  PatientCategory.java     enum: Inpatient, Outpatient, Emergency
  Patient.java             base patient class - encapsulated fields, validation, displayDetails()
  Inpatient.java           extends Patient, adds ward/bed number, overrides displayDetails() via super()
  Bed.java                 a single bed - tracks occupancy and its occupant
  Ward.java                4x5 two-dimensional bed layout, allocate/release logic
  PatientRegistry.java     patient CRUD operations, duplicate ID prevention, sorting
  ReportGenerator.java     patient report and bed occupancy report
  Main.java                menu-driven console interface

src/test/java/hospital/
  PatientTest.java
  InpatientTest.java
  PatientRegistryTest.java
  WardTest.java
  ReportGeneratorTest.java
```

## Assumptions

- The hospital contains only one ward, with exactly 20 beds.
- Each inpatient may occupy only one bed, and a bed holds only one inpatient at a time.
- Outpatients and Emergency patients do not require a hospital bed.
- All data is stored in memory while the program is running (no persistence between runs).
- The application is console-based and menu-driven throughout.
