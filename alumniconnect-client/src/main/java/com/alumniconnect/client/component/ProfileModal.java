package com.alumniconnect.client.component;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.model.ProfileDto;
import com.alumniconnect.client.service.NetworkingApiService;
import com.alumniconnect.client.service.ProfileApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class ProfileModal {

    private ProfileModal() {}

    public static void show(Long userId, ScreenManager screenManager) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Member Profile");

        VBox content = new VBox(14);
        content.setPadding(new Insets(22));
        content.setStyle("-fx-background-color: #F8FAFC;");
        Label loading = new Label("Loading profile...");
        content.getChildren().add(loading);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        Scene scene = new Scene(scroll, 540, 560);
        if (ProfileModal.class.getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(ProfileModal.class.getResource("/styles/alumniconnect.css").toExternalForm());
        }
        dialog.setScene(scene);
        dialog.show();

        ProfileApiService profileService = new ProfileApiService();
        NetworkingApiService networkingService = new NetworkingApiService();

        AsyncRunner.run(() -> profileService.getUserProfile(userId), profile -> {
            content.getChildren().clear();
            renderProfile(content, profile, dialog, screenManager, networkingService);
        }, err -> {
            content.getChildren().setAll(new Label("Failed to load profile: " + AsyncRunner.extractMessage(err)));
        });
    }

    private static void renderProfile(VBox root, ProfileDto p, Stage dialog,
                                      ScreenManager screenManager, NetworkingApiService networkingService) {
        AvatarView avatar = new AvatarView(p.getFullName(), p.getProfilePictureUrl(), 64);

        Label name = new Label(p.getFullName());
        name.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        HBox badges = new HBox(8, BadgeFactory.roleBadge(p.getRole()));
        if ("ALUMNI".equals(p.getRole())) {
            badges.getChildren().add(BadgeFactory.verificationBadge(p.getAlumniVerificationStatus()));
        }

        Label meta = new Label(p.getDepartment() + " • Class of " + p.getGraduationYear()
                + (p.getLocation() != null ? " • " + p.getLocation() : ""));
        meta.getStyleClass().add("muted-text");

        VBox headerText = new VBox(4, name, badges, meta);
        HBox header = new HBox(14, avatar, headerText);
        header.setAlignment(Pos.CENTER_LEFT);
        root.getChildren().addAll(header, new Separator());

        addField(root, "Email", p.getEmail());
        addField(root, "Institution", p.getInstitution());
        addField(root, "Biography", p.getBio());
        addField(root, "Skills", p.getSkills());

        if ("ALUMNI".equals(p.getRole())) {
            addField(root, "Current Role", joinNonBlank(p.getCurrentDesignation(), p.getCurrentCompany(), " at "));
            addField(root, "Industry", p.getIndustry());
            addField(root, "Previous Employment", p.getPreviousEmployment());
            addField(root, "Professional Experience", p.getProfessionalExperience());
            addField(root, "LinkedIn", p.getLinkedinUrl());
            if (p.isAvailableForMentorship()) {
                addField(root, "Mentorship", "Available for mentorship"
                        + (p.getMentorshipTopics() != null ? " (" + p.getMentorshipTopics() + ")" : ""));
            }
        } else if ("STUDENT".equals(p.getRole())) {
            addField(root, "Course & Year", joinNonBlank(p.getCourse(), p.getCurrentAcademicYear(), " • "));
            addField(root, "Technical Interests", p.getTechnicalInterests());
            addField(root, "Career Interests", p.getCareerInterests());
        }

        if (!p.getUserId().equals(AppSession.getInstance().getUserId())) {
            HBox actions = new HBox(10);
            Button connectBtn = new Button("Send Connection Request");
            connectBtn.getStyleClass().add("primary-button");
            connectBtn.setOnAction(e -> {
                connectBtn.setDisable(true);
                AsyncRunner.run(() -> networkingService.sendRequest(p.getUserId(),
                                "Hi " + p.getFullName() + ", I'd like to connect on AlumniConnect!"),
                        req -> AlertUtils.showInfo("Request Sent", "Connection request sent to " + p.getFullName()),
                        err -> {
                            connectBtn.setDisable(false);
                            AlertUtils.showError("Connection Request", AsyncRunner.extractMessage(err));
                        });
            });

            Button msgBtn = new Button("Send Message");
            msgBtn.getStyleClass().add("accent-button");
            msgBtn.setOnAction(e -> {
                dialog.close();
                screenManager.showMessaging(p.getUserId());
            });

            actions.getChildren().addAll(connectBtn, msgBtn);
            root.getChildren().addAll(new Separator(), actions);
        }
    }

    private static void addField(VBox root, String label, String value) {
        if (value == null || value.isBlank()) return;
        Label k = new Label(label);
        k.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 12px;");
        Label v = new Label(value);
        v.setWrapText(true);
        v.setStyle("-fx-text-fill: #1E293B;");
        VBox box = new VBox(2, k, v);
        box.getStyleClass().add("card");
        root.getChildren().add(box);
    }

    private static String joinNonBlank(String a, String b, String sep) {
        if (a != null && !a.isBlank() && b != null && !b.isBlank()) return a + sep + b;
        if (a != null && !a.isBlank()) return a;
        return b;
    }
}
