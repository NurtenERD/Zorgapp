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
