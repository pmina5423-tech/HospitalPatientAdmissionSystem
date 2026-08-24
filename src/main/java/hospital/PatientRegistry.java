package hospital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the collection of registered patients and provides
 * create, search, update and delete operations, keyed by Patient ID.
 */
public class PatientRegistry {

    private final Map<String, Patient> patients = new LinkedHashMap<>();

    /**
     * Registers a new patient.
     * @return true if registered, false if a patient with the same ID already exists.
     */
    public boolean registerPatient(Patient patient) {
        String key = patient.getPatientId().toUpperCase();
        if (patients.containsKey(key)) {
            return false;
        }
        patients.put(key, patient);
        return true;
    }

    public boolean isDuplicateId(String patientId) {
        return patients.containsKey(patientId.toUpperCase());
    }

    public Patient searchPatient(String patientId) {
        return patients.get(patientId.toUpperCase());
    }

    /**
     * Removes a patient from the registry.
     * @return true if the patient existed and was removed.
     */
    public boolean deletePatient(String patientId) {
        return patients.remove(patientId.toUpperCase()) != null;
    }

    public int getPatientCount() {
        return patients.size();
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    public List<Patient> getPatientsSortedBySurname() {
        List<Patient> list = getAllPatients();
        list.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<Patient> getPatientsSortedById() {
        List<Patient> list = getAllPatients();
        list.sort(Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
        return list;
    }
}
