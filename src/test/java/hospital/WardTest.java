package hospital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WardTest {

    private Ward ward;

    @BeforeEach
    void setUp() {
        ward = new Ward(1);
    }

    @Test
    void ward_isCreatedWithTwentyBeds() {
        assertEquals(20, Ward.TOTAL_BEDS);
        assertEquals(20, ward.getAvailableBedCount());
        assertEquals(0, ward.getOccupiedBedCount());
    }

    @Test
    void allocateBed_succeedsForAvailableBed() {
        Inpatient patient = new Inpatient("P001", "Thabo", "Nkosi", 34, "Male", "Fracture", 1, null);

        boolean result = ward.allocateBed("B01", patient);

        assertTrue(result);
        assertEquals("B01", patient.getBedNumber());
        assertEquals(19, ward.getAvailableBedCount());
        assertEquals(1, ward.getOccupiedBedCount());
    }

    @Test
    void allocateBed_preventsAllocatingAnOccupiedBed() {
        Inpatient first = new Inpatient("P001", "Thabo", "Nkosi", 34, "Male", "Fracture", 1, null);
        Inpatient second = new Inpatient("P002", "Ana", "Botha", 28, "Female", "Observation", 1, null);
        ward.allocateBed("B01", first);

        boolean result = ward.allocateBed("B01", second);

        assertFalse(result);
        assertFalse(second.hasBed());
    }

    @Test
    void allocateBed_preventsAllocationWhenNoBedsAreAvailable() {
        // Fill all 20 beds.
        for (int i = 1; i <= 20; i++) {
            Inpatient patient = new Inpatient("P" + i, "First" + i, "Last" + i, 30, "Male", "Condition", 1, null);
            String bedNumber = String.format("B%02d", i);
            assertTrue(ward.allocateBed(bedNumber, patient));
        }

        assertFalse(ward.hasAvailableBed());

        Inpatient overflow = new Inpatient("P999", "Extra", "Patient", 40, "Male", "Condition", 1, null);
        // No bed numbers left to try - every bed reports occupied.
        for (int i = 1; i <= 20; i++) {
            String bedNumber = String.format("B%02d", i);
            assertFalse(ward.allocateBed(bedNumber, overflow));
        }
        assertFalse(overflow.hasBed());
    }

    @Test
    void allocateBed_returnsFalseForNonExistentBed() {
        Inpatient patient = new Inpatient("P001", "Thabo", "Nkosi", 34, "Male", "Fracture", 1, null);

        assertFalse(ward.allocateBed("B99", patient));
    }

    @Test
    void releaseBed_freesAnOccupiedBed() {
        Inpatient patient = new Inpatient("P001", "Thabo", "Nkosi", 34, "Male", "Fracture", 1, null);
        ward.allocateBed("B05", patient);

        boolean result = ward.releaseBed("B05");

        assertTrue(result);
        assertEquals(20, ward.getAvailableBedCount());
        assertNull(patient.getBedNumber());
    }

    @Test
    void releaseBed_returnsFalseWhenBedAlreadyFree() {
        assertFalse(ward.releaseBed("B05"));
    }

    @Test
    void occupancyPercentage_calculatesCorrectly() {
        for (int i = 1; i <= 5; i++) {
            Inpatient patient = new Inpatient("P" + i, "First" + i, "Last" + i, 30, "Male", "Condition", 1, null);
            ward.allocateBed(String.format("B%02d", i), patient);
        }

        assertEquals(25.0, ward.getOccupancyPercentage(), 0.001);
    }

    @Test
    void releaseBedForPatient_findsAndReleasesCorrectBed() {
        Inpatient patient = new Inpatient("P007", "Naledi", "Khumalo", 60, "Female", "Pneumonia", 1, null);
        ward.allocateBed("B12", patient);

        boolean result = ward.releaseBedForPatient("P007");

        assertTrue(result);
        assertEquals(20, ward.getAvailableBedCount());
    }
}
