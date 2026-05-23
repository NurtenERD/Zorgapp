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
