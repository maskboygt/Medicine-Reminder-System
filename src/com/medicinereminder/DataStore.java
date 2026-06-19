package com.medicinereminder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class DataStore {

    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "patient.dat";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String DELIMITER = "|";

    private DataStore() {
    }

    public static void save(Patient patient) throws IOException {
        File dir = new File(DATA_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create data directory: " + DATA_DIR);
        }

        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(DATA_FILE));
            writer.write("PATIENT" + DELIMITER + escape(patient.getName()));
            writer.newLine();

            for (Medicine medicine : patient.getMedicines()) {
                writer.write("MEDICINE"
                        + DELIMITER + escape(medicine.getName())
                        + DELIMITER + escape(medicine.getDosage())
                        + DELIMITER + escape(medicine.getInstructions()));
                writer.newLine();
            }

            for (Reminder reminder : patient.getReminders()) {
                writer.write("REMINDER"
                        + DELIMITER + escape(reminder.getMedicine().getName())
                        + DELIMITER + reminder.getTime().format(TIME_FORMAT)
                        + DELIMITER + reminder.getDate().format(DATE_FORMAT)
                        + DELIMITER + (reminder.isTaken() ? "1" : "0"));
                writer.newLine();
            }
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public static Patient load() throws IOException {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return null;
        }

        Patient patient = null;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = splitLine(line);
                if (parts.length == 0) {
                    continue;
                }

                if ("PATIENT".equals(parts[0])) {
                    patient = new Patient(unescape(parts[1]));
                } else if ("MEDICINE".equals(parts[0]) && patient != null) {
                    patient.addMedicine(new Medicine(
                            unescape(parts[1]),
                            unescape(parts[2]),
                            unescape(parts[3])));
                } else if ("REMINDER".equals(parts[0]) && patient != null) {
                    Medicine medicine = patient.findMedicineByName(unescape(parts[1]));
                    if (medicine != null) {
                        LocalTime time = LocalTime.parse(unescape(parts[2]), TIME_FORMAT);
                        LocalDate date = LocalDate.parse(unescape(parts[3]), DATE_FORMAT);
                        Reminder reminder = patient.setReminder(medicine, time, date);
                        if ("1".equals(parts[4])) {
                            reminder.markAsTaken();
                        }
                    }
                }
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
        return patient;
    }

    public static String getDataFilePath() {
        return DATA_FILE;
    }

    private static String[] splitLine(String line) {
        return line.split("\\" + DELIMITER, -1);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace(DELIMITER, "\\" + DELIMITER);
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (escaping) {
                result.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
