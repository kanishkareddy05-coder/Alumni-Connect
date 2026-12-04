package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.model.ProfileDto;
import com.alumniconnect.client.service.ProfileApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ProfileView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(18);
    private final ProfileApiService profileApi = new ProfileApiService();

    public ProfileView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "PROFILE", "My Profile", content, true);
        load();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void load() {
        shell.setLoading(true);
        AsyncRunner.run(profileApi::getMyProfile, profile -> {
            shell.setLoading(false);
            render(profile);
        }, err -> {
            shell.setLoading(false);
            content.getChildren().setAll(new Label("Failed to load profile: " + AsyncRunner.extractMessage(err)));
        });
    }

    private void render(ProfileDto p) {
        content.getChildren().clear();

        // Top profile header card
        HBox headerCard = new HBox(18);
        headerCard.getStyleClass().add("card");
        headerCard.setAlignment(Pos.CENTER_LEFT);

        AvatarView avatar = new AvatarView(p.getFullName(), p.getProfilePictureUrl(), 76);

        Label nameLbl = new Label(p.getFullName());
        nameLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        Label emailLbl = new Label(p.getEmail() + " • " + p.getDepartment() + " • Class of " + p.getGraduationYear());
        emailLbl.getStyleClass().add("muted-text");

        HBox badges = new HBox(8, BadgeFactory.roleBadge(p.getRole()), BadgeFactory.statusBadge(p.getAccountStatus()));
        if ("ALUMNI".equals(p.getRole())) {
            badges.getChildren().add(BadgeFactory.verificationBadge(p.getAlumniVerificationStatus()));
        }

        ProgressBar progressBar = new ProgressBar(p.getCompletionPercentage() / 100.0);
        progressBar.setPrefWidth(220);
        Label compLbl = new Label("Profile Completion: " + p.getCompletionPercentage() + "%");
        compLbl.getStyleClass().add("muted-text");

        VBox infoCol = new VBox(5, nameLbl, emailLbl, badges, new HBox(10, progressBar, compLbl));

        Button uploadPhotoBtn = new Button("Update Profile Picture");
        uploadPhotoBtn.getStyleClass().add("secondary-button");
        uploadPhotoBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Profile Picture");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp"));
            File selected = chooser.showOpenDialog(screenManager.getStage());
            if (selected != null) {
                shell.setLoading(true);
                AsyncRunner.run(() -> profileApi.uploadProfilePicture(selected),
                        updated -> {
                            shell.setLoading(false);
                            AlertUtils.showInfo("Photo Updated", "Profile picture updated successfully.");
                            render(updated);
                        },
                        err -> {
                            shell.setLoading(false);
                            AlertUtils.showError("Upload Failed", AsyncRunner.extractMessage(err));
                        });
            }
        });

        VBox avatarCol = new VBox(8, avatar, uploadPhotoBtn);
        avatarCol.setAlignment(Pos.CENTER);

        headerCard.getChildren().addAll(avatarCol, infoCol);

        // Form card
        VBox formCard = new VBox(14);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("Edit Profile Information");
        formTitle.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        TextField fullNameField = field(p.getFullName(), "Full name");
        TextField deptField = field(p.getDepartment(), "Department");
        Spinner<Integer> gradYearSpinner = new Spinner<>(1970, 2035, p.getGraduationYear() != null ? p.getGraduationYear() : 2025);
        gradYearSpinner.setEditable(true);
        TextField institutionField = field(p.getInstitution(), "University / Institution");
        TextField locationField = field(p.getLocation(), "City, Country");
        TextField skillsField = field(p.getSkills(), "e.g., Java, Spring Boot, MySQL, React");
        TextArea bioArea = new TextArea(p.getBio() != null ? p.getBio() : "");
        bioArea.setPromptText("Write a short professional or academic biography...");
        bioArea.setPrefRowCount(3);

        grid.add(new Label("Full Name *"), 0, 0);
        grid.add(fullNameField, 0, 1);
        grid.add(new Label("Department *"), 1, 0);
        grid.add(deptField, 1, 1);

        grid.add(new Label("Graduation Year *"), 0, 2);
        grid.add(gradYearSpinner, 0, 3);
        grid.add(new Label("Institution"), 1, 2);
        grid.add(institutionField, 1, 3);

        grid.add(new Label("Location"), 0, 4);
        grid.add(locationField, 0, 5);
        grid.add(new Label("Skills (comma-separated)"), 1, 4);
        grid.add(skillsField, 1, 5);

        // Role-specific fields
        TextField academicYearField = field(p.getCurrentAcademicYear(), "e.g., 3rd Year");
        TextField courseField = field(p.getCourse(), "e.g., B.Tech Computer Science");
        TextField techInterestsField = field(p.getTechnicalInterests(), "e.g., Cloud, AI, Distributed Systems");
        TextField careerInterestsField = field(p.getCareerInterests(), "e.g., Software Engineering Internships");

        TextField companyField = field(p.getCurrentCompany(), "Current company");
        TextField designationField = field(p.getCurrentDesignation(), "Current job title");
        TextField industryField = field(p.getIndustry(), "e.g., FinTech, Cloud Computing");
        TextField linkedinField = field(p.getLinkedinUrl(), "https://www.linkedin.com/in/...");
        TextArea prevEmpArea = new TextArea(p.getPreviousEmployment() != null ? p.getPreviousEmployment() : "");
        prevEmpArea.setPrefRowCount(2);
        TextArea profExpArea = new TextArea(p.getProfessionalExperience() != null ? p.getProfessionalExperience() : "");
        profExpArea.setPrefRowCount(2);
        CheckBox mentorshipCheck = new CheckBox("Available to mentor students & junior alumni");
        mentorshipCheck.setSelected(p.isAvailableForMentorship());
        TextField mentorshipTopicsField = field(p.getMentorshipTopics(), "e.g., Resume reviews, System Design");

        if ("STUDENT".equals(p.getRole())) {
            grid.add(new Label("Current Academic Year"), 0, 6);
            grid.add(academicYearField, 0, 7);
            grid.add(new Label("Course / Program"), 1, 6);
            grid.add(courseField, 1, 7);
            grid.add(new Label("Technical Interests"), 0, 8);
            grid.add(techInterestsField, 0, 9);
            grid.add(new Label("Career Interests"), 1, 8);
            grid.add(careerInterestsField, 1, 9);
        } else if ("ALUMNI".equals(p.getRole())) {
            grid.add(new Label("Current Company"), 0, 6);
            grid.add(companyField, 0, 7);
            grid.add(new Label("Current Designation"), 1, 6);
            grid.add(designationField, 1, 7);
            grid.add(new Label("Industry"), 0, 8);
            grid.add(industryField, 0, 9);
            grid.add(new Label("LinkedIn Profile URL"), 1, 8);
            grid.add(linkedinField, 1, 9);
        }

        Button saveBtn = new Button("Save Profile Changes");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            if (fullNameField.getText().isBlank() || deptField.getText().isBlank()) {
                AlertUtils.showError("Validation Error", "Full Name and Department are required.");
                return;
            }
            Map<String, Object> payload = new HashMap<>();
            payload.put("fullName", fullNameField.getText().trim());
            payload.put("department", deptField.getText().trim());
            payload.put("graduationYear", gradYearSpinner.getValue());
            payload.put("institution", institutionField.getText().trim());
            payload.put("location", locationField.getText().trim());
            payload.put("skills", skillsField.getText().trim());
            payload.put("bio", bioArea.getText().trim());

            if ("STUDENT".equals(p.getRole())) {
                payload.put("currentAcademicYear", academicYearField.getText().trim());
                payload.put("course", courseField.getText().trim());
                payload.put("technicalInterests", techInterestsField.getText().trim());
                payload.put("careerInterests", careerInterestsField.getText().trim());
            } else if ("ALUMNI".equals(p.getRole())) {
                payload.put("currentCompany", companyField.getText().trim());
                payload.put("currentDesignation", designationField.getText().trim());
                payload.put("industry", industryField.getText().trim());
                payload.put("linkedinUrl", linkedinField.getText().trim());
                payload.put("previousEmployment", prevEmpArea.getText().trim());
                payload.put("professionalExperience", profExpArea.getText().trim());
                payload.put("availableForMentorship", mentorshipCheck.isSelected());
                payload.put("mentorshipTopics", mentorshipTopicsField.getText().trim());
            }

            shell.setLoading(true);
            saveBtn.setDisable(true);
            AsyncRunner.run(() -> profileApi.updateMyProfile(payload),
                    updated -> {
                        shell.setLoading(false);
                        saveBtn.setDisable(false);
                        AlertUtils.showInfo("Profile Saved", "Your profile has been updated in MySQL.");
                        render(updated);
                    },
                    err -> {
                        shell.setLoading(false);
                        saveBtn.setDisable(false);
                        AlertUtils.showError("Save Failed", AsyncRunner.extractMessage(err));
                    });
        });

        formCard.getChildren().addAll(formTitle, grid, new Label("Short Biography"), bioArea);
        if ("ALUMNI".equals(p.getRole())) {
            formCard.getChildren().addAll(
                    new Label("Previous Employment"), prevEmpArea,
                    new Label("Professional Experience Summary"), profExpArea,
                    mentorshipCheck,
                    new Label("Mentorship Topics"), mentorshipTopicsField
            );
        }
        formCard.getChildren().add(saveBtn);

        content.getChildren().addAll(headerCard, formCard);
    }

    private TextField field(String value, String prompt) {
        TextField tf = new TextField(value != null ? value : "");
        tf.setPromptText(prompt);
        tf.setPrefWidth(260);
        return tf;
    }
}
