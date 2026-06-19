package com.medicinereminder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Reminder {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final Medicine medicine;
    private final LocalTime time;
    private final LocalDate date;
    private boolean taken;

    public Reminder(Medicine medicine, LocalTime time, LocalDate date) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Reminder time cannot be null.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Reminder date cannot be null.");
        }
        this.medicine = medicine;
        this.time = time;
        this.date = date;
        this.taken = false;
    }

    public Reminder(Medicine medicine, LocalTime time) {
        this(medicine, time, LocalDate.now());
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public LocalTime getTime() {
        return time;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isTaken() {
        return taken;
    }

    public void markAsTaken() {
        taken = true;
    }

    public void markAsNotTaken() {
        taken = false;
    }

    public boolean matches(Medicine medicine, LocalTime time) {
        return this.medicine.equals(medicine) && this.time.equals(time);
    }

    @Override
    public String toString() {
        String status = taken ? "[TAKEN]" : "[PENDING]";
        return String.format("%s %s - %s", time.format(TIME_FORMAT), medicine.getName(), status);
    }
}
