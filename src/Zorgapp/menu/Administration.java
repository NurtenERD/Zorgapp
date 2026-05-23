package Zorgapp.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import Zorgapp.model.Consult;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.PatientManager;
import Zorgapp.model.User;

public class Administration {

    // 1. Constanten

    // Hoofdmenu
    static final int STOP = 0;
    static final int PATIENT_MENU = 1;

    // Patientmenu
    static final int BACK = 0;
    static final int VIEW = 1;
    static final int BMI = 2;
    static final int LIST = 3;
    static final int MEDICATIONS = 4;
    static final int UPDATE_DOSAGE = 5;
    static final int VIEW_CONSULTS = 6;
    static final int WRITE_CONSULT = 7;
    static final int VIEW_ALLERGIES = 8;
    static final int NO_INPUT = -2;

    // 2. VELDEN
    // Deze objecten heeft Administration nodig om het menu te laten werken.

    private final PatientManager patientManager;
    private final User currentUser;
    private final MenuPrinter menuPrinter;

    // 3. CONSTRUCTOR

    // Bij het maken van Administration:
    // - slaan we de huidige gebruiker op
    // - maken we een PatientManager
    // - maken we een MenuPrinter

    public Administration(User user) {
        currentUser = user;
        patientManager = new PatientManager();
        menuPrinter = new MenuPrinter();
    }


    // 4. STARTPUNT VAN DE CLASS
    // Deze methode wordt vanuit Zorgapp aangeroepen.
    // Vanaf hier start het hoofdmenu van de applicatie.

    public void menu(Scanner scanner) {
        boolean nextCycle = true;

        while (nextCycle) {
            menuPrinter.printMainMenu();
            int choice = readChoice(scanner);
            if (choice == NO_INPUT) {
                break;
            }
            nextCycle = handleMainChoice(choice, scanner);
        }
    }


    // 5. HOOFDMENU-LOGICA
    // Deze methode verwerkt de keuze uit het hoofdmenu.
    // De gebruiker kan stoppen of naar het patientmenu gaan.

    private boolean handleMainChoice(int choice, Scanner scanner) {
        switch (choice) {
            case STOP:
                return false;

            case PATIENT_MENU:
                patientMenu(scanner);
                return true;

            default:
                System.out.println("Keuze is ongeldig. Kies 0 of 1.");
                return true;
        }
    }

    // 6. ROL- EN MENUCONTROLE
    // Deze methode controleert of een keuze beschikbaar is voor de rol van de huidige gebruiker.

    private boolean isChoiceAvailableForRole(int choice) {
        return switch (choice) {
            case BACK, VIEW, BMI, LIST -> true;
            case MEDICATIONS -> currentUser.canOpenMedicationMenu();
            case UPDATE_DOSAGE -> currentUser.canAdjustMedicationDosage();
            case VIEW_CONSULTS -> currentUser.canOpenConsultMenu();
            case WRITE_CONSULT -> currentUser.canWriteConsult();
            case VIEW_ALLERGIES -> currentUser.canViewAllergies();
            default -> false;
        };
    }

    // 7. PATIENTMENU-LOGICA
    // Hier komt de gebruiker in het submenu van een patient.
    // Eerst tonen we het menu, daarna lezen we de keuze,
    // controleren we de rechten en voeren we de actie uit.

