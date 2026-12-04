package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.model.DiscussionDto;
import com.alumniconnect.client.model.JobPostingDto;
import com.alumniconnect.client.model.PostDto;
import com.alumniconnect.client.model.ReportDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.AdminApiService;
import com.alumniconnect.client.service.DiscussionApiService;
import com.alumniconnect.client.service.JobApiService;
import com.alumniconnect.client.service.PostApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class AdminManagementView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(16);

    private final AdminApiService adminApi = new AdminApiService();
    private final JobApiService jobApi = new JobApiService();
    private final PostApiService postApi = new PostApiService();
    private final DiscussionApiService discussionApi = new DiscussionApiService();

    // Users tab state
    private final TableView<UserSummaryDto> usersTable = new TableView<>();
    private final TextField userSearchField = new TextField();
    private final ComboBox<String> roleFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private List<UserSummaryDto> allUsers = List.of();

    // Reports tab state
    private final VBox reportsListBox = new VBox(10);
    private final ComboBox<String> reportStatusFilter = new ComboBox<>();

    // Content moderation tab state
    private final VBox contentModBox = new VBox(12);

    public AdminManagementView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "ADMIN_USERS", "Admin User & Content Management", content, true);
        buildTabs();
        loadUsers();
        loadReports();
        loadPlatformContent();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab usersTab = new Tab("User Accounts & Alumni Verification", buildUsersTab());
        Tab reportsTab = new Tab("Reported Content Moderation", buildReportsTab());
        Tab platformTab = new Tab("Jobs, Posts & Discussions", buildPlatformContentTab());

        tabs.getTabs().addAll(usersTab, reportsTab, platformTab);
        content.getChildren().add(tabs);
    }

    private VBox buildUsersTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12, 0, 0, 0));

        userSearchField.setPromptText("Search by name, email, or department...");
        HBox.setHgrow(userSearchField, Priority.ALWAYS);
        userSearchField.textProperty().addListener((obs, o, n) -> applyUserFilters());

        roleFilter.getItems().addAll("ALL", "STUDENT", "ALUMNI", "ADMIN");
        roleFilter.getSelectionModel().select("ALL");
        roleFilter.setOnAction(e -> applyUserFilters());

        statusFilter.getItems().addAll("ALL", "PENDING_ALUMNI", "ACTIVE", "SUSPENDED");
        statusFilter.getSelectionModel().select("ALL");
        statusFilter.setOnAction(e -> applyUserFilters());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> loadUsers());

        HBox filterBar = new HBox(10, userSearchField, roleFilter, statusFilter, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        configureUsersTable();
        box.getChildren().addAll(filterBar, usersTable);
        return box;
    }

    @SuppressWarnings("unchecked")
    private void configureUsersTable() {
        usersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        usersTable.setPrefHeight(500);

        TableColumn<UserSummaryDto, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        TableColumn<UserSummaryDto, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<UserSummaryDto, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setMaxWidth(95);

        TableColumn<UserSummaryDto, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartment()));

        TableColumn<UserSummaryDto, Number> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(c -> new SimpleIntegerProperty(
                c.getValue().getGraduationYear() != null ? c.getValue().getGraduationYear() : 0));
        yearCol.setMaxWidth(70);

        TableColumn<UserSummaryDto, String> verifyCol = new TableColumn<>("Verification");
        verifyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlumniVerificationStatus()));
        verifyCol.setMaxWidth(130);

        TableColumn<UserSummaryDto, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountStatus()));
        statusCol.setMaxWidth(100);

        TableColumn<UserSummaryDto, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(270);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                UserSummaryDto u = getTableRow().getItem();
                HBox btns = new HBox(6);
                btns.setAlignment(Pos.CENTER_LEFT);

                Button profileBtn = new Button("View");
                profileBtn.getStyleClass().add("secondary-button");
                profileBtn.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                profileBtn.setOnAction(e -> ProfileModal.show(u.getId(), screenManager));
                btns.getChildren().add(profileBtn);

                if ("ALUMNI".equals(u.getRole()) && !"VERIFIED".equals(u.getAlumniVerificationStatus())) {
                    Button verifyBtn = new Button("Verify");
                    verifyBtn.getStyleClass().add("success-button");
                    verifyBtn.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                    verifyBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.verifyAlumni(u.getId(), "VERIFIED"),
                            res -> loadUsers(),
                            err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));
                    btns.getChildren().add(verifyBtn);
                }

                if ("ALUMNI".equals(u.getRole()) && "PENDING".equals(u.getAlumniVerificationStatus())) {
                    Button rejectBtn = new Button("Reject");
                    rejectBtn.getStyleClass().add("danger-button");
                    rejectBtn.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                    rejectBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.verifyAlumni(u.getId(), "REJECTED"),
                            res -> loadUsers(),
                            err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));
                    btns.getChildren().add(rejectBtn);
                }

                if (!u.getId().equals(AppSession.getInstance().getUserId())) {
                    boolean active = "ACTIVE".equals(u.getAccountStatus());
                    Button toggleBtn = new Button(active ? "Suspend" : "Activate");
                    toggleBtn.getStyleClass().add(active ? "danger-button" : "success-button");
                    toggleBtn.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                    toggleBtn.setOnAction(e -> {
                        String nextStatus = active ? "SUSPENDED" : "ACTIVE";
                        if (AlertUtils.confirm("Confirm Status Change",
                                (active ? "Suspend " : "Activate ") + u.getFullName() + "?")) {
                            AsyncRunner.run(() -> adminApi.updateAccountStatus(u.getId(), nextStatus),
                                    res -> loadUsers(),
                                    err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                        }
                    });
                    btns.getChildren().add(toggleBtn);
                }
                setGraphic(btns);
            }
        });

        usersTable.getColumns().setAll(nameCol, emailCol, roleCol, deptCol, yearCol, verifyCol, statusCol, actionsCol);
    }

    private void loadUsers() {
        shell.setLoading(true);
        AsyncRunner.run(adminApi::getAllUsers, list -> {
            shell.setLoading(false);
            allUsers = list;
            applyUserFilters();
        }, err -> {
            shell.setLoading(false);
            AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
        });
    }

    private void applyUserFilters() {
        String q = userSearchField.getText() != null ? userSearchField.getText().trim().toLowerCase() : "";
        String role = roleFilter.getValue();
        String st = statusFilter.getValue();

        List<UserSummaryDto> filtered = allUsers.stream().filter(u -> {
            if (role != null && !"ALL".equals(role) && !role.equals(u.getRole())) return false;
            if ("PENDING_ALUMNI".equals(st) && !"PENDING".equals(u.getAlumniVerificationStatus())) return false;
            if (("ACTIVE".equals(st) || "SUSPENDED".equals(st)) && !st.equals(u.getAccountStatus())) return false;
            if (!q.isEmpty()) {
                boolean matchName = u.getFullName() != null && u.getFullName().toLowerCase().contains(q);
                boolean matchEmail = u.getEmail() != null && u.getEmail().toLowerCase().contains(q);
                boolean matchDept = u.getDepartment() != null && u.getDepartment().toLowerCase().contains(q);
                return matchName || matchEmail || matchDept;
            }
            return true;
        }).toList();

        usersTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private VBox buildReportsTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12, 0, 0, 0));

        reportStatusFilter.getItems().addAll("ALL", "PENDING", "APPROVED_REMOVED", "REJECTED");
        reportStatusFilter.getSelectionModel().select("ALL");
        reportStatusFilter.setOnAction(e -> loadReports());

        Button refreshBtn = new Button("Refresh Reports");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> loadReports());

        HBox bar = new HBox(10, new Label("Filter by status:"), reportStatusFilter, refreshBtn);
        bar.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(bar, reportsListBox);
        return box;
    }

    private void loadReports() {
        String status = reportStatusFilter.getValue();
        AsyncRunner.run(() -> adminApi.getReports(status), this::renderReports,
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
    }

    private void renderReports(List<ReportDto> reports) {
        reportsListBox.getChildren().clear();
        if (reports.isEmpty()) {
            Label empty = new Label("No content reports found for this filter.");
            empty.getStyleClass().add("muted-text");
            reportsListBox.getChildren().add(empty);
            return;
        }
        for (ReportDto r : reports) {
            VBox card = new VBox(8);
            card.getStyleClass().add("card");

            Label typeBadge = new Label(r.getTargetType());
            typeBadge.getStyleClass().add("badge-info");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label timeLbl = new Label(AlertUtils.formatDateTime(r.getCreatedAt()));
            timeLbl.getStyleClass().add("muted-text");

            HBox top = new HBox(8, typeBadge, BadgeFactory.statusBadge(r.getStatus()), spacer, timeLbl);
            top.setAlignment(Pos.CENTER_LEFT);

            Label reason = new Label("Reason: " + r.getReason());
            reason.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");

            Label summary = new Label("Target: " + r.getTargetSummary() + " • Reported by " + r.getReporterName());
            summary.setWrapText(true);

            card.getChildren().addAll(top, reason, summary);

            if (r.getDetails() != null && !r.getDetails().isBlank()) {
                Label details = new Label("Details: " + r.getDetails());
                details.getStyleClass().add("muted-text");
                details.setWrapText(true);
                card.getChildren().add(details);
            }

            if ("PENDING".equals(r.getStatus())) {
                TextField noteField = new TextField();
                noteField.setPromptText("Resolution note (optional)...");
                HBox.setHgrow(noteField, Priority.ALWAYS);

                Button approveBtn = new Button("Approve & Remove Content");
                approveBtn.getStyleClass().add("danger-button");
                approveBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.resolveReport(r.getId(), true, noteField.getText().trim()),
                        res -> {
                            AlertUtils.showInfo("Resolved", "Report approved and target content actioned.");
                            loadReports();
                            loadPlatformContent();
                        },
                        err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

                Button dismissBtn = new Button("Dismiss");
                dismissBtn.getStyleClass().add("secondary-button");
                dismissBtn.setOnAction(e -> AsyncRunner.run(() -> adminApi.resolveReport(r.getId(), false, noteField.getText().trim()),
                        res -> loadReports(),
                        err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

                HBox actionRow = new HBox(8, noteField, approveBtn, dismissBtn);
                card.getChildren().add(actionRow);
            } else if (r.getReviewedByName() != null) {
                Label resolvedLbl = new Label("Reviewed by " + r.getReviewedByName()
                        + (r.getResolutionNote() != null && !r.getResolutionNote().isBlank() ? " — " + r.getResolutionNote() : ""));
                resolvedLbl.getStyleClass().add("muted-text");
                card.getChildren().add(resolvedLbl);
            }

            reportsListBox.getChildren().add(card);
        }
    }

    private VBox buildPlatformContentTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12, 0, 0, 0));

        Button refreshBtn = new Button("Refresh Platform Content");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> loadPlatformContent());

        box.getChildren().addAll(refreshBtn, contentModBox);
        return box;
    }

    private void loadPlatformContent() {
        AsyncRunner.run(() -> new Object[]{
                jobApi.searchJobs(null, null, null, null),
                postApi.getFeed(),
                discussionApi.searchDiscussions(null, null)
        }, arr -> {
            @SuppressWarnings("unchecked")
            List<JobPostingDto> jobs = (List<JobPostingDto>) arr[0];
            @SuppressWarnings("unchecked")
            List<PostDto> posts = (List<PostDto>) arr[1];
            @SuppressWarnings("unchecked")
            List<DiscussionDto> discussions = (List<DiscussionDto>) arr[2];
            renderPlatformContent(jobs, posts, discussions);
        }, err -> {});
    }

    private void renderPlatformContent(List<JobPostingDto> jobs, List<PostDto> posts, List<DiscussionDto> discussions) {
        contentModBox.getChildren().clear();

        // Jobs management card
        VBox jobsCard = new VBox(8);
        jobsCard.getStyleClass().add("card");
        Label jobsHdr = new Label("Job Postings (" + jobs.size() + ")");
        jobsHdr.getStyleClass().add("section-title");
        jobsCard.getChildren().add(jobsHdr);
        if (jobs.isEmpty()) {
            jobsCard.getChildren().add(muted("No job postings."));
        } else {
            for (JobPostingDto j : jobs) {
                Label l = new Label(j.getJobTitle() + " @ " + j.getCompanyName() + " • by " + j.getPostedByName() + " [" + j.getStatus() + "]");
                l.setWrapText(true);
                HBox.setHgrow(l, Priority.ALWAYS);
                Region s = new Region();
                HBox.setHgrow(s, Priority.ALWAYS);
                Button del = new Button("Remove");
                del.getStyleClass().add("danger-button");
                del.setOnAction(e -> {
                    if (AlertUtils.confirm("Remove Job", "Remove job posting '" + j.getJobTitle() + "'?")) {
                        AsyncRunner.run(() -> {
                            adminApi.removeJob(j.getId());
                            return null;
                        }, v -> loadPlatformContent(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                    }
                });
                HBox row = new HBox(10, l, s, del);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(6, 10, 6, 10));
                row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 6;");
                jobsCard.getChildren().add(row);
            }
        }

        // Posts management card
        VBox postsCard = new VBox(8);
        postsCard.getStyleClass().add("card");
        Label postsHdr = new Label("Professional Updates (" + posts.size() + ")");
        postsHdr.getStyleClass().add("section-title");
        postsCard.getChildren().add(postsHdr);
        if (posts.isEmpty()) {
            postsCard.getChildren().add(muted("No visible posts."));
        } else {
            for (PostDto p : posts) {
                String titleOrCat = p.getTitle() != null && !p.getTitle().isBlank() ? p.getTitle() : p.getCategory();
                Label l = new Label(p.getAuthorName() + " — " + titleOrCat);
                l.setWrapText(true);
                Region s = new Region();
                HBox.setHgrow(s, Priority.ALWAYS);
                Button del = new Button("Remove");
                del.getStyleClass().add("danger-button");
                del.setOnAction(e -> {
                    if (AlertUtils.confirm("Remove Post", "Remove this community update?")) {
                        AsyncRunner.run(() -> {
                            adminApi.removePost(p.getId());
                            return null;
                        }, v -> loadPlatformContent(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                    }
                });
                HBox row = new HBox(10, l, s, del);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(6, 10, 6, 10));
                row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 6;");
                postsCard.getChildren().add(row);
            }
        }

        // Discussions management card
        VBox discCard = new VBox(8);
        discCard.getStyleClass().add("card");
        Label discHdr = new Label("Discussion Topics (" + discussions.size() + ")");
        discHdr.getStyleClass().add("section-title");
        discCard.getChildren().add(discHdr);
        if (discussions.isEmpty()) {
            discCard.getChildren().add(muted("No visible discussions."));
        } else {
            for (DiscussionDto d : discussions) {
                Label l = new Label(d.getTitle() + " • by " + d.getAuthorName() + " (" + d.getReplyCount() + " replies)");
                l.setWrapText(true);
                Region s = new Region();
                HBox.setHgrow(s, Priority.ALWAYS);
                Button del = new Button("Remove");
                del.getStyleClass().add("danger-button");
                del.setOnAction(e -> {
                    if (AlertUtils.confirm("Remove Discussion", "Remove discussion '" + d.getTitle() + "'?")) {
                        AsyncRunner.run(() -> {
                            adminApi.removeDiscussion(d.getId());
                            return null;
                        }, v -> loadPlatformContent(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                    }
                });
                HBox row = new HBox(10, l, s, del);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(6, 10, 6, 10));
                row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 6;");
                discCard.getChildren().add(row);
            }
        }

        contentModBox.getChildren().addAll(jobsCard, postsCard, discCard);
    }

    private Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted-text");
        return l;
    }
}
