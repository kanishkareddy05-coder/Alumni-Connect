package com.alumniconnect.client.view;

import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.controller.AuthController;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.Year;

public class RegisterView extends StackPane {

    public RegisterView(ScreenManager screenManager) {
        setStyle("-fx-background-color: #F3F6F9;");
        AuthController authController = new AuthController();

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(560);
        card.setPadding(new Insets(30, 34, 30, 34));

        Label title = new Label("Create Your AlumniConnect Account");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        Label subtitle = new Label("Join as a Student or Alumni member. Alumni profiles are marked Pending until verified by an Administrator.");
        subtitle.getStyleClass().add("muted-text");
        subtitle.setWrapText(true);

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("e.g., Aarav Patel");

        TextField emailField = new TextField();
        emailField.setPromptText("e.g., aarav@university.edu");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Minimum 6 characters");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter password");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("STUDENT", "ALUMNI");
        roleCombo.getSelectionModel().selectFirst();
        roleCombo.setMaxWidth(Double.MAX_VALUE);

        TextField departmentField = new TextField();
        departmentField.setPromptText("e.g., Computer Science");

        Spinner<Integer> gradYearSpinner = new Spinner<>(1970, 2035, Year.now().getValue());
        gradYearSpinner.setEditable(true);
        gradYearSpinner.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        grid.add(new Label("Full Name *"), 0, 0);
        grid.add(fullNameField, 0, 1);
        grid.add(new Label("Email Address *"), 1, 0);
        grid.add(emailField, 1, 1);

        grid.add(new Label("Password *"), 0, 2);
        grid.add(passwordField, 0, 3);
        grid.add(new Label("Confirm Password *"), 1, 2);
        grid.add(confirmPasswordField, 1, 3);

        grid.add(new Label("Role *"), 0, 4);
        grid.add(roleCombo, 0, 5);
        grid.add(new Label("Department *"), 1, 4);
        grid.add(departmentField, 1, 5);

        grid.add(new Label("Graduation Year *"), 0, 6);
        grid.add(gradYearSpinner, 0, 7);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: 600;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(20, 20);
        spinner.setVisible(false);
        spinner.setManaged(false);

        Button submitBtn = new Button("Create Account");
        submitBtn.getStyleClass().add("accent-button");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        submitBtn.setOnAction(e -> {
            String fullName = fullNameField.getText() != null ? fullNameField.getText().trim() : "";
            String email = emailField.getText() != null ? emailField.getText().trim() : "";
            String pass = passwordField.getText() != null ? passwordField.getText() : "";
            String confirm = confirmPasswordField.getText() != null ? confirmPasswordField.getText() : "";
            String dept = departmentField.getText() != null ? departmentField.getText().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || pass.isEmpty() || dept.isEmpty()) {
                showError(errorLabel, "Please fill in all required fields.");
                return;
            }
            if (!pass.equals(confirm)) {
                showError(errorLabel, "Password and Confirm Password do not match.");
                return;
            }
            if (pass.length() < 6) {
                showError(errorLabel, "Password must be at least 6 characters.");
                return;
            }

            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            submitBtn.setDisable(true);
            spinner.setVisible(true);
            spinner.setManaged(true);

            int gradYear = gradYearSpinner.getValue();
            String role = roleCombo.getValue();

            authController.register(fullName, email, pass, confirm, role, dept, gradYear,
                    res -> {
                        if ("ALUMNI".equals(res.getRole())) {
                            AlertUtils.showInfo("Registration Successful",
                                    "Welcome, " + res.getFullName() + "! Your Alumni account is currently PENDING admin verification.");
                        }
                        screenManager.showDashboard();
                    },
                    err -> {
                        submitBtn.setDisable(false);
                        spinner.setVisible(false);
                        spinner.setManaged(false);
                        showError(errorLabel, AsyncRunner.extractMessage(err));
                    });
        });

        Hyperlink backLink = new Hyperlink("← Back to Welcome");
        backLink.setOnAction(e -> screenManager.showWelcome());

        Hyperlink loginLink = new Hyperlink("Already have an account? Sign In");
        loginLink.setOnAction(e -> screenManager.showLogin());

        Region linksSpacer = new Region();
        HBox.setHgrow(linksSpacer, Priority.ALWAYS);
        HBox linksRow = new HBox(12, backLink, linksSpacer, loginLink);
        linksRow.setAlignment(Pos.CENTER_LEFT);

        HBox actionRow = new HBox(10, submitBtn, spinner);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(title, subtitle, grid, errorLabel, actionRow, linksRow);

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(24));
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent;");
        getChildren().add(scroll);
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }
}
