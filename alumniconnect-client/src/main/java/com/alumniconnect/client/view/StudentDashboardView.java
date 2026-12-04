package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.component.StatCard;
import com.alumniconnect.client.model.JobPostingDto;
import com.alumniconnect.client.model.PostDto;
import com.alumniconnect.client.model.StudentDashboardDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.DashboardApiService;
import com.alumniconnect.client.service.NetworkingApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;

public class StudentDashboardView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(18);
    private final DashboardApiService dashboardApi = new DashboardApiService();
    private final NetworkingApiService networkingApi = new NetworkingApiService();

    public StudentDashboardView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "DASHBOARD", "Student Dashboard", content, true);
        load();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void load() {
        shell.setLoading(true);
        AsyncRunner.run(dashboardApi::getStudentDashboard, data -> {
            shell.setLoading(false);
            render(data);
        }, err -> {
            shell.setLoading(false);
            content.getChildren().setAll(new Label("Failed to load dashboard: " + AsyncRunner.extractMessage(err)));
        });
    }

    private void render(StudentDashboardDto data) {
        content.getChildren().clear();

        // Welcome & profile completion banner
        HBox welcomeCard = new HBox(18);
        welcomeCard.getStyleClass().add("card");
        welcomeCard.setAlignment(Pos.CENTER_LEFT);
        welcomeCard.setStyle("-fx-background-color: linear-gradient(to right, #0F2544, #1E3A8A); -fx-background-radius: 10; -fx-padding: 20;");

        Label welcomeTitle = new Label("Welcome back, " + data.getFullName() + "!");
        welcomeTitle.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label welcomeSub = new Label("Explore verified alumni mentors, apply for active internships, and grow your campus network.");
        welcomeSub.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
        welcomeSub.setWrapText(true);

        VBox welcomeLeft = new VBox(4, welcomeTitle, welcomeSub);
        HBox.setHgrow(welcomeLeft, Priority.ALWAYS);

        VBox completionBox = new VBox(6);
        completionBox.setMinWidth(230);
        Label compLbl = new Label("Profile Completion: " + data.getProfileCompletionPercentage() + "%");
        compLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        ProgressBar bar = new ProgressBar(data.getProfileCompletionPercentage() / 100.0);
        bar.setPrefWidth(220);
        Button editProfileBtn = new Button("Complete My Profile");
        editProfileBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0F2544; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12; -fx-cursor: hand;");
        editProfileBtn.setOnAction(e -> screenManager.showProfile());
        completionBox.getChildren().addAll(compLbl, bar, editProfileBtn);

        welcomeCard.getChildren().addAll(welcomeLeft, completionBox);

        // Stat cards
        HBox statsRow = new HBox(14,
                new StatCard("My Connections", String.valueOf(data.getConnectionCount()), "Accepted alumni & peers", "#2563EB"),
                new StatCard("Unread Messages", String.valueOf(data.getUnreadMessagesCount()), "Private inbox updates", "#0EA5E9"),
                new StatCard("Notifications", String.valueOf(data.getUnreadNotificationsCount()), "Unread alerts", "#F59E0B"),
                new StatCard("Open Opportunities", String.valueOf(data.getLatestJobs().size()), "Active roles shown", "#16A34A")
        );

        // Columns: Suggested Alumni & Latest Jobs
        VBox alumniCol = new VBox(10);
        alumniCol.getStyleClass().add("card");
        HBox.setHgrow(alumniCol, Priority.ALWAYS);

        HBox alumniHeader = new HBox();
        Label alumniTitle = new Label("Suggested Alumni to Connect");
        alumniTitle.getStyleClass().add("section-title");
        Region s1 = new Region();
        HBox.setHgrow(s1, Priority.ALWAYS);
        Button browseAllBtn = new Button("Browse Directory");
        browseAllBtn.getStyleClass().add("secondary-button");
        browseAllBtn.setOnAction(e -> screenManager.showAlumniDirectory());
        alumniHeader.getChildren().addAll(alumniTitle, s1, browseAllBtn);
        alumniHeader.setAlignment(Pos.CENTER_LEFT);
        alumniCol.getChildren().add(alumniHeader);

        if (data.getSuggestedAlumni().isEmpty()) {
            alumniCol.getChildren().add(muted("No new alumni suggestions right now."));
        } else {
            for (UserSummaryDto a : data.getSuggestedAlumni()) {
                alumniCol.getChildren().add(buildAlumniRow(a));
            }
        }

        VBox jobsCol = new VBox(10);
        jobsCol.getStyleClass().add("card");
        HBox.setHgrow(jobsCol, Priority.ALWAYS);

        HBox jobsHeader = new HBox();
        Label jobsTitle = new Label("Latest Job & Internship Opportunities");
        jobsTitle.getStyleClass().add("section-title");
        Region s2 = new Region();
        HBox.setHgrow(s2, Priority.ALWAYS);
        Button viewJobsBtn = new Button("All Jobs");
        viewJobsBtn.getStyleClass().add("secondary-button");
        viewJobsBtn.setOnAction(e -> screenManager.showJobs());
        jobsHeader.getChildren().addAll(jobsTitle, s2, viewJobsBtn);
        jobsHeader.setAlignment(Pos.CENTER_LEFT);
        jobsCol.getChildren().add(jobsHeader);

        if (data.getLatestJobs().isEmpty()) {
            jobsCol.getChildren().add(muted("No active job postings available."));
        } else {
            for (JobPostingDto j : data.getLatestJobs()) {
                jobsCol.getChildren().add(buildJobRow(j));
            }
        }

        HBox middleGrid = new HBox(16, alumniCol, jobsCol);

        // Upcoming Opportunities + Recent Professional Updates
        VBox upcomingBox = new VBox(10);
        upcomingBox.getStyleClass().add("card");
        HBox.setHgrow(upcomingBox, Priority.ALWAYS);
        Label upTitle = new Label("Upcoming Deadlines");
        upTitle.getStyleClass().add("section-title");
        upcomingBox.getChildren().add(upTitle);
        if (data.getUpcomingOpportunities().isEmpty()) {
            upcomingBox.getChildren().add(muted("No upcoming application deadlines."));
        } else {
            for (JobPostingDto j : data.getUpcomingOpportunities()) {
                Label l = new Label("• " + j.getJobTitle() + " @ " + j.getCompanyName()
                        + " (Due: " + j.getApplicationDeadline() + ")");
                l.setWrapText(true);
                upcomingBox.getChildren().add(l);
            }
        }

        VBox updatesBox = new VBox(10);
        updatesBox.getStyleClass().add("card");
        HBox.setHgrow(updatesBox, Priority.ALWAYS);
        HBox upHdr = new HBox();
        Label updTitle = new Label("Recent Professional Updates");
        updTitle.getStyleClass().add("section-title");
        Region s3 = new Region();
        HBox.setHgrow(s3, Priority.ALWAYS);
        Button feedBtn = new Button("Open Feed");
        feedBtn.getStyleClass().add("secondary-button");
        feedBtn.setOnAction(e -> screenManager.showFeed());
        upHdr.getChildren().addAll(updTitle, s3, feedBtn);
        upHdr.setAlignment(Pos.CENTER_LEFT);
        updatesBox.getChildren().add(upHdr);

        if (data.getRecentUpdates().isEmpty()) {
            updatesBox.getChildren().add(muted("No community updates posted yet."));
        } else {
            for (PostDto p : data.getRecentUpdates()) {
                Label titleLbl = new Label(p.getAuthorName() + " • " + (p.getTitle() != null ? p.getTitle() : p.getCategory()));
                titleLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
                Label bodyLbl = new Label(p.getContent());
                bodyLbl.setWrapText(true);
                bodyLbl.getStyleClass().add("muted-text");
                VBox item = new VBox(2, titleLbl, bodyLbl);
                item.setPadding(new Insets(6, 0, 6, 0));
                updatesBox.getChildren().add(item);
            }
        }

        HBox bottomGrid = new HBox(16, upcomingBox, updatesBox);
        content.getChildren().addAll(welcomeCard, statsRow, middleGrid, bottomGrid);
    }

    private HBox buildAlumniRow(UserSummaryDto a) {
        AvatarView av = new AvatarView(a.getFullName(), a.getProfilePictureUrl(), 38);
        Label name = new Label(a.getFullName());
        name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
        Label headline = new Label(a.getHeadline() != null ? a.getHeadline() : a.getDepartment());
        headline.getStyleClass().add("muted-text");
        VBox info = new VBox(2, name, headline);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button viewBtn = new Button("View");
        viewBtn.getStyleClass().add("secondary-button");
        viewBtn.setOnAction(e -> ProfileModal.show(a.getId(), screenManager));

        Button connectBtn = new Button("SENT_PENDING".equals(a.getConnectionStatus()) ? "Pending" : "Connect");
        connectBtn.getStyleClass().add("primary-button");
        connectBtn.setDisable(!"NONE".equals(a.getConnectionStatus()));
        connectBtn.setOnAction(e -> {
            connectBtn.setDisable(true);
            AsyncRunner.run(() -> networkingApi.sendRequest(a.getId(), "Hi " + a.getFullName() + ", I'd love to connect!"),
                    res -> {
                        connectBtn.setText("Pending");
                        AlertUtils.showInfo("Request Sent", "Connection request sent to " + a.getFullName());
                    },
                    err -> {
                        connectBtn.setDisable(false);
                        AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                    });
        });

        HBox row = new HBox(10, av, info, BadgeFactory.verificationBadge(a.getAlumniVerificationStatus()), viewBtn, connectBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8;");
        return row;
    }

    private HBox buildJobRow(JobPostingDto j) {
        Label title = new Label(j.getJobTitle());
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
        Label sub = new Label(j.getCompanyName() + " • " + j.getLocation() + " • " + j.getEmploymentType());
        sub.getStyleClass().add("muted-text");
        VBox info = new VBox(2, title, sub);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button openBtn = new Button("View");
        openBtn.getStyleClass().add("secondary-button");
        openBtn.setOnAction(e -> screenManager.showJobs());

        HBox row = new HBox(10, info, BadgeFactory.statusBadge(j.getStatus()), openBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8;");
        return row;
    }

    private Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted-text");
        return l;
    }
}