    private void patientMenu(Scanner scanner) {
        boolean inPatientMenu = true;

        while (inPatientMenu) {
            menuPrinter.printPatientMenu(patientManager.getCurrentPatient(), currentUser);
            int choice = readChoice(scanner);

            if (choice == NO_INPUT) {
                break;
            }

            if (choice < 0) {
                continue;
            }

            if (!isChoiceAvailableForRole(choice)) {
                System.out.println("Deze optie is niet beschikbaar voor jouw rol.");
                continue;
            }

            switch (choice) {
                case BACK:
                    inPatientMenu = false;
                    break;

                case VIEW:
                    showCurrentPatientData();
                    break;

                case BMI:
                    showCurrentPatientBmi();
                    break;

                case LIST:
                    printPatients(scanner);
                    break;

                case MEDICATIONS:
                    showVisibleMedications();
                    break;

                case UPDATE_DOSAGE:
                    updateMedicationDosage(scanner);
                    break;

                case VIEW_CONSULTS:
                    showVisibleConsults();
                    break;

                case WRITE_CONSULT:
                    writeConsult(scanner);
                    break;

                case VIEW_ALLERGIES:
                    showAllergies();
                    break;

                default:
                    System.out.println("Keuze is ongeldig. Kies 0 t/m 8.");
                    break;
            }
        }
    }


    // 8. PATIENTGEGEVENS EN SELECTIE
    // - patientgegevens tonen
    // - BMI tonen
    // - patientenlijst tonen
    // - een patient kiezen

    private void showCurrentPatientData() {
        patientManager.getCurrentPatient().viewData();      //
    }

    private void showCurrentPatientBmi() {
        System.out.printf("BMI van %s: %.1f%n",
                patientManager.getCurrentPatient().fullName(),
                patientManager.getCurrentPatient().calculateBmi());
    }

    private void printPatients(Scanner scanner) {
        menuPrinter.printPatientsHeader();

        for (Patient patient : patientManager.getPatients()) {
            System.out.printf("[%d] %s%n", patient.getId(), patient.fullName());
        }

        selectPatient(scanner);
    }

    private void selectPatient(Scanner scanner) {
        System.out.print("Voer een patient-id in: ");
        int selectedId = readChoice(scanner);

        if (selectedId == NO_INPUT || selectedId < 0) {
            return;
        }

        if (patientManager.selectPatientById(selectedId)) {
            System.out.println("Gekozen patient: "
                    + patientManager.getCurrentPatient().fullName());
        } else {
            System.out.println("Patient niet gevonden.");
        }
    }

    // =========================
    // 9. MEDICATIE
    // =========================
    // Dit blok gaat over:
    // - zichtbare medicatie tonen
    // - dosering aanpassen
    // - helpers voor zichtbare medicatie

    private void showVisibleMedications() {
        List<Medication> visibleMedications = getVisibleMedications();

        if (visibleMedications.isEmpty()) {
            System.out.println("Geen zichtbare medicatie voor deze rol.");
            return;
        }

        System.out.println("Zichtbare medicatie:");
        for (Medication medication : visibleMedications) {
            System.out.printf("[%d] %s%n", medication.getId(), medication.getDescription());
        }
    }

