package portal.model;

import java.time.LocalDate;

public class Milestone {

    private final String name;
    private final LocalDate dueDate;
    private final boolean completed;

    public Milestone(String name, LocalDate dueDate,
                     boolean completed) {
        this.name = name;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }
}
