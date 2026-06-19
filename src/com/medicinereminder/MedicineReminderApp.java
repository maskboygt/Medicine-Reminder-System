package com.medicinereminder;

import com.medicinereminder.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class MedicineReminderApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainView mainView = new MainView(MainView.loadOrCreatePatient());

        Scene scene = new Scene(mainView.getRoot(), 1100, 720);
        scene.getStylesheets().add(
                MedicineReminderApp.class.getResource("/styles/app.css").toExternalForm());

        primaryStage.setTitle("Medicine Reminder System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--console".equals(args[0])) {
            new ConsoleUI().start();
        } else {
            launch(args);
        }
    }
}
