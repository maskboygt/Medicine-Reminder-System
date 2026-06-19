package com.medicinereminder;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;


public class ConsoleUI {

    private static final int BOX_WIDTH = 52;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");

    private final Scanner scanner;
    private Patient patient;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printWelcome();
        patient = loadOrCreatePatient();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addMedicine();
                    break;
                case "2":
                    setReminder();
                    break;
                case "3":
                    viewDailySchedule();
                    break;
                case "4":
                    markAsTaken();
                    break;
                case "5":
                    checkIfTaken();
                    break;
                case "6":
                    listMedicines();
                    break;
                case "7":
                    saveData();
                    break;
                case "0":
                    saveData();
                    printGoodbye();
                    running = false;
                    break;
                default:
                    printError("Invalid choice. Please enter a number from 0 to 7.");
            }
            if (running && !choice.equals("7")) {
                pause();
            }
        }
    }

    private Patient loadOrCreatePatient() {
        try {
            Patient loaded = DataStore.load();
            if (loaded != null) {
                printSuccess("Welcome back, " + loaded.getName() + "!");
                printInfo("Loaded saved data from " + DataStore.getDataFilePath());
                return loaded;
            }
        } catch (IOException e) {
            printError("Could not load saved data: " + e.getMessage());
        }

        printSection("New Patient Setup");
        System.out.println(ConsoleColors.label("Enter your name: ") + ConsoleColors.body(""));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String name = scanner.nextLine().trim();
        while (name.isEmpty()) {
            printError("Name cannot be empty.");
            System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
            name = scanner.nextLine().trim();
        }
        Patient newPatient = new Patient(name);
        printSuccess("Profile created for " + name + ".");
        return newPatient;
    }

    private void addMedicine() {
        printSection("Add Medicine");
        System.out.println(ConsoleColors.label("Medicine name: "));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            printError("Medicine name is required.");
            return;
        }

        System.out.println(ConsoleColors.label("Dosage (e.g. 500mg): "));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String dosage = scanner.nextLine().trim();

        System.out.println(ConsoleColors.label("Instructions (optional): "));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String instructions = scanner.nextLine().trim();

        Medicine medicine = new Medicine(name, dosage, instructions);
        patient.addMedicine(medicine);
        saveQuietly();
        printSuccess("Added medicine: " + medicine.getName());
    }

    private void setReminder() {
        if (patient.getMedicines().isEmpty()) {
            printError("Add a medicine first before setting reminders.");
            return;
        }

        printSection("Set Reminder Time");
        Medicine medicine = selectMedicine("Select medicine");
        if (medicine == null) {
            return;
        }

        System.out.println(ConsoleColors.label("Enter time (HH:mm, e.g. 08:30): "));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String timeInput = scanner.nextLine().trim();
        LocalTime time = parseTime(timeInput);
        if (time == null) {
            printError("Invalid time format. Use HH:mm.");
            return;
        }

        patient.setReminder(medicine, time);
        saveQuietly();
        printSuccess("Reminder set for " + medicine.getName() + " at " + time.format(TIME_FORMAT) + ".");
    }

    private void viewDailySchedule() {
        printSection("Daily Medication Schedule");
        LocalDate today = LocalDate.now();
        System.out.println(ConsoleColors.body("Patient: " + patient.getName()));
        System.out.println(ConsoleColors.body("Date: " + today.format(DATE_FORMAT)));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));

        List<Reminder> reminders = patient.getDailyReminders(today);
        if (reminders.isEmpty()) {
            System.out.println(ConsoleColors.boxRow(ConsoleColors.body("No reminders scheduled for today."), BOX_WIDTH));
        } else {
            for (Reminder reminder : reminders) {
                Medicine medicine = reminder.getMedicine();
                String status = reminder.isTaken()
                        ? ConsoleColors.success("TAKEN")
                        : ConsoleColors.label("PENDING");
                String row = ConsoleColors.BRIGHT_GREEN + reminder.getTime().format(TIME_FORMAT) + ConsoleColors.RESET
                        + ConsoleColors.WHITE + "  " + medicine.getName()
                        + " (" + medicine.getDosage() + ")  " + ConsoleColors.RESET
                        + status;
                System.out.println(ConsoleColors.boxRow(row, BOX_WIDTH));
            }
        }
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
    }

    private void markAsTaken() {
        List<Reminder> todayReminders = patient.getDailyReminders(LocalDate.now());
        if (todayReminders.isEmpty()) {
            printError("No reminders scheduled for today.");
            return;
        }

        printSection("Mark Medicine as Taken");
        Reminder reminder = selectReminder(todayReminders, "Select reminder to mark as taken");
        if (reminder == null) {
            return;
        }

        if (reminder.isTaken()) {
            printInfo(reminder.getMedicine().getName() + " at "
                    + reminder.getTime().format(TIME_FORMAT) + " is already marked as taken.");
            return;
        }

        patient.markMedicineAsTaken(reminder.getMedicine(), reminder.getTime());
        saveQuietly();
        printSuccess("Marked " + reminder.getMedicine().getName() + " at "
                + reminder.getTime().format(TIME_FORMAT) + " as TAKEN.");
    }

    private void checkIfTaken() {
        List<Reminder> todayReminders = patient.getDailyReminders(LocalDate.now());
        if (todayReminders.isEmpty()) {
            printError("No reminders scheduled for today.");
            return;
        }

        printSection("Check if Medicine Taken");
        Reminder reminder = selectReminder(todayReminders, "Select reminder to check");
        if (reminder == null) {
            return;
        }

        if (reminder.isTaken()) {
            printSuccess(reminder.getMedicine().getName() + " at "
                    + reminder.getTime().format(TIME_FORMAT) + " has been TAKEN.");
        } else {
            printInfo(reminder.getMedicine().getName() + " at "
                    + reminder.getTime().format(TIME_FORMAT) + " is still PENDING.");
        }
    }

    private void listMedicines() {
        printSection("Your Medicines");
        List<Medicine> medicines = patient.getMedicines();
        if (medicines.isEmpty()) {
            printInfo("No medicines added yet.");
            return;
        }

        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
        int index = 1;
        for (Medicine medicine : medicines) {
            String row = ConsoleColors.menuOption(index, medicine.getName() + " (" + medicine.getDosage() + ")");
            System.out.println(ConsoleColors.boxRow(row, BOX_WIDTH));
            if (!medicine.getInstructions().isEmpty()) {
                System.out.println(ConsoleColors.boxRow(
                        ConsoleColors.body("    " + medicine.getInstructions()), BOX_WIDTH));
            }
            index++;
        }
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
    }

    private void saveData() {
        try {
            DataStore.save(patient);
            printSuccess("Data saved to " + DataStore.getDataFilePath());
        } catch (IOException e) {
            printError("Failed to save data: " + e.getMessage());
        }
    }

    private void saveQuietly() {
        try {
            DataStore.save(patient);
        } catch (IOException e) {
            printError("Auto-save failed: " + e.getMessage());
        }
    }

    private Medicine selectMedicine(String prompt) {
        List<Medicine> medicines = patient.getMedicines();
        System.out.println(ConsoleColors.label(prompt + ":"));
        for (int i = 0; i < medicines.size(); i++) {
            Medicine medicine = medicines.get(i);
            System.out.println(ConsoleColors.menuOption(i + 1, medicine.getName() + " (" + medicine.getDosage() + ")"));
        }
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index >= 0 && index < medicines.size()) {
                return medicines.get(index);
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        printError("Invalid selection.");
        return null;
    }

    private Reminder selectReminder(List<Reminder> reminders, String prompt) {
        System.out.println(ConsoleColors.label(prompt + ":"));
        for (int i = 0; i < reminders.size(); i++) {
            Reminder reminder = reminders.get(i);
            String status = reminder.isTaken() ? "TAKEN" : "PENDING";
            System.out.println(ConsoleColors.menuOption(i + 1,
                    reminder.getTime().format(TIME_FORMAT) + " - "
                            + reminder.getMedicine().getName() + " [" + status + "]"));
        }
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index >= 0 && index < reminders.size()) {
                return reminders.get(index);
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        printError("Invalid selection.");
        return null;
    }

    private LocalTime parseTime(String input) {
        try {
            return LocalTime.parse(input, TIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void printWelcome() {
        System.out.println();
        System.out.println(ConsoleColors.banner("  MEDICINE REMINDER SYSTEM  "));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(
                ConsoleColors.body("Stay on track with your daily medications."), BOX_WIDTH));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
        System.out.println();
    }

    private void printMenu() {
        System.out.println();
        System.out.println(ConsoleColors.title("  MAIN MENU"));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(1, "Add Medicine"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(2, "Set Reminder Time"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(3, "View Daily Schedule"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(4, "Mark Medicine as Taken"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(5, "Check if Medicine Taken"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(6, "List All Medicines"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(7, "Save Data"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxRow(ConsoleColors.menuOption(0, "Exit"), BOX_WIDTH));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
        System.out.println(ConsoleColors.label("Choose an option: "));
        System.out.print(ConsoleColors.WHITE + "> " + ConsoleColors.RESET);
    }

    private void printSection(String title) {
        System.out.println();
        System.out.println(ConsoleColors.title("  " + title.toUpperCase()));
        System.out.println(ConsoleColors.boxLine(BOX_WIDTH));
    }

    private void printGoodbye() {
        System.out.println();
        System.out.println(ConsoleColors.banner("  Thank you! Stay healthy.  "));
        System.out.println();
    }

    private void printSuccess(String message) {
        System.out.println(ConsoleColors.success("  + " + message));
    }

    private void printInfo(String message) {
        System.out.println(ConsoleColors.body("  * " + message));
    }

    private void printError(String message) {
        System.out.println(ConsoleColors.error("  ! " + message));
    }

    private void pause() {
        System.out.println();
        System.out.println(ConsoleColors.label("Press Enter to continue..."));
        scanner.nextLine();
    }
}
