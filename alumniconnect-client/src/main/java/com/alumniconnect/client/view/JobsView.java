package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ReportDialog;
import com.alumniconnect.client.model.JobApplicationDto;
import com.alumniconnect.client.model.JobPostingDto;
import com.alumniconnect.client.service.JobApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JobsView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(14);
    private final VBox jobsListBox = new VBox(12);
    private final VBox myAppsBox = new VBox(12);
    private final JobApiService jobApi = new JobApiService();

    private final TextField titleFilter = new TextField();
    private final TextField companyFilter = new TextField();
    private final TextField locationFilter = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();

    public JobsView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "JOBS", "Job & Internship Opportunities", content, true);
        buildLayout();
        searchJobs();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildLayout() {
        String role = AppSession.getInstance().getRole();
        boolean canPost = "ALUMNI".equals(role) || "ADMIN".equals(role);

        VBox filterCard = new VBox(10);
        filterCard.getStyleClass().add("card");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label heading = new Label("Explore Career Opportunities");
        heading.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topRow.getChildren().addAll(heading, spacer);

        if (canPost) {
            Button postBtn = new Button("+ Publish Job Opportunity");
            postBtn.getStyleClass().add("accent-button");
            postBtn.setOnAction(e -> openJobEditorModal(null));
            topRow.getChildren().add(postBtn);
        }

        titleFilter.setPromptText("Job title...");
        companyFilter.setPromptText("Company...");
        locationFilter.setPromptText("Location...");
        statusFilter.getItems().addAll("ALL", "ACTIVE", "CLOSED", "EXPIRED");
        statusFilter.getSelectionModel().select("ALL");

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("primary-button");
        searchBtn.setOnAction(e -> searchJobs());

        Button resetBtn = new Button("Reset");
        resetBtn.getStyleClass().add("secondary-button");
        resetBtn.setOnAction(e -> {
            titleFilter.clear();
            companyFilter.clear();
            locationFilter.clear();
            statusFilter.getSelectionModel().select("ALL");
            searchJobs();
        });

        HBox filterRow = new HBox(10, titleFilter, companyFilter, locationFilter, statusFilter, searchBtn, resetBtn);
        HBox.setHgrow(titleFilter, Priority.ALWAYS);
        HBox.setHgrow(companyFilter, Priority.ALWAYS);
        HBox.setHgrow(locationFilter, Priority.ALWAYS);

        filterCard.getChildren().addAll(topRow, filterRow);

        if ("STUDENT".equals(role)) {
            TabPane tabs = new TabPane();
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            VBox browseTabContent = new VBox(12, filterCard, jobsListBox);
            browseTabContent.setPadding(new Insets(10, 0, 0, 0));
            myAppsBox.setPadding(new Insets(12, 0, 0, 0));

            Tab browseTab = new Tab("Browse Jobs", browseTabContent);
            Tab appsTab = new Tab("My Applications", myAppsBox);
            appsTab.setOnSelectionChanged(e -> {
                if (appsTab.isSelected()) loadMyApplications();
            });
            tabs.getTabs().addAll(browseTab, appsTab);
            content.getChildren().add(tabs);
        } else {
            content.getChildren().addAll(filterCard, jobsListBox);
        }
    }

    private void searchJobs() {
        shell.setLoading(true);
        AsyncRunner.run(() -> jobApi.searchJobs(
                        titleFilter.getText(), companyFilter.getText(), locationFilter.getText(), statusFilter.getValue()),
                this::renderJobs,
                err -> {
                    shell.setLoading(false);
                    AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                });
    }

    private void loadMyApplications() {
        shell.setLoading(true);
        AsyncRunner.run(jobApi::getMyApplications, apps -> {
            shell.setLoading(false);
            myAppsBox.getChildren().clear();
            if (apps.isEmpty()) {
                Label empty = new Label("You haven't expressed interest in any job postings yet.");
                empty.getStyleClass().add("muted-text");
                myAppsBox.getChildren().add(empty);
                return;
            }
            for (JobApplicationDto a : apps) {
                VBox card = new VBox(4);
                card.getStyleClass().add("card");
                Label t = new Label(a.getJobTitle() + " @ " + a.getCompanyName());
                t.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F2544;");
                Label m = new Label("Applied " + AlertUtils.formatDateTime(a.getCreatedAt()) + " • Status: " + a.getStatus());
                m.getStyleClass().add("muted-text");
                card.getChildren().addAll(t, m);
                if (a.getCoverNote() != null && !a.getCoverNote().isBlank()) {
                    Label note = new Label("Note: " + a.getCoverNote());
                    note.setWrapText(true);
                    card.getChildren().add(note);
                }
                myAppsBox.getChildren().add(card);
            }
        }, err -> shell.setLoading(false));
    }

    private void renderJobs(List<JobPostingDto> jobs) {
        shell.setLoading(false);
        jobsListBox.getChildren().clear();
        if (jobs.isEmpty()) {
            Label empty = new Label("No job opportunities found matching your criteria.");
            empty.getStyleClass().add("muted-text");
            jobsListBox.getChildren().add(empty);
            return;
        }
        for (JobPostingDto j : jobs) {
            jobsListBox.getChildren().add(buildJobCard(j));
        }
    }

    private VBox buildJobCard(JobPostingDto j) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label(j.getJobTitle());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");

        Label companyLoc = new Label(j.getCompanyName() + " • " + j.getLocation() + " • " + j.getEmploymentType());
        companyLoc.setStyle("-fx-font-weight: 600; -fx-text-fill: #334155;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, new VBox(2, title, companyLoc), spacer, BadgeFactory.statusBadge(j.getStatus()));
        header.setAlignment(Pos.TOP_LEFT);

        Label desc = new Label(j.getJobDescription());
        desc.setWrapText(true);

        String metaStr = "Posted by " + j.getPostedByName()
                + (j.getRequiredSkills() != null ? "  |  Skills: " + j.getRequiredSkills() : "")
                + (j.getApplicationDeadline() != null ? "  |  Deadline: " + j.getApplicationDeadline() : "")
                + (j.getContactInfo() != null ? "  |  Contact: " + j.getContactInfo() : "")
                + "  |  Applicants: " + j.getApplicationCount();
        Label meta = new Label(metaStr);
        meta.getStyleClass().add("muted-text");
        meta.setWrapText(true);

        HBox actions = new HBox(8);
        String role = AppSession.getInstance().getRole();
        Long uid = AppSession.getInstance().getUserId();
        boolean isOwnerOrAdmin = uid.equals(j.getPostedById()) || "ADMIN".equals(role);

        if ("STUDENT".equals(role)) {
            Button applyBtn = new Button(j.isAlreadyApplied() ? "Interest Submitted ✓" : "Express Interest / Apply");
            applyBtn.getStyleClass().add(j.isAlreadyApplied() ? "secondary-button" : "accent-button");
            applyBtn.setDisable(j.isAlreadyApplied() || !"ACTIVE".equals(j.getStatus()));
            applyBtn.setOnAction(e -> openApplyModal(j));
            actions.getChildren().add(applyBtn);
        }

        if (isOwnerOrAdmin) {
            Button appsBtn = new Button("View Applicants (" + j.getApplicationCount() + ")");
            appsBtn.getStyleClass().add("secondary-button");
            appsBtn.setOnAction(e -> openApplicantsModal(j));

            Button editBtn = new Button("Edit");
            editBtn.getStyleClass().add("secondary-button");
            editBtn.setOnAction(e -> openJobEditorModal(j));

            Button delBtn = new Button("Delete");
            delBtn.getStyleClass().add("danger-button");
            delBtn.setOnAction(e -> {
                if (AlertUtils.confirm("Delete Job Posting", "Delete '" + j.getJobTitle() + "'?")) {
                    AsyncRunner.run(() -> {
                        jobApi.deleteJob(j.getId());
                        return null;
                    }, v -> searchJobs(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                }
            });
            actions.getChildren().addAll(appsBtn, editBtn, delBtn);
        }

        Button reportBtn = new Button("Report");
        reportBtn.getStyleClass().add("secondary-button");
        reportBtn.setOnAction(e -> ReportDialog.show("JOB_POSTING", j.getId(), "job posting: " + j.getJobTitle()));
        actions.getChildren().add(reportBtn);

        card.getChildren().addAll(header, desc, meta, actions);
        return card;
    }

    private void openJobEditorModal(JobPostingDto existing) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(existing == null ? "Publish Job Opportunity" : "Edit Job Opportunity");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        TextField titleF = new TextField(existing != null ? existing.getJobTitle() : "");
        TextField companyF = new TextField(existing != null ? existing.getCompanyName() : "");
        TextField locF = new TextField(existing != null ? existing.getLocation() : "");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("FULL_TIME", "INTERNSHIP", "PART_TIME", "CONTRACT", "REMOTE");
        typeBox.setValue(existing != null ? existing.getEmploymentType() : "FULL_TIME");

        TextField skillsF = new TextField(existing != null && existing.getRequiredSkills() != null ? existing.getRequiredSkills() : "");
        DatePicker deadlinePicker = new DatePicker(existing != null && existing.getApplicationDeadline() != null
                ? existing.getApplicationDeadline() : LocalDate.now().plusDays(30));
        TextField contactF = new TextField(existing != null && existing.getContactInfo() != null ? existing.getContactInfo() : AppSession.getInstance().getEmail());

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("ACTIVE", "CLOSED", "EXPIRED");
        statusBox.setValue(existing != null ? existing.getStatus() : "ACTIVE");

        TextArea descArea = new TextArea(existing != null ? existing.getJobDescription() : "");
        descArea.setPrefRowCount(4);

        grid.add(new Label("Job Title *"), 0, 0);
        grid.add(titleF, 0, 1);
        grid.add(new Label("Company Name *"), 1, 0);
        grid.add(companyF, 1, 1);

        grid.add(new Label("Location *"), 0, 2);
        grid.add(locF, 0, 3);
        grid.add(new Label("Employment Type *"), 1, 2);
        grid.add(typeBox, 1, 3);

        grid.add(new Label("Required Skills"), 0, 4);
        grid.add(skillsF, 0, 5);
        grid.add(new Label("Application Deadline"), 1, 4);
        grid.add(deadlinePicker, 1, 5);

        grid.add(new Label("Contact Info"), 0, 6);
        grid.add(contactF, 0, 7);
        grid.add(new Label("Status"), 1, 6);
        grid.add(statusBox, 1, 7);

        Button saveBtn = new Button(existing == null ? "Publish Job" : "Save Changes");
        saveBtn.getStyleClass().add("accent-button");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> stage.close());

        saveBtn.setOnAction(e -> {
            if (titleF.getText().isBlank() || companyF.getText().isBlank() || locF.getText().isBlank() || descArea.getText().isBlank()) {
                AlertUtils.showError("Validation", "Title, company, location, and description are required.");
                return;
            }
            Map<String, Object> payload = new HashMap<>();
            payload.put("jobTitle", titleF.getText().trim());
            payload.put("companyName", companyF.getText().trim());
            payload.put("location", locF.getText().trim());
            payload.put("employmentType", typeBox.getValue());
            payload.put("requiredSkills", skillsF.getText().trim());
            payload.put("applicationDeadline", deadlinePicker.getValue() != null ? deadlinePicker.getValue().toString() : null);
            payload.put("contactInfo", contactF.getText().trim());
            payload.put("status", statusBox.getValue());
            payload.put("jobDescription", descArea.getText().trim());

            saveBtn.setDisable(true);
            AsyncRunner.run(() -> existing == null ? jobApi.createJob(payload) : jobApi.updateJob(existing.getId(), payload),
                    res -> {
                        stage.close();
                        searchJobs();
                    },
                    err -> {
                        saveBtn.setDisable(false);
                        AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                    });
        });

        VBox root = new VBox(12, grid, new Label("Job Description *"), descArea, new HBox(10, cancelBtn, saveBtn));
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 560, 520);
        if (getClass().getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/styles/alumniconnect.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.showAndWait();
    }

    private void openApplyModal(JobPostingDto job) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Express Interest — " + job.getJobTitle());

        TextField portfolioField = new TextField();
        portfolioField.setPromptText("Resume / GitHub / LinkedIn URL (optional)");

        TextArea noteArea = new TextArea();
        noteArea.setPromptText("Introduce yourself and highlight relevant skills...");
        noteArea.setPrefRowCount(4);

        Button submitBtn = new Button("Submit Expression of Interest");
        submitBtn.getStyleClass().add("accent-button");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> stage.close());

        submitBtn.setOnAction(e -> {
            submitBtn.setDisable(true);
            AsyncRunner.run(() -> jobApi.applyToJob(job.getId(), noteArea.getText().trim(), portfolioField.getText().trim()),
                    res -> {
                        stage.close();
                        AlertUtils.showInfo("Submitted", "Your interest has been shared with " + job.getPostedByName());
                        searchJobs();
                    },
                    err -> {
                        submitBtn.setDisable(false);
                        AlertUtils.showError("Submission Failed", AsyncRunner.extractMessage(err));
                    });
        });

        VBox root = new VBox(12,
                new Label("Applying for: " + job.getJobTitle() + " at " + job.getCompanyName()),
                new Label("Resume / Portfolio URL"), portfolioField,
                new Label("Cover Note"), noteArea,
                new HBox(10, cancelBtn, submitBtn));
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 460, 340);
        if (getClass().getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/styles/alumniconnect.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.showAndWait();
    }

    private void openApplicantsModal(JobPostingDto job) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Applicants — " + job.getJobTitle());

        VBox list = new VBox(10);
        list.setPadding(new Insets(18));
        list.getChildren().add(new Label("Loading applicants..."));

        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        Scene scene = new Scene(sp, 520, 440);
        if (getClass().getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/styles/alumniconnect.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.show();

        AsyncRunner.run(() -> jobApi.getApplicationsForJob(job.getId()), apps -> {
            list.getChildren().clear();
            if (apps.isEmpty()) {
                list.getChildren().add(new Label("No students have expressed interest yet."));
                return;
            }
            for (JobApplicationDto a : apps) {
                VBox card = new VBox(4);
                card.getStyleClass().add("card");
                Label name = new Label(a.getApplicantName() + " (" + a.getApplicantEmail() + ")");
                name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
                Label dept = new Label(a.getApplicantDepartment() + " • Class of " + a.getApplicantGraduationYear());
                dept.getStyleClass().add("muted-text");
                card.getChildren().addAll(name, dept);
                if (a.getResumeOrPortfolioUrl() != null && !a.getResumeOrPortfolioUrl().isBlank()) {
                    card.getChildren().add(new Label("Link: " + a.getResumeOrPortfolioUrl()));
                }
                if (a.getCoverNote() != null && !a.getCoverNote().isBlank()) {
                    Label note = new Label(a.getCoverNote());
                    note.setWrapText(true);
                    card.getChildren().add(note);
                }
                Button msgBtn = new Button("Message Applicant");
                msgBtn.getStyleClass().add("secondary-button");
                msgBtn.setOnAction(e -> {
                    stage.close();
                    screenManager.showMessaging(a.getApplicantId());
                });
                card.getChildren().add(msgBtn);
                list.getChildren().add(card);
            }
        }, err -> list.getChildren().setAll(new Label("Error: " + AsyncRunner.extractMessage(err))));
    }
}
