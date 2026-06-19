package com.medicinereminder;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;


public class PatientTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("Running Medicine Reminder System tests...\n");

        testAddMedicine();
        testDuplicateMedicineNotAddedTwice();
        testSetReminderRequiresMedicine();
        testMarkMedicineAsTaken();
        testIsMedicineTaken();
        testDailyRemindersSortedByTime();
        testFindMedicineByName();
        testDataStoreSaveAndLoad();

        System.out.println();
        System.out.println("Results: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testAddMedicine() {
        Patient patient = new Patient("Test Patient");
        Medicine med = new Medicine("Aspirin", "100mg");
        patient.addMedicine(med);
        assertTrue("addMedicine increases count", patient.getMedicines().size() == 1);
        assertEquals("medicine name preserved", "Aspirin", patient.getMedicines().get(0).getName());
    }

    private static void testDuplicateMedicineNotAddedTwice() {
        Patient patient = new Patient("Test Patient");
        Medicine med = new Medicine("Aspirin", "100mg");
        patient.addMedicine(med);
        patient.addMedicine(new Medicine("aspirin", "200mg"));
        assertTrue("duplicate medicine ignored", patient.getMedicines().size() == 1);
    }

    private static void testSetReminderRequiresMedicine() {
        Patient patient = new Patient("Test Patient");
        Medicine med = new Medicine("Ibuprofen", "200mg");
        try {
            patient.setReminder(med, LocalTime.of(9, 0));
            fail("setReminder should fail when medicine not added");
        } catch (IllegalArgumentException e) {
            pass("setReminder rejects unknown medicine");
        }
    }

    private static void testMarkMedicineAsTaken() {
        Patient patient = new Patient("Test Patient");
        Medicine med = new Medicine("Vitamin C", "500mg");
        patient.addMedicine(med);
        patient.setReminder(med, LocalTime.of(8, 0));
        assertTrue("mark as taken succeeds", patient.markMedicineAsTaken(med, LocalTime.of(8, 0)));
        assertTrue("medicine is taken", patient.isMedicineTaken(med, LocalTime.of(8, 0)));
    }

    private static void testIsMedicineTaken() {
        Patient patient = new Patient("Test Patient");
        Medicine med = new Medicine("Calcium", "600mg");
        patient.addMedicine(med);
        patient.setReminder(med, LocalTime.of(12, 0));
        assertFalse("not taken initially", patient.isMedicineTaken(med, LocalTime.of(12, 0)));
    }

    private static void testDailyRemindersSortedByTime() {
        Patient patient = new Patient("Test Patient");
        Medicine morning = new Medicine("Med A", "1 pill");
        Medicine evening = new Medicine("Med B", "2 pills");
        patient.addMedicine(morning);
        patient.addMedicine(evening);
        patient.setReminder(evening, LocalTime.of(20, 0));
        patient.setReminder(morning, LocalTime.of(8, 0));
        assertEquals("first reminder is earliest",
                LocalTime.of(8, 0),
                patient.getDailyReminders(LocalDate.now()).get(0).getTime());
        assertEquals("second reminder is later",
                LocalTime.of(20, 0),
                patient.getDailyReminders(LocalDate.now()).get(1).getTime());
    }

    private static void testFindMedicineByName() {
        Patient patient = new Patient("Test Patient");
        patient.addMedicine(new Medicine("Metformin", "850mg"));
        assertNotNull("finds medicine case-insensitively", patient.findMedicineByName("metformin"));
        assertNull("returns null for unknown", patient.findMedicineByName("Unknown"));
    }

    private static void testDataStoreSaveAndLoad() {
        File dataFile = new File(DataStore.getDataFilePath());
        boolean existedBefore = dataFile.exists();

        try {
            Patient patient = new Patient("Persist Test");
            Medicine med = new Medicine("Lisinopril", "10mg", "Take daily");
            patient.addMedicine(med);
            patient.setReminder(med, LocalTime.of(7, 30));
            patient.markMedicineAsTaken(med, LocalTime.of(7, 30));

            DataStore.save(patient);
            Patient loaded = DataStore.load();

            assertNotNull("loaded patient not null", loaded);
            assertEquals("patient name restored", "Persist Test", loaded.getName());
            assertTrue("medicine restored", loaded.getMedicines().size() == 1);
            assertTrue("reminder restored", loaded.getReminders().size() == 1);
            assertTrue("taken status restored",
                    loaded.isMedicineTaken(loaded.findMedicineByName("Lisinopril"), LocalTime.of(7, 30)));
            pass("data store save and load");
        } catch (IOException e) {
            fail("data store IO: " + e.getMessage());
        } finally {
            if (!existedBefore && dataFile.exists()) {
                dataFile.delete();
            }
        }
    }

    private static void pass(String name) {
        passed++;
        System.out.println("[PASS] " + name);
    }

    private static void fail(String message) {
        failed++;
        System.out.println("[FAIL] " + message);
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            pass(name);
        } else {
            fail(name);
        }
    }

    private static void assertFalse(String name, boolean condition) {
        assertTrue(name, !condition);
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        if (expected == null && actual == null) {
            pass(name);
        } else if (expected != null && expected.equals(actual)) {
            pass(name);
        } else {
            fail(name + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void assertNotNull(String name, Object value) {
        assertTrue(name, value != null);
    }

    private static void assertNull(String name, Object value) {
        assertTrue(name, value == null);
    }
}
