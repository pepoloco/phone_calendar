package com.example.phone_calendar;

import java.io.Serializable;
import java.util.Objects;

public class Note implements Serializable {

    private static final String DELIMITER = "~";

    private int id;
    private int dayOfWeek; // 1 = понеделник
    private int hour;
    private int minute;
    private String title;
    private String description;
    private boolean done;

    public Note(int id, int dayOfWeek, int hour, int minute, String title, String description, boolean done) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.hour = hour;
        this.minute = minute;
        this.title = title;
        this.description = description;
        this.done = done;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    // Реда не трябва да съдържа разделителя, затова той се премахва от текстовите полета
    public String toLine() {
        String safeTitle = title.replace(DELIMITER, " ").replace("\n", " ");
        String safeDescription = description.replace(DELIMITER, " ").replace("\n", " ");
        return id + DELIMITER + dayOfWeek + DELIMITER + hour + DELIMITER + minute + DELIMITER
                + (done ? 1 : 0) + DELIMITER + safeTitle + DELIMITER + safeDescription;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Note)) return false;
        return id == ((Note) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Note fromLine(String line) {
        String[] parts = line.split(DELIMITER, 7);
        if (parts.length < 7) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0]);
            int dayOfWeek = Integer.parseInt(parts[1]);
            int hour = Integer.parseInt(parts[2]);
            int minute = Integer.parseInt(parts[3]);
            boolean done = "1".equals(parts[4]);
            String title = parts[5];
            String description = parts[6];
            return new Note(id, dayOfWeek, hour, minute, title, description, done);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
