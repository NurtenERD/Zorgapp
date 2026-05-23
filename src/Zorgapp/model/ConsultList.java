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
