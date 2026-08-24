package hospital;

/**
 * Represents the three categories of patients treated at MediCare Hospital.
 * Only INPATIENT category patients may be allocated a hospital bed.
 */
public enum PatientCategory {
    INPATIENT,
    OUTPATIENT,
    EMERGENCY
}