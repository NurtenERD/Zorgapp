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