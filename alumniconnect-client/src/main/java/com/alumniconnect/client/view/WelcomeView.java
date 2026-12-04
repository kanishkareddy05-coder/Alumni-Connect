package com.alumniconnect.client.view;

import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.controller.AuthController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class WelcomeView extends BorderPane {

    public WelcomeView(ScreenManager screenManager) {
        AuthController authController = new AuthController();

        // Left navy branding hero panel
        VBox hero = new VBox(20);
        hero.setPrefWidth(520);
        hero.setPadding(new Insets(54, 48, 54, 48));
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setStyle("-fx-background-color: linear-gradient(to bottom right, #0F2544, #1E3A8A);");

        Label badge = new Label("UNIVERSITY ALUMNI & STUDENT PLATFORM");
        badge.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-text-fill: #BFDBFE; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 12; -fx-background-radius: 16;");

        Label title = new Label("AlumniConnect");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 38px; -fx-font-weight: bold;");

        Label subtitle = new Label("Bridge the gap between ambitious students and accomplished alumni through mentorship, verified networking, career opportunities, and community discussions.");
        subtitle.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 15px; -fx-line-spacing: 4;");
        subtitle.setWrapText(true);

        VBox features = new VBox(12,
                featureRow("Verified Alumni Directory", "Filter mentors by company, graduation year, department, and skills."),
                featureRow("Career & Job Portal", "Discover curated internships and full-time roles shared directly by alumni."),
                featureRow("Direct Messaging & Forum", "Connect 1-on-1 with mentors and participate in structured career Q&A.")
        );
        features.setPadding(new Insets(12, 0, 0, 0));

        hero.getChildren().addAll(badge, title, subtitle, features);
        setLeft(hero);

        // Right action card
        VBox rightWrapper = new VBox();
        rightWrapper.setAlignment(Pos.CENTER);
        rightWrapper.setPadding(new Insets(40));
        rightWrapper.setStyle("-fx-background-color: #F3F6F9;");

        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setMaxWidth(420);
        card.setPadding(new Insets(36));

        Label welcomeTitle = new Label("Welcome to AlumniConnect");
        welcomeTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        Label welcomeDesc = new Label("Sign in to access your personalized student, alumni, or administrator workspace, or register a new academic account.");
        welcomeDesc.getStyleClass().add("muted-text");
        welcomeDesc.setWrapText(true);

        Button signInBtn = new Button("Sign In to Your Account");
        signInBtn.getStyleClass().add("primary-button");
        signInBtn.setMaxWidth(Double.MAX_VALUE);
        signInBtn.setStyle(signInBtn.getStyle() + "-fx-font-size: 14px; -fx-padding: 12 20;");
        signInBtn.setOnAction(e -> screenManager.showLogin());

        Button registerBtn = new Button("Create New Account");
        registerBtn.getStyleClass().add("accent-button");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setStyle(registerBtn.getStyle() + "-fx-font-size: 14px; -fx-padding: 12 20;");
        registerBtn.setOnAction(e -> screenManager.showRegister());

        Label serverStatus = new Label("Checking server connectivity...");
        serverStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");

        Button recheckBtn = new Button("Retry");
        recheckBtn.getStyleClass().add("secondary-button");
        recheckBtn.setVisible(false);

        HBox statusRow = new HBox(10, serverStatus, recheckBtn);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        Runnable pingServer = () -> {
            serverStatus.setText("Checking server connectivity...");
            serverStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            recheckBtn.setVisible(false);
            authController.checkServerHealth(up -> {
                if (up) {
                    serverStatus.setText("● Backend & MySQL Server Connected");
                    serverStatus.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
                } else {
                    serverStatus.setText("● Server Offline (Start alumniconnect-server on port 8080)");
                    serverStatus.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;");
                    recheckBtn.setVisible(true);
                }
            });
        };
        recheckBtn.setOnAction(e -> pingServer.run());
        pingServer.run();

        card.getChildren().addAll(welcomeTitle, welcomeDesc, signInBtn, registerBtn, statusRow);
        rightWrapper.getChildren().add(card);
        setCenter(rightWrapper);
    }

    private VBox featureRow(String heading, String desc) {
        Label h = new Label("✓  " + heading);
        h.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label d = new Label("    " + desc);
        d.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 12.5px;");
        d.setWrapText(true);
        return new VBox(2, h, d);
    }
}
