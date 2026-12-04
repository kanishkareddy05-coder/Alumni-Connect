package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.controller.AuthController;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView extends StackPane {

    public LoginView(ScreenManager screenManager) {
        setStyle("-fx-background-color: #F3F6F9;");
        AuthController authController = new AuthController();

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(430);
        card.setMaxHeight(520);
        card.setPadding(new Insets(34));

        Label title = new Label("Sign In to AlumniConnect");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        Label subtitle = new Label("Enter your university email and password.");
        subtitle.getStyleClass().add("muted-text");

        TextField emailField = new TextField();
        emailField.setPromptText("name@university.edu");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        TextField serverUrlField = new TextField(AppSession.getInstance().getBaseUrl());
        serverUrlField.setPromptText("http://localhost:8080");

        TitledPane serverPane = new TitledPane("Server Connection Settings", serverUrlField);
        serverPane.setExpanded(false);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: 600;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(20, 20);
        spinner.setVisible(false);
        spinner.setManaged(false);

        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("primary-button");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable doLogin = () -> {
            String email = emailField.getText() != null ? emailField.getText().trim() : "";
            String pass = passwordField.getText() != null ? passwordField.getText() : "";
            if (email.isEmpty() || pass.isEmpty()) {
                errorLabel.setText("Email and password are required.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                return;
            }
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            loginBtn.setDisable(true);
            spinner.setVisible(true);
            spinner.setManaged(true);

            authController.login(serverUrlField.getText(), email, pass,
                    res -> screenManager.showDashboard(),
                    err -> {
                        loginBtn.setDisable(false);
                        spinner.setVisible(false);
                        spinner.setManaged(false);
                        errorLabel.setText(AsyncRunner.extractMessage(err));
                        errorLabel.setVisible(true);
                        errorLabel.setManaged(true);
                    });
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passwordField.setOnAction(e -> doLogin.run());

        Hyperlink registerLink = new Hyperlink("New here? Create an account");
        registerLink.setOnAction(e -> screenManager.showRegister());

        Hyperlink backLink = new Hyperlink("← Back to Welcome");
        backLink.setOnAction(e -> screenManager.showWelcome());

        Region linksSpacer = new Region();
        HBox.setHgrow(linksSpacer, Priority.ALWAYS);
        HBox linksRow = new HBox(12, backLink, linksSpacer, registerLink);
        linksRow.setAlignment(Pos.CENTER_LEFT);

        HBox actionRow = new HBox(10, loginBtn, spinner);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                title, subtitle,
                new Label("Email Address"), emailField,
                new Label("Password"), passwordField,
                serverPane,
                errorLabel,
                actionRow,
                linksRow
        );

        setPadding(new Insets(30));
        getChildren().add(card);
    }
}
