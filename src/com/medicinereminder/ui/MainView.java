package com.medicinereminder.ui;

import com.medicinereminder.DataStore;
import com.medicinereminder.Medicine;
import com.medicinereminder.Patient;
import com.medicinereminder.Reminder;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class MainView {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final BorderPane root;
    private final Patient patient;
    private final ObservableList<Reminder> scheduleItems = FXCollections.observableArrayList();
    private final ObservableList<Medicine> medicineItems = FXCollections.observableArrayList();

    private Label statsLabel;
    private Label statusLabel;
    private TableView<Reminder> scheduleTable;
    private ComboBox<Medicine> medicineCombo;
    private Spinner<Integer> hourSpinner;
    private Spinner<Integer> minuteSpinner;

    public MainView(Patient patient) {
        this.patient = patient;
        this.root = buildLayout();
        refreshAll();
    }

    public BorderPane getRoot() {
        return root;
    }

    public static Patient loadOrCreatePatient() {
        try {
            Patient loaded = DataStore.load();
            if (loaded != null) {
                return loaded;
            }
        } catch (IOException e) {
            showError("Load failed", "Could not load saved data:\n" + e.getMessage());
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Welcome");
        dialog.setHeaderText("Medicine Reminder System");
        dialog.setContentText("Enter your name:");

        Optional<String> result = dialog.showAndWait();
        while (true) {
            if (!result.isPresent()) {
                System.exit(0);
            }
            String name = result.get().trim();
            if (!name.isEmpty()) {
                return new Patient(name);
            }
            dialog.setContentText("Name cannot be empty. Enter your name:");
            result = dialog.showAndWait();
        }
    }

    private BorderPane buildLayout() {
        BorderPane borderPane = new BorderPane();
        borderPane.setTop(buildHeader());
        borderPane.setLeft(buildSidebar());
        borderPane.setCenter(buildContent());
        borderPane.setBottom(buildStatusBar());
        return borderPane;
    }

    private VBox buildHeader() {
        Label title = new Label("Medicine Reminder System");
        title.getStyleClass().add("header-title");

        Label subtitle = new Label("Patient: " + patient.getName());
        subtitle.getStyleClass().add("header-subtitle");

        VBox header = new VBox(4, title, subtitle);
        header.getStyleClass().add("header-bar");
        return header;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(18);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(320);
        sidebar.setMinWidth(280);
        sidebar.getChildren().addAll(buildAddMedicinePanel(), buildSetReminderPanel(), buildMedicineListPanel());
        return sidebar;
    }

    private VBox buildAddMedicinePanel() {
        Label title = new Label("Add Medicine");
        title.getStyleClass().add("section-title");

        TextField nameField = styledField("e.g. Aspirin");
        TextField dosageField = styledField("e.g. 100mg");
        TextField instructionsField = styledField("e.g. Take with food");

        Button addButton = new Button("Add Medicine");
        addButton.getStyleClass().add("primary-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showWarning("Missing name", "Please enter a medicine name.");
                return;
            }
            Medicine medicine = new Medicine(name, dosageField.getText().trim(), instructionsField.getText().trim());
            patient.addMedicine(medicine);
            nameField.clear();
            dosageField.clear();
            instructionsField.clear();
            saveAndRefresh("Added " + medicine.getName());
        });

        VBox panel = new VBox(10,
                title,
                labeledField("Name", nameField),
                labeledField("Dosage", dosageField),
                labeledField("Instructions", instructionsField),
                addButton);
        panel.getStyleClass().add("card");
        return panel;
    }

    private VBox buildSetReminderPanel() {
        Label title = new Label("Set Reminder");
        title.getStyleClass().add("section-title");

        medicineCombo = new ComboBox<Medicine>();
        medicineCombo.getStyleClass().add("combo-box");
        medicineCombo.setPromptText("Select medicine");
        medicineCombo.setMaxWidth(Double.MAX_VALUE);
        medicineCombo.setCellFactory(listView -> medicineCell());
        medicineCombo.setButtonCell(medicineCell());

        hourSpinner = new Spinner<Integer>();
        hourSpinner.setPrefWidth(90);
        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 8));
        hourSpinner.setEditable(true);

        minuteSpinner = new Spinner<Integer>();
        minuteSpinner.setPrefWidth(90);
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0, 15));
        minuteSpinner.setEditable(true);

        Label colon = new Label(":");
        colon.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

        HBox timeBox = new HBox(8, hourSpinner, colon, minuteSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        Button setButton = new Button("Set Reminder");
        setButton.getStyleClass().add("primary-button");
        setButton.setMaxWidth(Double.MAX_VALUE);
        setButton.setOnAction(event -> setReminderFromForm());

        VBox panel = new VBox(10,
                title,
                labeledField("Medicine", medicineCombo),
                labeledField("Time", timeBox),
                setButton);
        panel.getStyleClass().add("card");
        return panel;
    }

    private VBox buildMedicineListPanel() {
        Label title = new Label("Your Medicines");
        title.getStyleClass().add("section-title");

        ListView<Medicine> listView = new ListView<Medicine>(medicineItems);
        listView.getStyleClass().add("list-view");
        listView.setPrefHeight(180);
        listView.setCellFactory(param -> new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine medicine, boolean empty) {
                super.updateItem(medicine, empty);
                if (empty || medicine == null) {
                    setText(null);
                } else {
                    setText(medicine.getName() + " (" + medicine.getDosage() + ")");
                }
            }
        });

        VBox panel = new VBox(10, title, listView);
        panel.getStyleClass().add("card");
        VBox.setVgrow(listView, Priority.ALWAYS);
        return panel;
    }

    private VBox buildContent() {
        Label dateLabel = new Label(LocalDate.now().format(DATE_FORMAT));
        dateLabel.getStyleClass().add("date-label");

        statsLabel = new Label();
        statsLabel.getStyleClass().add("stats-label");

        scheduleTable = buildScheduleTable();

        Button markTakenButton = new Button("Mark Selected as Taken");
        markTakenButton.getStyleClass().add("secondary-button");
        markTakenButton.setOnAction(event -> markSelectedAsTaken());

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(event -> refreshAll());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(10, markTakenButton, refreshButton, spacer);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(14, dateLabel, statsLabel, scheduleTable, actions);
        content.getStyleClass().add("content-area");
        VBox.setVgrow(scheduleTable, Priority.ALWAYS);
        return content;
    }

    private TableView<Reminder> buildScheduleTable() {
        TableView<Reminder> table = new TableView<Reminder>(scheduleItems);
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No reminders scheduled for today. Add a medicine and set a reminder."));

        TableColumn<Reminder, String> timeColumn = new TableColumn<Reminder, String>("Time");
        timeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getTime().format(TIME_FORMAT)));
        timeColumn.setPrefWidth(80);

        TableColumn<Reminder, String> medicineColumn = new TableColumn<Reminder, String>("Medicine");
        medicineColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getMedicine().getName()));

        TableColumn<Reminder, String> dosageColumn = new TableColumn<Reminder, String>("Dosage");
        dosageColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getMedicine().getDosage()));

        TableColumn<Reminder, String> statusColumn = new TableColumn<Reminder, String>("Status");
        statusColumn.setCellValueFactory(data -> {
            Reminder reminder = data.getValue();
            String status = resolveStatus(reminder);
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusColumn.setCellFactory(statusCellFactory());

        TableColumn<Reminder, String> instructionsColumn = new TableColumn<Reminder, String>("Instructions");
        instructionsColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getMedicine().getInstructions()));

        table.getColumns().add(timeColumn);
        table.getColumns().add(medicineColumn);
        table.getColumns().add(dosageColumn);
        table.getColumns().add(statusColumn);
        table.getColumns().add(instructionsColumn);
        return table;
    }

    private Callback<TableColumn<Reminder, String>, TableCell<Reminder, String>> statusCellFactory() {
        return column -> new TableCell<Reminder, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(status);
                if ("TAKEN".equals(status)) {
                    badge.getStyleClass().add("status-taken");
                } else if ("OVERDUE".equals(status)) {
                    badge.getStyleClass().add("status-overdue");
                } else {
                    badge.getStyleClass().add("status-pending");
                }
                setGraphic(badge);
                setText(null);
            }
        };
    }

    private HBox buildStatusBar() {
        statusLabel = new Label("Ready");
        statusLabel.getStyleClass().add("status-text");

        HBox statusBar = new HBox(statusLabel);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        return statusBar;
    }

    private VBox labeledField(String labelText, javafx.scene.Node control) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        VBox box = new VBox(6, label, control);
        return box;
    }

    private TextField styledField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("text-field");
        return field;
    }

    private ListCell<Medicine> medicineCell() {
        return new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine medicine, boolean empty) {
                super.updateItem(medicine, empty);
                if (empty || medicine == null) {
                    setText(null);
                } else {
                    setText(medicine.getName() + " (" + medicine.getDosage() + ")");
                }
            }
        };
    }

    private void setReminderFromForm() {
        Medicine medicine = medicineCombo.getValue();
        if (medicine == null) {
            showWarning("No medicine", "Please add and select a medicine first.");
            return;
        }

        LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
        patient.setReminder(medicine, time);
        saveAndRefresh("Reminder set for " + medicine.getName() + " at " + time.format(TIME_FORMAT));
    }

    private void markSelectedAsTaken() {
        Reminder selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Nothing selected", "Select a reminder from the schedule first.");
            return;
        }
        if (selected.isTaken()) {
            showInfo("Already taken", selected.getMedicine().getName() + " at "
                    + selected.getTime().format(TIME_FORMAT) + " is already marked as taken.");
            return;
        }

        patient.markMedicineAsTaken(selected.getMedicine(), selected.getTime());
        saveAndRefresh("Marked " + selected.getMedicine().getName() + " as taken");
    }

    private void refreshAll() {
        medicineItems.setAll(patient.getMedicines());
        scheduleItems.setAll(patient.getDailyReminders(LocalDate.now()));
        updateStats();
        if (statusLabel != null && (statusLabel.getText() == null || statusLabel.getText().equals("Ready"))) {
            statusLabel.setText("Data loaded for " + patient.getName());
        }
    }

    private void updateStats() {
        int taken = 0;
        int pending = 0;
        int overdue = 0;
        LocalTime now = LocalTime.now();

        for (Reminder reminder : scheduleItems) {
            if (reminder.isTaken()) {
                taken++;
            } else if (reminder.getTime().isBefore(now)) {
                overdue++;
            } else {
                pending++;
            }
        }

        statsLabel.setText(String.format(
                "Today: %d taken  |  %d pending  |  %d overdue  |  %d total",
                taken, pending, overdue, scheduleItems.size()));
    }

    private String resolveStatus(Reminder reminder) {
        if (reminder.isTaken()) {
            return "TAKEN";
        }
        if (reminder.getTime().isBefore(LocalTime.now())) {
            return "OVERDUE";
        }
        return "PENDING";
    }

    private void saveAndRefresh(String message) {
        try {
            DataStore.save(patient);
            refreshAll();
            scheduleTable.refresh();
            statusLabel.setText(message + "  •  Saved to " + DataStore.getDataFilePath());
        } catch (IOException e) {
            showError("Save failed", e.getMessage());
            statusLabel.setText("Save failed: " + e.getMessage());
        }
    }

    private static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
