package Zorgapp.app;

import java.util.Scanner;
import Zorgapp.menu.Administration;
import Zorgapp.model.ApothekerUser;
import Zorgapp.model.FysioUser;
import Zorgapp.model.HuisartsUser;
import Zorgapp.model.TandartsUser;
import Zorgapp.model.User;
import Zorgapp.model.UserRole;

public class Zorgapp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UserRole selectedRole = chooseRole(scanner);
        if (selectedRole == null) {
            scanner.close();
            return;
        }
        User user = createUser(selectedRole);

        System.out.format("Current user: [%d] %s - rol: %s%n",
                user.getUserID(),
                user.getUserName(),
                user.getRole());

        Administration administration = new Administration(user);
        administration.menu(scanner);
        scanner.close();
    }

    private static UserRole chooseRole(Scanner scanner) {
        while (true) {
            System.out.println("Kies een rol:");
            System.out.println("1: Huisarts");
            System.out.println("2: Apotheker");
            System.out.println("3: Fysio");
            System.out.println("4: Tandarts");
            System.out.print("Maak een keuze: ");

            if (!scanner.hasNextLine()) {
                System.out.println("Geen invoer ontvangen. Programma stopt.");
                return null;
            }

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    return UserRole.HUISARTS;
                case "2":
                    return UserRole.APOTHEKER;
                case "3":
                    return UserRole.FYSIO;
                case "4":
                    return UserRole.TANDARTS;
                default:
                    System.out.println("Ongeldige keuze. Kies 1 t/m 4.");
            }
        }
    }

    private static User createUser(UserRole role) {
        switch (role) {
            case HUISARTS:
                return new HuisartsUser(1, "Dr. Veldman");
            case APOTHEKER:
                return new ApothekerUser(2, "Apotheker Jan");
            case FYSIO:
                return new FysioUser(3, "Fysio Sanne");
            case TANDARTS:
                return new TandartsUser(4, "Tandarts Eva");
            default:
                throw new IllegalArgumentException("Onbekende rol.");
        }
    }
}
