# Broncode Zorgapp

Dit bestand bevat een actueel overzicht van de broncode van de Zorgapp.
De inhoud is bijgewerkt vanuit de bestanden in de map `src`.

## Samenvatting

De Zorgapp is een Java-consoleapplicatie waarin een zorgmedewerker eerst een rol kiest en daarna via menu's patientgegevens kan bekijken of beheren. De beschikbare functies hangen af van de gekozen rol.

## Mappenstructuur

- `src/Zorgapp/app`: startpunt van de applicatie.
- `src/Zorgapp/menu`: menu's en menulogica.
- `src/Zorgapp/model`: data en domeinlogica, zoals patienten, gebruikers, medicatie en consulten.

## Broncode

### `src\Zorgapp\app\Zorgapp.java`

```java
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
```

### `src\Zorgapp\menu\Administration.java`

```java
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
```

### `src\Zorgapp\menu\MenuPrinter.java`

```java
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
```

### `src\Zorgapp\model\ApothekerUser.java`

```java
package Zorgapp.model;

public class ApothekerUser extends User {

    public ApothekerUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.APOTHEKER;
    }

    @Override
    public boolean canOpenMedicationMenu() {
        return getRole().canOpenMedicationMenu();
    }

    @Override
    public boolean canAdjustMedicationDosage() {
        return getRole().canAdjustMedicationDosage();
    }

    @Override
    public boolean canViewMedication(Medication medication) {
        return getRole().canViewMedication(medication);
    }

    @Override
    public boolean canOpenConsultMenu() {
        return getRole().canOpenConsultMenu();
    }

    @Override
    public boolean canViewConsult(Consult consult) {
        return getRole().canViewConsult(consult);
    }

    @Override
    public boolean canWriteConsult() {
        return getRole().canWriteConsult();
    }

    @Override
    public boolean canWriteSensitiveConsult() {
        return getRole().canWriteSensitiveConsult();
    }

    @Override
    public boolean canViewAllergies() {
        return getRole().canViewAllergies();
    }
}
```

### `src\Zorgapp\model\Consult.java`

```java
package Zorgapp.model;

public class Consult {

    private final int id;
    private final String authorName;
    private final UserRole authorRole;
    private final String note;
    private final boolean sensitive;

    public Consult(int id, String authorName, UserRole authorRole, String note, boolean sensitive) {
        if (authorName == null || authorName.isBlank()) {
            throw new IllegalArgumentException("Naam van de auteur is verplicht.");
        }
        if (authorRole == null) {
            throw new IllegalArgumentException("Rol van de auteur is verplicht.");
        }
        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("Consulttekst is verplicht.");
        }

        this.id = id;
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.note = note;
        this.sensitive = sensitive;
    }

    public int getId() {
        return id;
    }

    public String getAuthorName() {
        return authorName;
    }

    public UserRole getAuthorRole() {
        return authorRole;
    }

    public String getNote() {
        return note;
    }

    public boolean isSensitive() {
        return sensitive;
    }
}
```

### `src\Zorgapp\model\ConsultList.java`

```java
package Zorgapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsultList {

    private final List<Consult> consults;
    private int nextConsultId;

    public ConsultList() {
        consults = new ArrayList<>();
        nextConsultId = 1;
    }

    public List<Consult> getConsults() {
        return Collections.unmodifiableList(consults);
    }

    public void addConsult(String authorName, UserRole authorRole, String note, boolean sensitive) {
        consults.add(new Consult(nextConsultId, authorName, authorRole, note, sensitive));
        nextConsultId++;
    }
}
```

### `src\Zorgapp\model\FysioUser.java`

```java
package Zorgapp.model;

public class FysioUser extends User {

    public FysioUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.FYSIO;
    }

    @Override
    public boolean canOpenMedicationMenu() {
        return getRole().canOpenMedicationMenu();
    }

    @Override
    public boolean canAdjustMedicationDosage() {
        return getRole().canAdjustMedicationDosage();
    }

    @Override
    public boolean canViewMedication(Medication medication) {
        return getRole().canViewMedication(medication);
    }

    @Override
    public boolean canOpenConsultMenu() {
        return getRole().canOpenConsultMenu();
    }

    @Override
    public boolean canViewConsult(Consult consult) {
        return getRole().canViewConsult(consult);
    }

    @Override
    public boolean canWriteConsult() {
        return getRole().canWriteConsult();
    }

    @Override
    public boolean canWriteSensitiveConsult() {
        return getRole().canWriteSensitiveConsult();
    }

    @Override
    public boolean canViewAllergies() {
        return getRole().canViewAllergies();
    }
}
```

### `src\Zorgapp\model\HuisartsUser.java`

```java
package Zorgapp.model;

public class HuisartsUser extends User {

    public HuisartsUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.HUISARTS;
    }

    @Override
    public boolean canOpenMedicationMenu() {
        return getRole().canOpenMedicationMenu();
    }

    @Override
    public boolean canAdjustMedicationDosage() {
        return getRole().canAdjustMedicationDosage();
    }

    @Override
    public boolean canViewMedication(Medication medication) {
        return getRole().canViewMedication(medication);
    }

    @Override
    public boolean canOpenConsultMenu() {
        return getRole().canOpenConsultMenu();
    }

    @Override
    public boolean canViewConsult(Consult consult) {
        return getRole().canViewConsult(consult);
    }

    @Override
    public boolean canWriteConsult() {
        return getRole().canWriteConsult();
    }

    @Override
    public boolean canWriteSensitiveConsult() {
        return getRole().canWriteSensitiveConsult();
    }

    @Override
    public boolean canViewAllergies() {
        return getRole().canViewAllergies();
    }
}
```

