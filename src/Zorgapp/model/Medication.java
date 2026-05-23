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
