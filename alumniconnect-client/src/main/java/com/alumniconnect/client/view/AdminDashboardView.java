package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.StatCard;
import com.alumniconnect.client.model.AdminDashboardDto;
import com.alumniconnect.client.model.ReportDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.AdminApiService;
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

public class AdminDashboardView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(18);
    private final AdminApiService adminApi = new AdminApiService();

    public AdminDashboardView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "DASHBOARD", "Administrator Dashboard", content, true);
        load();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void load() {
        shell.setLoading(true);
        AsyncRunner.run(adminApi::getDashboard, data -> {
            shell.setLoading(false);
            render(data);
        }, err -> {
            shell.setLoading(false);
            content.getChildren().setAll(new Label("Failed to load admin dashboard: " + AsyncRunner.extractMessage(err)));
        });
    }

    private void render(AdminDashboardDto data) {
        content.getChildren().clear();

        HBox headerCard = new HBox(16);
        headerCard.setAlignment(Pos.CENTER_LEFT);
        headerCard.setStyle("-fx-background-color: linear-gradient(to right, #0F2544, #1E3A8A); -fx-background-radius: 10; -fx-padding: 20;");
        Label title = new Label("Platform Governance & Operations");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label sub = new Label("Live MySQL statistics, alumni verification queue, and reported content moderation.");
        sub.setStyle("-fx-text-fill: #CBD5E1;");
        VBox left = new VBox(4, title, sub);
        HBox.setHgrow(left, Priority.ALWAYS);

        Button manageUsersBtn = new Button("Open User & Content Management");
        manageUsersBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0F2544; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        manageUsersBtn.setOnAction(e -> screenManager.showAdminManagement());
        headerCard.getChildren().addAll(left, manageUsersBtn);

        HBox row1 = new HBox(14,
                new StatCard("Total Registered Users", String.valueOf(data.getTotalUsers()), "All active & suspended accounts", "#0F2544"),
                new StatCard("Total Students", String.valueOf(data.getTotalStudents()), "Registered students", "#2563EB"),
                new StatCard("Total Alumni", String.valueOf(data.getTotalAlumni()), "Registered alumni", "#0EA5E9")
        );

        HBox row2 = new HBox(14,
                new StatCard("Pending Verifications", String.valueOf(data.getPendingAlumniVerifications()), "Alumni awaiting review", "#F59E0B"),
                new StatCard("Active Job Postings", String.valueOf(data.getActiveJobPostings()), "Open opportunities", "#16A34A"),
                new StatCard("Discussion Posts", String.valueOf(data.getTotalDiscussionPosts()), "Visible forum topics", "#7C3AED"),
                new StatCard("Pending Reports", String.valueOf(data.getPendingReportsCount()), "Moderation queue", "#DC2626")
        );

        // Pending Alumni Verifications
        VBox verCard = new VBox(10);
        verCard.getStyleClass().add("card");
        HBox.setHgrow(verCard, Priority.ALWAYS);
        HBox verHdr = new HBox();
        Label verTitle = new Label("Pending Alumni Verifications");
        verTitle.getStyleClass().add("section-title");
        Region s1 = new Region();
        HBox.setHgrow(s1, Priority.ALWAYS);
        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> load());
        verHdr.getChildren().addAll(verTitle, s1, refreshBtn);
        verHdr.setAlignment(Pos.CENTER_LEFT);
        verCard.getChildren().add(verHdr);

        if (data.getPendingVerifications().isEmpty()) {
            verCard.getChildren().add(muted("All alumni profiles have been reviewed."));
        } else {
            for (UserSummaryDto u : data.getPendingVerifications()) {
                verCard.getChildren().add(buildVerificationRow(u));
            }
        }

        // Pending Reports
        VBox repCard = new VBox(10);
        repCard.getStyleClass().add("card");
        HBox.setHgrow(repCard, Priority.ALWAYS);
        Label repTitle = new Label("Content Moderation Queue");
        repTitle.getStyleClass().add("section-title");
        repCard.getChildren().add(repTitle);

        if (data.getPendingReports().isEmpty()) {
            repCard.getChildren().add(muted("No pending content reports."));
        } else {
            for (ReportDto r : data.getPendingReports()) {
                repCard.getChildren().add(buildReportRow(r));
            }
        }

        HBox bottomRow = new HBox(16, verCard, repCard);
        content.getChildren().addAll(headerCard, row1, row2, bottomRow);
    }

    private HBox buildVerificationRow(UserSummaryDto u) {
        Label name = new Label(u.getFullName() + " (" + u.getEmail() + ")");
        name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
        Label meta = new Label(u.getDepartment() + " • Class of " + u.getGraduationYear()
                + (u.getHeadline() != null ? " • " + u.getHeadline() : ""));
        meta.getStyleClass().add("muted-text");
        VBox info = new VBox(2, name, meta);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button verifyBtn = new Button("Verify");
        verifyBtn.getStyleClass().add("success-button");
        verifyBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.verifyAlumni(u.getId(), "VERIFIED"),
                res -> {
                    AlertUtils.showInfo("Alumni Verified", u.getFullName() + " has been verified.");
                    load();
                },
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        Button rejectBtn = new Button("Reject");
        rejectBtn.getStyleClass().add("danger-button");
        rejectBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.verifyAlumni(u.getId(), "REJECTED"),
                res -> load(),
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        HBox row = new HBox(8, info, verifyBtn, rejectBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8;");
        return row;
    }

    private HBox buildReportRow(ReportDto r) {
        Label head = new Label("[" + r.getTargetType() + "] " + r.getReason());
        head.setStyle("-fx-font-weight: bold; -fx-text-fill: #991B1B;");
        Label summary = new Label(r.getTargetSummary() + " — Reported by " + r.getReporterName());
        summary.getStyleClass().add("muted-text");
        summary.setWrapText(true);
        VBox info = new VBox(2, head, summary);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button removeBtn = new Button("Approve Removal");
        removeBtn.getStyleClass().add("danger-button");
        removeBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.resolveReport(r.getId(), true, "Removed by admin"),
                res -> load(),
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        Button dismissBtn = new Button("Dismiss");
        dismissBtn.getStyleClass().add("secondary-button");
        dismissBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.resolveReport(r.getId(), false, "No violation found"),
                res -> load(),
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        HBox row = new HBox(8, info, removeBtn, dismissBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.setStyle("-fx-background-color: #FEF2F2; -fx-background-radius: 8;");
        return row;
    }

    private Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted-text");
        return l;
    }
}