### `src\Zorgapp\model\Medication.java`

```java
package Zorgapp.model;

public class Medication {

    private final int id;
    private String type;
    private String name;
    private double dosage;


    public Medication(int id, String type, String name, double dosage) {
        this.id = id;
        setType(type);
        setName(name);
        setDosage(dosage);
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Medicatiesoort is verplicht.");
        }
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medicatienaam is verplicht.");
        }
        this.name = name;
    }

    public double getDosage() {
        return dosage;
    }

    public void setDosage(double dosage) {
        if (dosage <= 0) {
            throw new IllegalArgumentException("Dosering moet groter zijn dan 0.");
        }
        this.dosage = dosage;
    }

    public String getDescription() {
        return String.format("%s: %s (%.1f mg)", type, name, dosage);
    }

    public boolean isPainkiller() {
        return "Pijnstiller".equalsIgnoreCase(type);
    }
}
```

### `src\Zorgapp\model\MedicationList.java`

```java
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
```

### `src\Zorgapp\model\Patient.java`

```java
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
```

### `src\Zorgapp\model\PatientManager.java`

```java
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
```

### `src\Zorgapp\model\TandartsUser.java`

```java
package Zorgapp.model;

public class TandartsUser extends User {

    public TandartsUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.TANDARTS;
    }

    @Override
    public boolean canOpenMedicationMenu() {
        return getRole().canOpenMedicationMenu();
    }

    @Override
    public boolean canAdjustMedicationDosage() {
        return getRole().canAdjustMedicationDosage();
    }

    @Override
    public boolean canViewMedication(Medication medication) {
        return getRole().canViewMedication(medication);
    }

    @Override
    public boolean canOpenConsultMenu() {
        return getRole().canOpenConsultMenu();
    }

    @Override
    public boolean canViewConsult(Consult consult) {
        return getRole().canViewConsult(consult);
    }

    @Override
    public boolean canWriteConsult() {
        return getRole().canWriteConsult();
    }

    @Override
    public boolean canWriteSensitiveConsult() {
        return getRole().canWriteSensitiveConsult();
    }

    @Override
    public boolean canViewAllergies() {
        return getRole().canViewAllergies();
    }
}
```

### `src\Zorgapp\model\User.java`

```java
package Zorgapp.model;

public abstract class User {
    private final String userName;
    private final int userID;

    public User(int id, String name) {
        this.userID = id;
        this.userName = name;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserID() {
        return userID;
    }

    public abstract UserRole getRole();

    public abstract boolean canOpenMedicationMenu();

    public abstract boolean canAdjustMedicationDosage();

    public abstract boolean canViewMedication(Medication medication);

    public abstract boolean canOpenConsultMenu();

    public abstract boolean canViewConsult(Consult consult);

    public abstract boolean canWriteConsult();

    public abstract boolean canWriteSensitiveConsult();

    public abstract boolean canViewAllergies();
}
```

### `src\Zorgapp\model\UserRole.java`

```java
package Zorgapp.model;

public enum UserRole {
    HUISARTS,
    FYSIO,
    TANDARTS,
    APOTHEKER;

    public boolean canViewMedication(Medication medication) {
        if (medication == null) {
            return false;
        }

        return switch (this) {
            case HUISARTS, APOTHEKER -> true;
            case FYSIO -> medication.isPainkiller();
            case TANDARTS -> false;
        };
    }

    public boolean canAdjustMedicationDosage() {
        return this == HUISARTS;
    }

    public boolean canViewConsult(Consult consult) {
        if (consult == null) {
            return false;
        }

        return switch (this) {
            case HUISARTS -> true;
            case FYSIO -> !consult.isSensitive();
            case TANDARTS, APOTHEKER -> false;
        };
    }

    public boolean canWriteConsult() {
        return this == HUISARTS || this == FYSIO;
    }

    public boolean canWriteSensitiveConsult() {
        return this == HUISARTS;
    }

    public boolean canViewAllergies() {
        return this == TANDARTS || this == APOTHEKER;
    }

    public boolean canOpenMedicationMenu() {
        return this == HUISARTS || this == FYSIO || this == APOTHEKER;
    }

    public boolean canOpenConsultMenu() {
        return this == HUISARTS || this == FYSIO;
    }

    public String getDisplayName() {
        return switch (this) {
            case HUISARTS -> "Huisarts";
            case FYSIO -> "Fysio";
            case TANDARTS -> "Tandarts";
            case APOTHEKER -> "Apotheker";
        };
    }
}
```

### `src\Zorgapp\zorgapp-flow.dot`

```dot
digraph ZorgAppFlow {
    rankdir=TB;

    start [label="Start"];
    main [label="ZorgApp.main()"];
    user [label="Maak User"];
    admin [label="Maak Administration"];
    constructor [label="Administration constructor"];
    list [label="Maak patientenlijst"];
    add [label="Voeg patienten toe"];
    menu [label="Start menu()"];
    show [label="Toon patientenlijst"];
    loop [label="Menu herhaalt"];
    choice [label="Lees keuze"];
    stop [label="Stop"];
    view [label="Toon patientdata"];
    bmi [label="Toon BMI"];
    select [label="Selecteer patient"];
    end [label="Einde"];

    start -> main;
    main -> user;
    user -> admin;
    admin -> constructor;
    constructor -> list;
    list -> add;
    add -> menu;
    menu -> show;
    show -> loop;
    loop -> choice;

    choice -> stop [label="0"];
    choice -> view [label="1"];
    choice -> bmi [label="2"];
    choice -> select [label="3"];

    view -> loop;
    bmi -> loop;
    select -> loop;
    stop -> end;
}
```

