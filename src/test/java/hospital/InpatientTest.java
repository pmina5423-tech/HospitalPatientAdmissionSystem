package hospital;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InpatientTest {

    @Test
    void constructor_usesSuperAndSetsWardAndBed() {
        Inpatient inpatient = new Inpatient("P100", "Sipho", "Zulu", 45, "Male",
                "Fracture", 1, "B03");

        assertEquals("P100", inpatient.getPatientId());
        assertEquals("Sipho", inpatient.getFirstName());
        assertEquals(PatientCategory.INPATIENT, inpatient.getCategory());
        assertEquals(1, inpatient.getWardNumber());
        assertEquals("B03", inpatient.getBedNumber());
        assertTrue(inpatient.hasBed());
    }

    @Test
    void hasBed_isFalseWhenBedNumberIsNull() {
        Inpatient inpatient = new Inpatient("P101", "Naledi", "Khumalo", 60, "Female",
                "Pneumonia", 1, null);

        assertFalse(inpatient.hasBed());
    }

    @Test
    void displayDetails_extendsSuperclassOutputWithWardAndBed() {
        Inpatient inpatient = new Inpatient("P102", "Johan", "Pretorius", 52, "Male",
                "Surgery recovery", 1, "B10");

        String details = inpatient.displayDetails();

        assertTrue(details.contains("P102"));
        assertTrue(details.contains("Surgery recovery"));
        assertTrue(details.contains("Ward Number"));
        assertTrue(details.contains("B10"));
    }

    @Test
    void isInstanceOfPatient_confirmsInheritance() {
        Inpatient inpatient = new Inpatient("P103", "Zanele", "Cele", 38, "Female",
                "Observation", 1, "B01");

        assertTrue(inpatient instanceof Patient);
    }
}
