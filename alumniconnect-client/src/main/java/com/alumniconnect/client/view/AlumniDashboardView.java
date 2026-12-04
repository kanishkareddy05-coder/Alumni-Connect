package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.StatCard;
import com.alumniconnect.client.model.AlumniDashboardDto;
import com.alumniconnect.client.model.ConnectionRequestDto;
import com.alumniconnect.client.model.JobPostingDto;
import com.alumniconnect.client.model.PostDto;
import com.alumniconnect.client.service.DashboardApiService;
import com.alumniconnect.client.service.NetworkingApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AlumniDashboardView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(18);
    private final DashboardApiService dashboardApi = new DashboardApiService();
    private final NetworkingApiService networkingApi = new NetworkingApiService();

    public AlumniDashboardView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "DASHBOARD", "Alumni Dashboard", content, true);
        load();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void load() {
        shell.setLoading(true);
        AsyncRunner.run(dashboardApi::getAlumniDashboard, data -> {
            shell.setLoading(false);
            render(data);
        }, err -> {
            shell.setLoading(false);
            content.getChildren().setAll(new Label("Failed to load alumni dashboard: " + AsyncRunner.extractMessage(err)));
        });
    }

    private void render(AlumniDashboardDto data) {
        content.getChildren().clear();

        // Welcome & profile overview banner
        HBox banner = new HBox(18);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle("-fx-background-color: linear-gradient(to right, #0F2544, #1E3A8A); -fx-background-radius: 10; -fx-padding: 20;");

        Label welcome = new Label("Welcome back, " + data.getFullName());
        welcome.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        String roleLine = (data.getCurrentDesignation() != null ? data.getCurrentDesignation() : "Alumni Member")
                + (data.getCurrentCompany() != null ? " at " + data.getCurrentCompany() : "")
                + " • Profile " + data.getProfileCompletionPercentage() + "% complete";
        Label sub = new Label(roleLine);
        sub.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");

        VBox left = new VBox(6, welcome, sub, BadgeFactory.verificationBadge(data.getVerificationStatus()));
        HBox.setHgrow(left, Priority.ALWAYS);

        Button postJobBtn = new Button("+ Publish Job");
        postJobBtn.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        postJobBtn.setOnAction(e -> screenManager.showJobs());

        Button editProfileBtn = new Button("Edit Profile");
        editProfileBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0F2544; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        editProfileBtn.setOnAction(e -> screenManager.showProfile());

        HBox quickActions = new HBox(10, postJobBtn, editProfileBtn);
        banner.getChildren().addAll(left, quickActions);

        // Stat cards
        HBox statsRow = new HBox(14,
                new StatCard("Connection Requests", String.valueOf(data.getPendingConnectionRequestsCount()), "Awaiting your response", "#F59E0B"),
                new StatCard("My Connections", String.valueOf(data.getConnectionCount()), "Students & fellow alumni", "#2563EB"),
                new StatCard("My Job Postings", String.valueOf(data.getPostedJobsCount()), "Opportunities shared", "#16A34A"),
                new StatCard("Unread Messages", String.valueOf(data.getUnreadMessagesCount()), "Inbox messages", "#0EA5E9"),
                new StatCard("Student Activity", String.valueOf(data.getStudentNetworkingActivityCount()), "Student connections & requests", "#7C3AED")
        );

        // Connection requests + my job postings
        VBox reqCard = new VBox(10);
        reqCard.getStyleClass().add("card");
        HBox.setHgrow(reqCard, Priority.ALWAYS);
        HBox reqHdr = new HBox();
        Label reqTitle = new Label("Pending Connection Requests");
        reqTitle.getStyleClass().add("section-title");
        Region s1 = new Region();
        HBox.setHgrow(s1, Priority.ALWAYS);
        Button viewConnBtn = new Button("All Connections");
        viewConnBtn.getStyleClass().add("secondary-button");
        viewConnBtn.setOnAction(e -> screenManager.showConnections());
        reqHdr.getChildren().addAll(reqTitle, s1, viewConnBtn);
        reqHdr.setAlignment(Pos.CENTER_LEFT);
        reqCard.getChildren().add(reqHdr);

        if (data.getPendingRequests().isEmpty()) {
            reqCard.getChildren().add(muted("No pending connection requests."));
        } else {
            for (ConnectionRequestDto r : data.getPendingRequests()) {
                reqCard.getChildren().add(buildRequestRow(r));
            }
        }

        VBox jobsCard = new VBox(10);
        jobsCard.getStyleClass().add("card");
        HBox.setHgrow(jobsCard, Priority.ALWAYS);
        HBox jobHdr = new HBox();
        Label jobTitle = new Label("My Job Postings");
        jobTitle.getStyleClass().add("section-title");
        Region s2 = new Region();
        HBox.setHgrow(s2, Priority.ALWAYS);
        Button manageJobsBtn = new Button("Manage Jobs");
        manageJobsBtn.getStyleClass().add("secondary-button");
        manageJobsBtn.setOnAction(e -> screenManager.showJobs());
        jobHdr.getChildren().addAll(jobTitle, s2, manageJobsBtn);
        jobHdr.setAlignment(Pos.CENTER_LEFT);
        jobsCard.getChildren().add(jobHdr);

        if (data.getMyJobPostings().isEmpty()) {
            jobsCard.getChildren().add(muted("You haven't posted any job opportunities yet."));
        } else {
            for (JobPostingDto j : data.getMyJobPostings()) {
                Label jt = new Label(j.getJobTitle() + " @ " + j.getCompanyName());
                jt.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
                Label jm = new Label(j.getStatus() + " • " + j.getApplicationCount() + " applicant(s)");
                jm.getStyleClass().add("muted-text");
                VBox item = new VBox(2, jt, jm);
                item.setPadding(new Insets(8));
                item.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8;");
                jobsCard.getChildren().add(item);
            }
        }

        HBox midRow = new HBox(16, reqCard, jobsCard);

        // Recent community updates
        VBox feedCard = new VBox(10);
        feedCard.getStyleClass().add("card");
        HBox feedHdr = new HBox();
        Label feedTitle = new Label("Latest Community Updates");
        feedTitle.getStyleClass().add("section-title");
        Region s3 = new Region();
        HBox.setHgrow(s3, Priority.ALWAYS);
        Button openFeedBtn = new Button("Share an Update");
        openFeedBtn.getStyleClass().add("accent-button");
        openFeedBtn.setOnAction(e -> screenManager.showFeed());
        feedHdr.getChildren().addAll(feedTitle, s3, openFeedBtn);
        feedHdr.setAlignment(Pos.CENTER_LEFT);
        feedCard.getChildren().add(feedHdr);

        if (data.getRecentUpdates().isEmpty()) {
            feedCard.getChildren().add(muted("No community updates yet."));
        } else {
            for (PostDto p : data.getRecentUpdates()) {
                Label pt = new Label(p.getAuthorName() + " • " + (p.getTitle() != null ? p.getTitle() : p.getCategory()));
                pt.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
                Label pc = new Label(p.getContent());
                pc.setWrapText(true);
                pc.getStyleClass().add("muted-text");
                VBox box = new VBox(2, pt, pc);
                box.setPadding(new Insets(6, 0, 6, 0));
                feedCard.getChildren().add(box);
            }
        }

        content.getChildren().addAll(banner, statsRow, midRow, feedCard);
    }

    private HBox buildRequestRow(ConnectionRequestDto r) {
        Label name = new Label(r.getSenderName() + " (" + r.getSenderRole() + ")");
        name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
        Label msg = new Label(r.getMessage() != null && !r.getMessage().isBlank() ? r.getMessage() : r.getSenderDepartment());
        msg.getStyleClass().add("muted-text");
        msg.setWrapText(true);
        VBox info = new VBox(2, name, msg);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button acceptBtn = new Button("Accept");
        acceptBtn.getStyleClass().add("success-button");
        acceptBtn.setOnAction(e -> AsyncRunner.run(() -> networkingApi.acceptRequest(r.getId()),
                conn -> {
                    AlertUtils.showInfo("Connected", "You are now connected with " + r.getSenderName());
                    load();
                    shell.refreshBadges();
                },
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        Button rejectBtn = new Button("Decline");
        rejectBtn.getStyleClass().add("danger-button");
        rejectBtn.setOnAction(e -> AsyncRunner.run(() -> {
            networkingApi.rejectRequest(r.getId());
            return null;
        }, v -> load(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        HBox row = new HBox(8, info, acceptBtn, rejectBtn);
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
