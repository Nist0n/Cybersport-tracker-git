package ru.mirea.pavlovve.fragmentapp.ui;

/** Простая модель дела для списка практики №6. */
public class TodoTask {

    private final String title;
    private boolean done;

    public TodoTask(String title, boolean done) {
        this.title = title;
        this.done = done;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDone() {
        return done;
    }

    public void toggle() {
        done = !done;
    }
}
