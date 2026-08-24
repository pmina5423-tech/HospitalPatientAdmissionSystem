package hospital;

import java.util.List;

/**
 * Builds formatted, human-readable reports covering registered patients
 * and ward bed occupancy.
 */
public class ReportGenerator {

    private final PatientRegistry registry;
    private final Ward ward;

    public ReportGenerator(PatientRegistry registry, Ward ward) {
        this.registry = registry;
        this.ward = ward;
    }

    public String generatePatientReport() {
        List<Patient> allPatients = registry.getPatientsSortedBySurname();
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(70)).append("\n");
        sb.append("PATIENT REPORT\n");
        sb.append("=".repeat(70)).append("\n");
        if (allPatients.isEmpty()) {
            sb.append("No patients are currently registered.\n");
        } else {
            sb.append(String.format("%-10s %-20s %-5s %-8s %-12s %-10s%n",
                    "ID", "Name", "Age", "Gender", "Category", "Condition"));
            sb.append("-".repeat(70)).append("\n");
            for (Patient p : allPatients) {
                sb.append(p.toString()).append("\n");
            }
        }
        sb.append("-".repeat(70)).append("\n");
        sb.append("Total registered patients: ").append(registry.getPatientCount()).append("\n");
        sb.append("=".repeat(70)).append("\n");
        return sb.toString();
    }

    public String generateBedOccupancyReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(70)).append("\n");
        sb.append("BED OCCUPANCY REPORT\n");
        sb.append("=".repeat(70)).append("\n");
        sb.append(ward.displayWardLayout());
        sb.append("-".repeat(70)).append("\n");
        sb.append("Total beds        : ").append(Ward.TOTAL_BEDS).append("\n");
        sb.append("Occupied beds     : ").append(ward.getOccupiedBedCount()).append("\n");
        sb.append("Available beds    : ").append(ward.getAvailableBedCount()).append("\n");
        sb.append(String.format("Occupancy         : %.1f%%%n", ward.getOccupancyPercentage()));
        sb.append("=".repeat(70)).append("\n");
        return sb.toString();
    }
}
