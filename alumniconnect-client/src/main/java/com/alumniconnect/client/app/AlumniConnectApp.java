package com.alumniconnect.client.app;

import com.alumniconnect.client.util.AsyncRunner;
import javafx.application.Application;
import javafx.stage.Stage;

public class AlumniConnectApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        ScreenManager screenManager = new ScreenManager(primaryStage);
        screenManager.showWelcome();
        primaryStage.show();
    }

    @Override
    public void stop() {
        AsyncRunner.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
