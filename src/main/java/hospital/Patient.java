package hospital;

import java.util.Objects;

/**
 * Represents a general patient record at MediCare Hospital.
 * Stores the core details common to every patient category
 * (Inpatient, Outpatient, Emergency).
 */
public class Patient {

    private final String patientId;
    private String firstName;
    private String lastName;
    private int age;
    private String gender;
    private String medicalCondition;
    private PatientCategory category;

    public Patient(String patientId, String firstName, String lastName, int age,
                   String gender, String medicalCondition, PatientCategory category) {
        this.patientId = validateNotBlank(patientId, "Patient ID");
        this.firstName = validateNotBlank(firstName, "First name");
        this.lastName = validateNotBlank(lastName, "Last name");
        this.age = validateAge(age);
        this.gender = validateNotBlank(gender, "Gender");
        this.medicalCondition = validateNotBlank(medicalCondition, "Medical condition");
        this.category = Objects.requireNonNull(category, "Patient category cannot be null.");
    }

    // Shared by the constructor and every setter, so a field can never be
    // left blank whether it's set at registration or updated later.
    private static String validateNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    // 150 is just a sanity ceiling to catch obvious typos (e.g. "1500").
    private static int validateAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150.");
        }
        return age;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = validateNotBlank(firstName, "First name");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = validateNotBlank(lastName, "Last name");
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = validateAge(age);
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = validateNotBlank(gender, "Gender");
    }

    public String getMedicalCondition() {
        return medicalCondition;
    }

    public void setMedicalCondition(String medicalCondition) {
        this.medicalCondition = validateNotBlank(medicalCondition, "Medical condition");
    }

    public PatientCategory getCategory() {
        return category;
    }

    public void setCategory(PatientCategory category) {
        this.category = Objects.requireNonNull(category, "Patient category cannot be null.");
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Builds a formatted, multi-line summary of this patient's details.
     * Subclasses override this to append category-specific information.
     */
    public String displayDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Patient ID       : ").append(patientId).append("\n");
        sb.append("Name             : ").append(getFullName()).append("\n");
        sb.append("Age              : ").append(age).append("\n");
        sb.append("Gender           : ").append(gender).append("\n");
        sb.append("Medical Condition: ").append(medicalCondition).append("\n");
        sb.append("Category         : ").append(category).append("\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%-10s %-20s %-5d %-8s %-12s %-10s",
                patientId, getFullName(), age, gender, category, medicalCondition);
    }

    // Two patients are the same record if they share a Patient ID, regardless
    // of case - this keeps equality consistent with the registry's lookups.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient)) return false;
        Patient other = (Patient) o;
        return patientId.equalsIgnoreCase(other.patientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId.toLowerCase());
    }
}
