package hospital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PatientRegistryTest {

    private PatientRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new PatientRegistry();
    }

    @Test
    void registerPatient_succeedsForNewPatientId() {
        Patient patient = new Patient("P001", "Thabo", "Nkosi", 34, "Male",
                "Hypertension", PatientCategory.OUTPATIENT);

        boolean result = registry.registerPatient(patient);

        assertTrue(result);
        assertEquals(1, registry.getPatientCount());
    }

    @Test
    void registerPatient_preventsDuplicatePatientId() {
        Patient first = new Patient("P002", "Ana", "Botha", 28, "Female",
                "Migraine", PatientCategory.OUTPATIENT);
        Patient duplicate = new Patient("p002", "Anna", "Botha", 29, "Female",
                "Migraine", PatientCategory.OUTPATIENT);

        registry.registerPatient(first);
        boolean result = registry.registerPatient(duplicate);

        assertFalse(result);
        assertEquals(1, registry.getPatientCount());
    }

    @Test
    void searchPatient_findsRegisteredPatientById() {
        Patient patient = new Patient("P003", "Sam", "Dlamini", 40, "Male",
                "Diabetes", PatientCategory.OUTPATIENT);
        registry.registerPatient(patient);

        Patient found = registry.searchPatient("P003");

        assertNotNull(found);
        assertEquals("Sam", found.getFirstName());
    }

    @Test
    void searchPatient_returnsNullWhenNotFound() {
        assertNull(registry.searchPatient("NOT_THERE"));
    }

    @Test
    void updatePatient_changesPersistInRegistry() {
        Patient patient = new Patient("P004", "Lerato", "Mokoena", 29, "Female",
                "Asthma", PatientCategory.OUTPATIENT);
        registry.registerPatient(patient);

        Patient found = registry.searchPatient("P004");
        found.setMedicalCondition("Severe Asthma");

        assertEquals("Severe Asthma", registry.searchPatient("P004").getMedicalCondition());
    }

    @Test
    void deletePatient_removesExistingPatient() {
        Patient patient = new Patient("P005", "Johan", "Pretorius", 52, "Male",
                "Surgery recovery", PatientCategory.OUTPATIENT);
        registry.registerPatient(patient);

        boolean result = registry.deletePatient("P005");

        assertTrue(result);
        assertNull(registry.searchPatient("P005"));
        assertEquals(0, registry.getPatientCount());
    }

    @Test
    void deletePatient_returnsFalseForUnknownId() {
        assertFalse(registry.deletePatient("UNKNOWN"));
    }

    @Test
    void getPatientsSortedBySurname_ordersAlphabeticallyBySurname() {
        registry.registerPatient(new Patient("P010", "A", "Zulu", 30, "Male", "C1", PatientCategory.OUTPATIENT));
        registry.registerPatient(new Patient("P011", "B", "Adams", 31, "Male", "C2", PatientCategory.OUTPATIENT));
        registry.registerPatient(new Patient("P012", "C", "Mokoena", 32, "Male", "C3", PatientCategory.OUTPATIENT));

        List<Patient> sorted = registry.getPatientsSortedBySurname();

        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Mokoena", sorted.get(1).getLastName());
        assertEquals("Zulu", sorted.get(2).getLastName());
    }

    @Test
    void getPatientsSortedById_ordersAlphabeticallyById() {
        registry.registerPatient(new Patient("P030", "A", "One", 30, "Male", "C1", PatientCategory.OUTPATIENT));
        registry.registerPatient(new Patient("P010", "B", "Two", 31, "Male", "C2", PatientCategory.OUTPATIENT));
        registry.registerPatient(new Patient("P020", "C", "Three", 32, "Male", "C3", PatientCategory.OUTPATIENT));

        List<Patient> sorted = registry.getPatientsSortedById();

        assertEquals("P010", sorted.get(0).getPatientId());
        assertEquals("P020", sorted.get(1).getPatientId());
        assertEquals("P030", sorted.get(2).getPatientId());
    }
}
