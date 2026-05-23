package Zorgapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicationList {

    private final List<Medication> medications;


    public MedicationList() {
        medications = new ArrayList<>();
        }

    public List<Medication> getMedications() {
        return Collections.unmodifiableList(medications);
    }

    public void addMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medicatie is verplicht.");
        }
        medications.add(medication);
    }

    public Medication findMedicationById(int id) {
        for (Medication medication : medications) {
            if (medication.getId() == id) {
                return medication;
            }
        }
        return null;
    }

    public boolean removeMedicationById(int id) {
        Medication medication = findMedicationById(id);
        if (medication == null) {
            return false;
        }
        medications.remove(medication);
        return true;
    }

    public boolean updateMedication(int id, String type, String name, double dosage) {
        Medication medication = findMedicationById(id);
        if (medication == null) {
            return false;
        }

        medication.setType(type);
        medication.setName(name);
        medication.setDosage(dosage);
        return true;
    }
}
