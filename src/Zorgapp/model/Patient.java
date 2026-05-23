package Zorgapp.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient {

    private int id;
    private String surname;
    private String firstName;
    private LocalDate dateOfBirth;
    private double height;
    private double weight;

    private final MedicationList medicationList;
    private final ConsultList consultList;
    private final List<String> allergies;

    public Patient(int id, String surname, String firstName, LocalDate dateOfBirth, double height, double weight) {
        this.id = id;
        this.surname = surname;
        this.firstName = firstName;
        this.dateOfBirth = dateOfBirth;
        this.height = height;
        this.weight = weight;
        medicationList = new MedicationList();
        consultList = new ConsultList();
        allergies = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getSurname() {
        return surname;
    }

    public String getFirstName() {
        return firstName;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    public double calculateBmi() {
        return weight / (height * height);
    }

    public MedicationList getMedicationManager() {
        return medicationList;
    }

    public ConsultList getConsultManager() {
        return consultList;
    }

    public List<String> getAllergies() {
        return Collections.unmodifiableList(allergies);
    }

    public void addAllergy(String allergy) {
        if (allergy == null || allergy.isBlank()) {
            throw new IllegalArgumentException("Allergie is verplicht.");
        }
        allergies.add(allergy);
    }

    public void viewData() {
        System.out.format("===== Patient id=%d ==============================%n", id);
        System.out.format("%-17s %s%n", "Achternaam:", surname);
        System.out.format("%-17s %s%n", "Voornaam:", firstName);
        System.out.format("%-17s %s%n", "Geboortedatum:", dateOfBirth);
        System.out.format("%-17s %.2f m%n", "Lengte:", height);
        System.out.format("%-17s %.1f kg%n", "Gewicht:", weight);
        System.out.format("%-17s %d%n", "Leeftijd:", getAge());
        System.out.format("%-17s %.1f%n", "BMI:", calculateBmi());
        System.out.format("%-17s %d%n", "Medicaties:", medicationList.getMedications().size());
        System.out.format("%-17s %d%n", "Consulten:", consultList.getConsults().size());
        System.out.format("%-17s %d%n", "Allergieen:", allergies.size());
    }


    public String fullName() {
        return String.format("%s %s [%s]", firstName, surname, dateOfBirth);
    }
}
