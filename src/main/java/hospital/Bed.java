package hospital;

/**
 * Represents a single bed within the hospital ward.
 */
public class Bed {

    private final String bedNumber;
    private boolean occupied;
    private Inpatient occupant;

    public Bed(String bedNumber) {
        this.bedNumber = bedNumber;
        this.occupied = false;
        this.occupant = null;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public Inpatient getOccupant() {
        return occupant;
    }

    /**
     * Allocates this bed to the given inpatient.
     * @throws IllegalStateException if the bed is already occupied.
     */
    public void allocate(Inpatient patient) {
        if (occupied) {
            throw new IllegalStateException("Bed " + bedNumber + " is already occupied.");
        }
        this.occupant = patient;
        this.occupied = true;
        // Keep the two sides of the relationship in sync: the bed knows its
        // occupant, and the patient record knows its own bed number.
        patient.setBedNumber(bedNumber);
    }

    /**
     * Releases this bed, clearing its occupant.
     * @throws IllegalStateException if the bed is already free.
     */
    public void release() {
        if (!occupied) {
            throw new IllegalStateException("Bed " + bedNumber + " is already free.");
        }
        if (occupant != null) {
            occupant.setBedNumber(null);
        }
        this.occupant = null;
        this.occupied = false;
    }

    @Override
    public String toString() {
        return bedNumber;
    }
}
