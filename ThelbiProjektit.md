# Medicine Reminder System

A Java desktop application to help patients manage daily medication schedules — with a **JavaFX GUI**, green-and-white theme, file persistence, and unit tests.

## Features

- **JavaFX desktop UI** — modern window with forms, schedule table, and status badges
- **Green & white design** — styled header, cards, buttons, and table
- **Console UI fallback** — run with `--console` for the text menu
- **Add medicines** — name, dosage, and instructions
- **Set reminder times** — hour/minute pickers for today's schedule
- **Daily schedule table** — TAKEN / PENDING / OVERDUE status
- **Mark as taken** — select a row and click the button
- **File persistence** — auto-saves to `data/patient.dat`
- **Unit tests** — no external test libraries required

## Screenshots (layout)

```
┌─────────────────────────────────────────────────────────────┐
│  Medicine Reminder System          (green header bar)       │
│  Patient: Jane Doe                                          │
├──────────────┬──────────────────────────────────────────────┤
│ Add Medicine │  Friday, June 19, 2026                        │
│ Set Reminder │  Today: 2 taken | 1 pending | 1 overdue      │
│ Your Meds    │  ┌─────────────────────────────────────────┐ │
│  (sidebar)   │  │ Time │ Medicine │ Dosage │ Status       │ │
│              │  └─────────────────────────────────────────┘ │
└──────────────┴──────────────────────────────────────────────┘
```

## Project Structure

```
medicine-reminder-system/
├── pom.xml
├── run-gui.bat
├── data/                              (created at runtime)
├── src/
│   ├── resources/styles/app.css       — green/white theme
│   └── com/medicinereminder/
│       ├── ui/MainView.java           — JavaFX interface
│       ├── Medicine.java
│       ├── Reminder.java
│       ├── Patient.java
│       ├── DataStore.java
│       ├── ConsoleUI.java
│       ├── ConsoleColors.java
│       ├── MedicineReminderApp.java
│       └── PatientTestRunner.java
└── README.md
```

## Requirements

- **JDK 21+** with JavaFX (handled by Maven)
- **Maven** (bundled with IntelliJ IDEA, or install separately)

## Run the GUI

### Option 1 — Double-click (Windows)

```
run-gui.bat
```

### Option 2 — Maven command

```powershell
cd C:\Users\euron\medicine-reminder-system
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\plugins\maven\lib\maven3\bin\mvn.cmd" javafx:run
```

### Option 3 — IntelliJ IDEA

1. Open the project folder
2. Import as Maven project
3. Run `MedicineReminderApp`

## Run the console UI

```powershell
mvn -q compile exec:java -Dexec.mainClass="com.medicinereminder.MedicineReminderApp" -Dexec.args="--console"
```

Or after compiling:

```powershell
mvn -q javafx:run -Djavafx.args="--console"
```

## Run tests

```powershell
mvn -q compile
mvn -q exec:java -Dexec.mainClass="com.medicinereminder.PatientTestRunner"
```

## GUI usage

| Area | Action |
|------|--------|
| **Add Medicine** (left) | Fill in name, dosage, instructions → Add Medicine |
| **Set Reminder** (left) | Pick medicine + time → Set Reminder |
| **Schedule** (center) | View today's doses with color-coded status |
| **Mark Selected as Taken** | Select a row, then click the button |
| **Status bar** (bottom) | Shows save confirmations and file path |

Status badges:
- **TAKEN** — green
- **PENDING** — yellow
- **OVERDUE** — red (time passed, not yet taken)

Data saves automatically after every change.
