package hospital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private PatientRegistry registry;
    private Ward ward;
    private ReportGenerator reportGenerator;

    @BeforeEach
    void setUp() {
        registry = new PatientRegistry();
        ward = new Ward(1);
        reportGenerator = new ReportGenerator(registry, ward);
    }

    @Test
    void generatePatientReport_includesRegisteredPatientsAndTotal() {
        registry.registerPatient(new Patient("P001", "Thabo", "Nkosi", 34, "Male",
                "Hypertension", PatientCategory.OUTPATIENT));

        String report = reportGenerator.generatePatientReport();

        assertTrue(report.contains("P001"));
        assertTrue(report.contains("Total registered patients: 1"));
    }

    @Test
    void generatePatientReport_handlesEmptyRegistry() {
        String report = reportGenerator.generatePatientReport();

        assertTrue(report.contains("No patients are currently registered."));
    }

    @Test
    void generateBedOccupancyReport_reflectsCurrentOccupancy() {
        Inpatient patient = new Inpatient("P002", "Ana", "Botha", 28, "Female", "Observation", 1, null);
        ward.allocateBed("B01", patient);

        String report = reportGenerator.generateBedOccupancyReport();

        assertTrue(report.contains("Occupied beds     : 1"));
        assertTrue(report.contains("Available beds    : 19"));
    }
}
