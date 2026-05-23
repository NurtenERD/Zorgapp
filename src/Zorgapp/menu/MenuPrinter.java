package Zorgapp.menu;

import Zorgapp.model.Patient;
import Zorgapp.model.User;

public class MenuPrinter {

    public void printMainMenu() {
        System.out.println("=".repeat(77));
        System.out.println("HOOFDMENU");
        System.out.println("0: STOP");
        System.out.println("1: Patient menu");
        System.out.print("Maak een keuze: ");
    }

    public void printPatientMenu(Patient currentPatient, User user) {
        System.out.println("-".repeat(77));
        System.out.println("PATIENT-MENU");
        System.out.println("Huidige patient: " + currentPatient.fullName());
        System.out.println("Rol: " + user.getRole());
        System.out.println("-".repeat(77));

        System.out.println("ALGEMEEN");
        System.out.println("0: Terug naar hoofdmenu");
        System.out.println("1: Toon patient data");
        System.out.println("2: Toon patient BMI");
        System.out.println("3: Toon patientenlijst en kies een patient");

        if (user.canOpenMedicationMenu()) {
            System.out.println();
            System.out.println("MEDICATIE");
            System.out.println("4: Toon medicatie");
        }

        if (user.canAdjustMedicationDosage()) {
            System.out.println("5: Pas medicatiedosis aan");
        }

        if (user.canOpenConsultMenu()) {
            System.out.println();
            System.out.println("CONSULTEN");
            System.out.println("6: Toon consulten");
        }

        if (user.canWriteConsult()) {
            System.out.println("7: Schrijf consult");
        }

        if (user.canViewAllergies()) {
            System.out.println();
            System.out.println("OVERIG");
            System.out.println("8: Toon allergieen");
        }

        System.out.print("Maak een keuze: ");
    }

    public void printPatientsHeader() {
        System.out.println("Patientenlijst:");
    }
}
