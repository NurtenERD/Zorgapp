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
