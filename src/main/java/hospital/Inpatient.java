package hospital;

/**
 * Represents an Inpatient, a Patient who has been allocated a hospital bed.
 * Extends Patient and adds ward and bed information.
 */
public class Inpatient extends Patient {

    private int wardNumber;
    private String bedNumber;

    public Inpatient(String patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition, int wardNumber, String bedNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    public int getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(int wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public boolean hasBed() {
        return bedNumber != null && !bedNumber.isEmpty();
    }

    /**
     * Extends the superclass details with ward and bed information,
     * which only applies to inpatients.
     */
    @Override
    public String displayDetails() {
        StringBuilder sb = new StringBuilder(super.displayDetails());
        sb.append("Ward Number      : ").append(wardNumber).append("\n");
        sb.append("Bed Number       : ").append(hasBed() ? bedNumber : "Not allocated").append("\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" %-6s %-6s", "W" + wardNumber, hasBed() ? bedNumber : "-");
    }
}