    private void updateMedicationDosage(Scanner scanner) {
        if (!currentUser.canAdjustMedicationDosage()) {
            System.out.println("Je rol mag de medicatiedosis niet aanpassen.");
            return;
        }

        List<Medication> visibleMedications = getVisibleMedications();
        if (visibleMedications.isEmpty()) {
            System.out.println("Er is geen medicatie beschikbaar om aan te passen.");
            return;
        }

        showVisibleMedications();

        System.out.print("Voer de medicatie-id in: ");
        int medicationId = readChoice(scanner);
        if (medicationId == NO_INPUT || medicationId < 0) {
            return;
        }

        Medication medication = findVisibleMedicationById(medicationId);
        if (medication == null) {
            System.out.println("Medicatie niet gevonden of niet toegankelijk.");
            return;
        }

        System.out.print("Voer de nieuwe dosering in mg in: ");
        double newDosage = readDouble(scanner);
        if (Double.isNaN(newDosage)) {
            return;
        }

        try {
            patientManager.getCurrentPatient().getMedicationManager().updateMedication(
                    medicationId,
                    medication.getType(),
                    medication.getName(),
                    newDosage);
            System.out.println("Dosering aangepast.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private List<Medication> getVisibleMedications() {
        List<Medication> visibleMedications = new ArrayList<>();

        for (Medication medication : patientManager.getCurrentPatient()
                .getMedicationManager().getMedications()) {
            if (currentUser.canViewMedication(medication)) {
                visibleMedications.add(medication);
            }
        }

        return visibleMedications;
    }

    private Medication findVisibleMedicationById(int id) {
        for (Medication medication : getVisibleMedications()) {
            if (medication.getId() == id) {
                return medication;
            }
        }
        return null;
    }

    // =========================
    // 10. CONSULTEN
    // =========================
    // Dit blok gaat over:
    // - zichtbare consulten tonen
    // - nieuwe consulten schrijven
    // - helpers voor zichtbare consulten

    private void showVisibleConsults() {
        List<Consult> visibleConsults = getVisibleConsults();

        if (visibleConsults.isEmpty()) {
            System.out.println("Geen zichtbare consulten voor deze rol.");
            return;
        }

        System.out.println("Zichtbare consulten:");
        for (Consult consult : visibleConsults) {
            String sensitivity = consult.isSensitive() ? "gevoelig" : "niet-gevoelig";

            System.out.printf("[%d] %s (%s, %s): %s%n",
                    consult.getId(),
                    consult.getAuthorName(),
                    consult.getAuthorRole(),
                    sensitivity,
                    consult.getNote());
        }
    }

    private void writeConsult(Scanner scanner) {
        if (!currentUser.canWriteConsult()) {
            System.out.println("Je rol mag geen consulten schrijven.");
            return;
        }

        System.out.print("Schrijf het consult: ");
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Terug naar het menu.");
            return;
        }
        String note = scanner.nextLine().trim();

        if (note.isBlank()) {
            System.out.println("Consulttekst is verplicht.");
            return;
        }

        boolean sensitive = false;

        if (currentUser.canWriteSensitiveConsult()) {
            sensitive = askYesNo(scanner, "Is dit consult gevoelig? (j/n): ");
        }

        patientManager.getCurrentPatient().getConsultManager().addConsult(
                currentUser.getUserName(),
                currentUser.getRole(),
                note,
                sensitive);

        System.out.println("Consult opgeslagen.");
    }

    private List<Consult> getVisibleConsults() {
        List<Consult> visibleConsults = new ArrayList<>();

        for (Consult consult : patientManager.getCurrentPatient()
                .getConsultManager().getConsults()) {
            if (currentUser.canViewConsult(consult)) {
                visibleConsults.add(consult);
            }
        }

        return visibleConsults;
    }

    // =========================
    // 11. ALLERGIEEN
    // =========================
    // Dit blok gaat alleen over het tonen van allergieen.

    private void showAllergies() {
        if (!currentUser.canViewAllergies()) {
            System.out.println("Je rol mag geen allergieen inzien.");
            return;
        }

        List<String> allergies = patientManager.getCurrentPatient().getAllergies();

        if (allergies.isEmpty()) {
            System.out.println("Geen allergieen bekend.");
            return;
        }

        System.out.println("Allergieen:");
        for (String allergy : allergies) {
            System.out.println("- " + allergy);
        }
    }

    // =========================
    // 12. ALGEMENE INPUT-HULP
    // =========================
    // Dit zijn kleine hulpmethodes voor invoer.

    private int readChoice(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Programma stopt.");
            return NO_INPUT;
        }

        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik alleen cijfers.");
            return -1;
        }
    }

    private double readDouble(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Terug naar het menu.");
            return Double.NaN;
        }

        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik een geldig getal.");
            return Double.NaN;
        }
    }

    private boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("Geen invoer ontvangen. Antwoord wordt als nee verwerkt.");
                return false;
            }
            String answer = scanner.nextLine().trim().toLowerCase();

            if ("j".equals(answer) || "ja".equals(answer)) {
                return true;
            }

            if ("n".equals(answer) || "nee".equals(answer)) {
                return false;
            }

            System.out.println("Antwoord met j of n.");
        }
    }
}
