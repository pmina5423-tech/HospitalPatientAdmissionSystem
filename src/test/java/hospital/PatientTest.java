package hospital;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    @Test
    void constructor_setsAllFieldsCorrectly() {
        Patient patient = new Patient("P001", "Thabo", "Nkosi", 34, "Male",
                "Hypertension", PatientCategory.OUTPATIENT);

        assertEquals("P001", patient.getPatientId());
        assertEquals("Thabo", patient.getFirstName());
        assertEquals("Nkosi", patient.getLastName());
        assertEquals(34, patient.getAge());
        assertEquals("Male", patient.getGender());
        assertEquals("Hypertension", patient.getMedicalCondition());
        assertEquals(PatientCategory.OUTPATIENT, patient.getCategory());
    }

    @Test
    void constructor_rejectsNegativeAge() {
        assertThrows(IllegalArgumentException.class, () ->
                new Patient("P002", "Ana", "Botha", -1, "Female",
                        "Flu", PatientCategory.EMERGENCY));
    }

    @Test
    void constructor_rejectsBlankFirstName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Patient("P003", "  ", "Botha", 20, "Female",
                        "Flu", PatientCategory.EMERGENCY));
    }

    @Test
    void setters_updateFieldsWithValidation() {
        Patient patient = new Patient("P004", "Sam", "Dlamini", 40, "Male",
                "Diabetes", PatientCategory.OUTPATIENT);

        patient.setAge(41);
        patient.setMedicalCondition("Type 2 Diabetes");

        assertEquals(41, patient.getAge());
        assertEquals("Type 2 Diabetes", patient.getMedicalCondition());
        assertThrows(IllegalArgumentException.class, () -> patient.setAge(200));
    }

    @Test
    void displayDetails_includesCoreFields() {
        Patient patient = new Patient("P005", "Lerato", "Mokoena", 29, "Female",
                "Asthma", PatientCategory.OUTPATIENT);

        String details = patient.displayDetails();

        assertTrue(details.contains("P005"));
        assertTrue(details.contains("Lerato"));
        assertTrue(details.contains("Asthma"));
    }

    @Test
    void equals_isBasedOnPatientIdOnly() {
        Patient a = new Patient("P006", "A", "One", 30, "Male", "Cond", PatientCategory.OUTPATIENT);
        Patient b = new Patient("p006", "B", "Two", 50, "Female", "Other", PatientCategory.EMERGENCY);

        assertEquals(a, b);
    }
}
