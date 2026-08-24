package hospital;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the single hospital ward, containing 20 beds arranged
 * in a 4 x 5 two-dimensional layout (B01 - B20).
 */
public class Ward {

    public static final int ROWS = 4;
    public static final int COLUMNS = 5;
    public static final int TOTAL_BEDS = ROWS * COLUMNS;

    private final int wardNumber;
    private final Bed[][] beds;

    public Ward(int wardNumber) {
        this.wardNumber = wardNumber;
        this.beds = new Bed[ROWS][COLUMNS];
        int bedCount = 1;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                String bedNumber = String.format("B%02d", bedCount);
                beds[row][col] = new Bed(bedNumber);
                bedCount++;
            }
        }
    }

    public int getWardNumber() {
        return wardNumber;
    }

    /**
     * Finds a bed by its bed number (e.g. "B05") anywhere in the 2D layout.
     */
    private Bed findBed(String bedNumber) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (beds[row][col].getBedNumber().equalsIgnoreCase(bedNumber)) {
                    return beds[row][col];
                }
            }
        }
        return null;
    }

    public boolean bedExists(String bedNumber) {
        return findBed(bedNumber) != null;
    }

    /**
     * Allocates the named bed to an inpatient.
     * @return true if allocation succeeded, false if the bed does not exist,
     *         is already occupied, or the patient already occupies a bed.
     */
    public boolean allocateBed(String bedNumber, Inpatient patient) {
        Bed bed = findBed(bedNumber);
        // Covers both boundary conditions in one check: an unknown bed
        // number and an already-occupied bed both fail allocation the same way.
        if (bed == null || bed.isOccupied()) {
            return false;
        }
        // A patient can only occupy one bed at a time, so block a second
        // allocation even if they picked a different, free bed number.
        if (isPatientAlreadyAllocated(patient.getPatientId())) {
            return false;
        }
        bed.allocate(patient);
        return true;
    }

    /**
     * Releases the named bed, if it is currently occupied.
     * @return true if the bed was released, false if it does not exist or was already free.
     */
    public boolean releaseBed(String bedNumber) {
        Bed bed = findBed(bedNumber);
        if (bed == null || !bed.isOccupied()) {
            return false;
        }
        bed.release();
        return true;
    }

    /**
     * Releases whichever bed the given patient ID currently occupies, if any.
     * @return true if a bed was found and released.
     */
    public boolean releaseBedForPatient(String patientId) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Bed bed = beds[row][col];
                if (bed.isOccupied() && bed.getOccupant().getPatientId().equalsIgnoreCase(patientId)) {
                    bed.release();
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isPatientAlreadyAllocated(String patientId) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Bed bed = beds[row][col];
                if (bed.isOccupied() && bed.getOccupant().getPatientId().equalsIgnoreCase(patientId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean hasAvailableBed() {
        return getAvailableBedCount() > 0;
    }

    public int getAvailableBedCount() {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (!beds[row][col].isOccupied()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getOccupiedBedCount() {
        return TOTAL_BEDS - getAvailableBedCount();
    }

    // Multiply before dividing (and use 100.0, not 100) so the result stays
    // a double instead of getting truncated by integer division.
    public double getOccupancyPercentage() {
        return (getOccupiedBedCount() * 100.0) / TOTAL_BEDS;
    }

    public List<Bed> getAvailableBeds() {
        List<Bed> available = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (!beds[row][col].isOccupied()) {
                    available.add(beds[row][col]);
                }
            }
        }
        return available;
    }

    public List<Bed> getOccupiedBeds() {
        List<Bed> occupied = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (beds[row][col].isOccupied()) {
                    occupied.add(beds[row][col]);
                }
            }
        }
        return occupied;
    }

    /**
     * Builds a formatted grid view of the whole ward layout using nested loops,
     * marking each bed as occupied [X] or available [ ].
     */
    public String displayWardLayout() {
        StringBuilder sb = new StringBuilder();
        sb.append("Ward ").append(wardNumber).append(" Layout (4 x 5)\n");
        for (int row = 0; row < ROWS; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < COLUMNS; col++) {
                Bed bed = beds[row][col];
                String marker = bed.isOccupied() ? "[X]" : "[ ]";
                line.append(bed.getBedNumber()).append(marker).append("  ");
            }
            sb.append(line.toString().stripTrailing()).append("\n");
        }
        sb.append("Legend: [ ] Available   [X] Occupied\n");
        return sb.toString();
    }
}
