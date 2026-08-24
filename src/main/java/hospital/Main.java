package hospital;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based entry point for the MediCare Hospital Patient Admission System.
 * Provides a menu-driven interface for patient management, bed management
 * and ward reports.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final PatientRegistry registry = new PatientRegistry();
    private static final Ward ward = new Ward(1);
    private static final ReportGenerator reportGenerator = new ReportGenerator(registry, ward);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readMenuChoice(1, 4);
            switch (choice) {
                case 1 -> patientManagementMenu();
                case 2 -> bedManagementMenu();
                case 3 -> reportsMenu();
                case 4 -> running = false;
            }
        }
        System.out.println("\nThank you for using the MediCare Hospital Patient Admission System.");
        scanner.close();
    }

    // ---------------------------------------------------------------
    // Main menu
    // ---------------------------------------------------------------

    private static void printMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("   MEDICARE HOSPITAL - PATIENT ADMISSION SYSTEM");
        System.out.println("=".repeat(50));
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("4. Exit");
        System.out.println("=".repeat(50));
        System.out.print("Enter your choice (1-4): ");
    }

    // ---------------------------------------------------------------
    // Feature 1: Patient Management
    // ---------------------------------------------------------------

    private static void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("   PATIENT MANAGEMENT");
            System.out.println("-".repeat(50));
            System.out.println("1. Register New Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice (1-6): ");
            int choice = readMenuChoice(1, 6);
            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> searchPatient();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> displayAllPatients();
                case 6 -> back = true;
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n-- Register New Patient --");

        String id = readNonEmpty("Patient ID: ");
        if (registry.isDuplicateId(id)) {
            System.out.println("A patient with ID \"" + id + "\" is already registered. Registration cancelled.");
            return;
        }

        String firstName = readNonEmpty("First Name: ");
        String lastName = readNonEmpty("Last Name: ");
        int age = readInt("Age: ", 0, 150);
        String gender = readNonEmpty("Gender: ");
        String condition = readNonEmpty("Medical Condition: ");
        PatientCategory category = readCategory();

        try {
            Patient patient;
            if (category == PatientCategory.INPATIENT) {
                patient = new Inpatient(id, firstName, lastName, age, gender, condition, ward.getWardNumber(), null);
            } else {
                patient = new Patient(id, firstName, lastName, age, gender, condition, category);
            }
            registry.registerPatient(patient);
            System.out.println("Patient \"" + patient.getFullName() + "\" registered successfully.");
            if (category == PatientCategory.INPATIENT) {
                System.out.println("Note: use Bed Management to allocate a bed to this inpatient.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        System.out.println("\n-- Search Patient --");
        String id = readNonEmpty("Enter Patient ID: ");
        Patient patient = registry.searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID \"" + id + "\".");
        } else {
            System.out.println("\n" + patient.displayDetails());
        }
    }

    private static void updatePatient() {
        System.out.println("\n-- Update Patient Details --");
        String id = readNonEmpty("Enter Patient ID to update: ");
        Patient patient = registry.searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID \"" + id + "\".");
            return;
        }

        System.out.println("Current details:\n" + patient.displayDetails());
        System.out.println("Leave a field blank to keep its current value.");

        System.out.print("New First Name [" + patient.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (!firstName.isEmpty()) {
            patient.setFirstName(firstName);
        }

        System.out.print("New Last Name [" + patient.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (!lastName.isEmpty()) {
            patient.setLastName(lastName);
        }

        System.out.print("New Age [" + patient.getAge() + "]: ");
        String ageInput = scanner.nextLine().trim();
        if (!ageInput.isEmpty()) {
            try {
                int age = Integer.parseInt(ageInput);
                patient.setAge(age);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid age entered - age left unchanged.");
            }
        }

        System.out.print("New Gender [" + patient.getGender() + "]: ");
        String gender = scanner.nextLine().trim();
        if (!gender.isEmpty()) {
            patient.setGender(gender);
        }

        System.out.print("New Medical Condition [" + patient.getMedicalCondition() + "]: ");
        String condition = scanner.nextLine().trim();
        if (!condition.isEmpty()) {
            patient.setMedicalCondition(condition);
        }

        System.out.println("Patient details updated successfully.");
    }

    private static void deletePatient() {
        System.out.println("\n-- Delete Patient --");
        String id = readNonEmpty("Enter Patient ID to delete: ");
        Patient patient = registry.searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID \"" + id + "\".");
            return;
        }
        System.out.print("Are you sure you want to delete " + patient.getFullName() + "? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        // Free up the patient's bed first, otherwise it would stay marked
        // occupied forever with no patient record left to release it.
        if (patient instanceof Inpatient inpatient && inpatient.hasBed()) {
            ward.releaseBedForPatient(inpatient.getPatientId());
        }
        registry.deletePatient(id);
        System.out.println("Patient deleted successfully.");
    }

    private static void displayAllPatients() {
        System.out.println("\n" + reportGenerator.generatePatientReport());
    }

    // ---------------------------------------------------------------
    // Feature 2: Bed Management
    // ---------------------------------------------------------------

    private static void bedManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("   BED MANAGEMENT");
            System.out.println("-".repeat(50));
            System.out.println("1. Allocate Bed to Inpatient");
            System.out.println("2. Release Bed");
            System.out.println("3. Display Ward Layout");
            System.out.println("4. Display Available Beds");
            System.out.println("5. Display Occupied Beds");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice (1-6): ");
            int choice = readMenuChoice(1, 6);
            switch (choice) {
                case 1 -> allocateBed();
                case 2 -> releaseBed();
                case 3 -> System.out.println("\n" + ward.displayWardLayout());
                case 4 -> displayAvailableBeds();
                case 5 -> displayOccupiedBeds();
                case 6 -> back = true;
            }
        }
    }

    private static void allocateBed() {
        System.out.println("\n-- Allocate Bed to Inpatient --");
        if (!ward.hasAvailableBed()) {
            System.out.println("No beds are available. Allocation cannot proceed.");
            return;
        }

        String id = readNonEmpty("Enter Patient ID: ");
        Patient patient = registry.searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID \"" + id + "\".");
            return;
        }
        if (!(patient instanceof Inpatient inpatient)) {
            System.out.println("Only inpatients may be allocated a bed. \""
                    + patient.getFullName() + "\" is registered as " + patient.getCategory() + ".");
            return;
        }
        if (inpatient.hasBed()) {
            System.out.println(inpatient.getFullName() + " already occupies bed " + inpatient.getBedNumber() + ".");
            return;
        }

        System.out.println(ward.displayWardLayout());
        String bedNumber = readNonEmpty("Enter Bed Number to allocate (e.g. B05): ").toUpperCase();
        if (!ward.bedExists(bedNumber)) {
            System.out.println("Bed \"" + bedNumber + "\" does not exist.");
            return;
        }
        boolean success = ward.allocateBed(bedNumber, inpatient);
        if (success) {
            System.out.println("Bed " + bedNumber + " allocated to " + inpatient.getFullName() + ".");
        } else {
            System.out.println("Bed " + bedNumber + " is already occupied. Allocation cancelled.");
        }
    }

    private static void releaseBed() {
        System.out.println("\n-- Release Bed --");
        System.out.println(ward.displayWardLayout());
        String bedNumber = readNonEmpty("Enter Bed Number to release (e.g. B05): ").toUpperCase();
        if (!ward.bedExists(bedNumber)) {
            System.out.println("Bed \"" + bedNumber + "\" does not exist.");
            return;
        }
        boolean success = ward.releaseBed(bedNumber);
        if (success) {
            System.out.println("Bed " + bedNumber + " released successfully.");
        } else {
            System.out.println("Bed " + bedNumber + " is already free.");
        }
    }

    private static void displayAvailableBeds() {
        List<Bed> available = ward.getAvailableBeds();
        System.out.println("\nAvailable beds (" + available.size() + "):");
        if (available.isEmpty()) {
            System.out.println("None - the ward is at full capacity.");
        } else {
            available.forEach(bed -> System.out.println("  " + bed.getBedNumber()));
        }
    }

    private static void displayOccupiedBeds() {
        List<Bed> occupied = ward.getOccupiedBeds();
        System.out.println("\nOccupied beds (" + occupied.size() + "):");
        if (occupied.isEmpty()) {
            System.out.println("None - the ward is currently empty.");
        } else {
            occupied.forEach(bed -> System.out.println("  " + bed.getBedNumber()
                    + " - " + bed.getOccupant().getFullName()));
        }
    }

    // ---------------------------------------------------------------
    // Feature 3: Reports
    // ---------------------------------------------------------------

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("   REPORTS");
            System.out.println("-".repeat(50));
            System.out.println("1. Patient Report (sorted by surname)");
            System.out.println("2. Bed Occupancy Report");
            System.out.println("3. Patients Sorted by Patient ID");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter your choice (1-4): ");
            int choice = readMenuChoice(1, 4);
            switch (choice) {
                case 1 -> System.out.println("\n" + reportGenerator.generatePatientReport());
                case 2 -> System.out.println("\n" + reportGenerator.generateBedOccupancyReport());
                case 3 -> displaySortedById();
                case 4 -> back = true;
            }
        }
    }

    private static void displaySortedById() {
        List<Patient> sorted = registry.getPatientsSortedById();
        System.out.println("\nPatients sorted by Patient ID:");
        if (sorted.isEmpty()) {
            System.out.println("No patients are currently registered.");
        } else {
            sorted.forEach(p -> System.out.println("  " + p));
        }
    }

    // ---------------------------------------------------------------
    // Input helpers
    // ---------------------------------------------------------------

    // Loops until a valid in-range number is typed, so no menu can ever
    // crash or hang on a bad keystroke - letters, blanks, out-of-range picks.
    private static int readMenuChoice(int min, int max) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through to error message below
            }
            System.out.print("Invalid choice. Enter a number between " + min + " and " + max + ": ");
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private static PatientCategory readCategory() {
        System.out.println("Patient Category:");
        System.out.println("  1. Inpatient");
        System.out.println("  2. Outpatient");
        System.out.println("  3. Emergency");
        System.out.print("Choose category (1-3): ");
        int choice = readMenuChoice(1, 3);
        return switch (choice) {
            case 1 -> PatientCategory.INPATIENT;
            case 2 -> PatientCategory.OUTPATIENT;
            default -> PatientCategory.EMERGENCY;
        };
    }
}
