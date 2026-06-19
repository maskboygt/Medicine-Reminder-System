package com.medicinereminder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class Patient {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final String name;
    private final List<Medicine> medicines;
    private final List<Reminder> reminders;

    public Patient(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.name = name.trim();
        this.medicines = new ArrayList<Medicine>();
        this.reminders = new ArrayList<Reminder>();
    }

    public String getName() {
        return name;
    }

    public List<Medicine> getMedicines() {
        return Collections.unmodifiableList(medicines);
    }

    public List<Reminder> getReminders() {
        return Collections.unmodifiableList(reminders);
    }


    public void addMedicine(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null.");
        }
        if (!medicines.contains(medicine)) {
            medicines.add(medicine);
        }
    }


    public Reminder setReminder(Medicine medicine, LocalTime time, LocalDate date) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Reminder time cannot be null.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Reminder date cannot be null.");
        }
        if (!medicines.contains(medicine)) {
            throw new IllegalArgumentException("Medicine must be added before setting a reminder: " + medicine.getName());
        }

        for (Reminder existing : reminders) {
            if (existing.getDate().equals(date)
                    && existing.getMedicine().equals(medicine)
                    && existing.getTime().equals(time)) {
                return existing;
            }
        }

        Reminder reminder = new Reminder(medicine, time, date);
        reminders.add(reminder);
        return reminder;
    }


    public Reminder setReminder(Medicine medicine, LocalTime time) {
        return setReminder(medicine, time, LocalDate.now());
    }


    public void displayDailySchedule() {
        displayDailySchedule(LocalDate.now());
    }


    public void displayDailySchedule(LocalDate date) {
        System.out.println();
        System.out.println("Daily Medication Schedule for " + name);
        System.out.println("Date: " + date.format(DATE_FORMAT));
        System.out.println("----------------------------------------");

        List<Reminder> dailyReminders = getRemindersForDate(date);
        if (dailyReminders.isEmpty()) {
            System.out.println("No reminders scheduled for this day.");
            return;
        }

        for (Reminder reminder : dailyReminders) {
            Medicine medicine = reminder.getMedicine();
            String status = reminder.isTaken() ? "TAKEN" : "PENDING";
            System.out.printf(
                    "%s | %s (%s) | %s%n",
                    reminder.getTime().format(TIME_FORMAT),
                    medicine.getName(),
                    medicine.getDosage(),
                    status
            );
            if (!medicine.getInstructions().isEmpty()) {
                System.out.println("         Instructions: " + medicine.getInstructions());
            }
        }
        System.out.println("----------------------------------------");
    }


    public boolean isMedicineTaken(Medicine medicine, LocalTime time, LocalDate date) {
        Reminder reminder = findReminder(medicine, time, date);
        return reminder != null && reminder.isTaken();
    }


    public boolean isMedicineTaken(Medicine medicine, LocalTime time) {
        return isMedicineTaken(medicine, time, LocalDate.now());
    }


    public boolean markMedicineAsTaken(Medicine medicine, LocalTime time, LocalDate date) {
        Reminder reminder = findReminder(medicine, time, date);
        if (reminder == null) {
            return false;
        }
        reminder.markAsTaken();
        return true;
    }

    public boolean markMedicineAsTaken(Medicine medicine, LocalTime time) {
        return markMedicineAsTaken(medicine, time, LocalDate.now());
    }


    public Medicine findMedicineByName(String name) {
        if (name == null) {
            return null;
        }
        for (Medicine medicine : medicines) {
            if (medicine.getName().equalsIgnoreCase(name.trim())) {
                return medicine;
            }
        }
        return null;
    }


    public List<Reminder> getDailyReminders(LocalDate date) {
        return getRemindersForDate(date);
    }

    private Reminder findReminder(Medicine medicine, LocalTime time, LocalDate date) {
        for (Reminder reminder : reminders) {
            if (reminder.getDate().equals(date) && reminder.matches(medicine, time)) {
                return reminder;
            }
        }
        return null;
    }

    private List<Reminder> getRemindersForDate(LocalDate date) {
        List<Reminder> dailyReminders = new ArrayList<Reminder>();
        for (Reminder reminder : reminders) {
            if (reminder.getDate().equals(date)) {
                dailyReminders.add(reminder);
            }
        }
        Collections.sort(dailyReminders, new Comparator<Reminder>() {
            @Override
            public int compare(Reminder a, Reminder b) {
                return a.getTime().compareTo(b.getTime());
            }
        });
        return dailyReminders;
    }
}
