package Zorgapp.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PatientManager {

    private final List<Patient> patients;
    private Patient currentPatient;

    public PatientManager() {
        patients = new ArrayList<>();

        currentPatient = new Patient(1, "Reus", "Sara",
                LocalDate.of(2000, 1, 29), 1.68, 64.0);
        voegVoorbeeldMedicatieToe(currentPatient,
                new Medication(1, "Pijnstiller", "Paracetamol", 500),
                new Medication(2, "Ontstekingsremmer", "Ibuprofen", 400));
        voegVoorbeeldConsultToe(currentPatient,
                "Dr. Kramer", UserRole.HUISARTS, "Jaarcontrole uitgevoerd.", false,
                "Dr. Kramer", UserRole.HUISARTS, "Persoonlijke thuissituatie besproken.", true);
        voegVoorbeeldAllergieToe(currentPatient, "Penicilline");
        patients.add(currentPatient);

        Patient patient2 = new Patient(2, "Veldmuis", "Maria",
                LocalDate.of(1958, 10, 10), 1.62, 72.0);
        voegVoorbeeldMedicatieToe(patient2,
                new Medication(1, "Maagbeschermer", "Omeprazol", 20));
        voegVoorbeeldConsultToe(patient2,
                "Fysio Sam", UserRole.FYSIO, "Loopoefeningen thuis meegegeven.", false);
        voegVoorbeeldAllergieToe(patient2, "Latex");
        patients.add(patient2);

        Patient patient3 = new Patient(3, "Broekhuis", "Ritha",
                LocalDate.of(1991, 5, 11), 1.70, 69.0);
        voegVoorbeeldMedicatieToe(patient3,
                new Medication(1, "Antibioticum", "Amoxicilline", 500),
                new Medication(2, "Pijnstiller", "Naproxen", 250));
        voegVoorbeeldConsultToe(patient3,
                "Dr. Kramer", UserRole.HUISARTS, "Controle na antibioticakuur.", false);
        patients.add(patient3);

        Patient patient4 = new Patient(4, "Zengin", "Seher",
                LocalDate.of(1999, 9, 11), 1.65, 58.0);
        voegVoorbeeldAllergieToe(patient4, "Noten");
        patients.add(patient4);

        Patient patient5 = new Patient(5, "Boedha", "Anneminke",
                LocalDate.of(1976, 4, 11), 1.73, 81.0);
        voegVoorbeeldMedicatieToe(patient5,
                new Medication(1, "Allergiemiddel", "Cetirizine", 10));
        voegVoorbeeldConsultToe(patient5,
                "Dr. Kramer", UserRole.HUISARTS, "Allergieklachten seizoensgebonden.", false);
        voegVoorbeeldAllergieToe(patient5, "Pollen");
        patients.add(patient5);

        Patient patient6 = new Patient(6, "Ana", "Umay",
                LocalDate.of(1980, 3, 11), 1.60, 55.0);
        voegVoorbeeldConsultToe(patient6,
                "Fysio Sam", UserRole.FYSIO, "Nekspieren losmaken met oefeningen.", false);
        patients.add(patient6);

        Patient patient7 = new Patient(7, "Reina", "Gizem",
                LocalDate.of(1978, 2, 11), 1.67, 62.0);
        voegVoorbeeldMedicatieToe(patient7,
                new Medication(1, "Pijnstiller", "Diclofenac", 50));
        voegVoorbeeldAllergieToe(patient7, "Schaaldieren");
        patients.add(patient7);
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    public Patient getCurrentPatient() {
        return currentPatient;
    }

    public boolean selectPatientById(int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) {
                currentPatient = patient;
                return true;
            }
        }
        return false;
    }

    private void voegVoorbeeldMedicatieToe(Patient patient, Medication... medications) {
        for (Medication medication : medications) {
            patient.getMedicationManager().addMedication(medication);
        }
    }

    private void voegVoorbeeldConsultToe(Patient patient, Object... consultData) {
        for (int i = 0; i < consultData.length; i += 4) {
            patient.getConsultManager().addConsult(
                    (String) consultData[i],
                    (UserRole) consultData[i + 1],
                    (String) consultData[i + 2],
                    (boolean) consultData[i + 3]);
        }
    }

    private void voegVoorbeeldAllergieToe(Patient patient, String... allergies) {
        for (String allergy : allergies) {
            patient.addAllergy(allergy);
        }
    }
}
