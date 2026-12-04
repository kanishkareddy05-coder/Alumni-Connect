package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.model.NotificationDto;
import com.alumniconnect.client.service.NotificationApiService;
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

import java.util.List;

public class NotificationsView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(16);
    private final VBox listBox = new VBox(10);
    private final Label summaryLabel = new Label("Loading notifications...");
    private final NotificationApiService notificationApi = new NotificationApiService();

    public NotificationsView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "NOTIFICATIONS", "Notifications", content, true);
        buildHeader();
        content.getChildren().add(listBox);
        loadNotifications();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildHeader() {
        HBox headerCard = new HBox(12);
        headerCard.getStyleClass().add("card");
        headerCard.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Activity & Alerts");
        title.getStyleClass().add("section-title");
        summaryLabel.getStyleClass().add("muted-text");

        VBox left = new VBox(3, title, summaryLabel);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button markAllBtn = new Button("Mark All as Read");
        markAllBtn.getStyleClass().add("accent-button");
        markAllBtn.setOnAction(e -> AsyncRunner.run(() -> {
            notificationApi.markAllAsRead();
            return null;
        }, v -> {
            loadNotifications();
            shell.refreshBadges();
        }, err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> loadNotifications());

        headerCard.getChildren().addAll(left, spacer, markAllBtn, refreshBtn);
        content.getChildren().add(headerCard);
    }

    private void loadNotifications() {
        shell.setLoading(true);
        AsyncRunner.run(notificationApi::getNotifications, this::renderNotifications, err -> {
            shell.setLoading(false);
            AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
        });
    }

    private void renderNotifications(List<NotificationDto> items) {
        shell.setLoading(false);
        listBox.getChildren().clear();

        long unread = items.stream().filter(n -> !n.isRead()).count();
        summaryLabel.setText(items.size() + " notification(s) total • " + unread + " unread");

        if (items.isEmpty()) {
            Label empty = new Label("You are all caught up! No notifications yet.");
            empty.getStyleClass().add("muted-text");
            listBox.getChildren().add(empty);
            return;
        }

        for (NotificationDto n : items) {
            listBox.getChildren().add(buildNotificationCard(n));
        }
    }

    private HBox buildNotificationCard(NotificationDto n) {
        HBox card = new HBox(12);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        if (!n.isRead()) {
            card.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #93C5FD; -fx-border-width: 1 1 1 4;");
        }

        Label typeBadge = new Label(n.getType() != null ? n.getType().replace('_', ' ') : "NOTICE");
        typeBadge.getStyleClass().add("badge-info");

        HBox titleRow = new HBox(8, typeBadge);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        if (!n.isRead()) {
            Label newBadge = new Label("NEW");
            newBadge.getStyleClass().add("badge-pending");
            titleRow.getChildren().add(newBadge);
        }

        Label titleLbl = new Label(n.getTitle());
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F2544;");

        Label msgLbl = new Label(n.getMessage());
        msgLbl.setWrapText(true);

        Label timeLbl = new Label(AlertUtils.formatDateTime(n.getCreatedAt()));
        timeLbl.getStyleClass().add("muted-text");

        VBox info = new VBox(4, titleRow, titleLbl, msgLbl, timeLbl);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button goBtn = buildQuickNavButton(n);
        if (goBtn != null) {
            actions.getChildren().add(goBtn);
        }

        if (!n.isRead()) {
            Button markBtn = new Button("Mark Read");
            markBtn.getStyleClass().add("secondary-button");
            markBtn.setOnAction(e -> AsyncRunner.run(() -> {
                notificationApi.markAsRead(n.getId());
                return null;
            }, v -> {
                loadNotifications();
                shell.refreshBadges();
            }, err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));
            actions.getChildren().add(markBtn);
        }

        card.getChildren().addAll(info, actions);
        return card;
    }

    private Button buildQuickNavButton(NotificationDto n) {
        if (n.getType() == null) return null;
        Button btn = new Button();
        btn.getStyleClass().add("primary-button");
        switch (n.getType()) {
            case "CONNECTION_REQUEST", "CONNECTION_ACCEPTED" -> {
                btn.setText("Connections");
                btn.setOnAction(e -> screenManager.showConnections());
            }
            case "NEW_MESSAGE" -> {
                btn.setText("Open Chat");
                btn.setOnAction(e -> screenManager.showMessaging(n.getReferenceId()));
            }
            case "JOB_APPLICATION" -> {
                btn.setText("View Jobs");
                btn.setOnAction(e -> screenManager.showJobs());
            }
            case "POST_LIKE", "POST_COMMENT" -> {
                btn.setText("Open Feed");
                btn.setOnAction(e -> screenManager.showFeed());
            }
            case "DISCUSSION_REPLY" -> {
                btn.setText("Open Forum");
                btn.setOnAction(e -> screenManager.showForum());
            }
            case "ALUMNI_VERIFIED" -> {
                btn.setText("My Profile");
                btn.setOnAction(e -> screenManager.showProfile());
            }
            default -> {
                return null;
            }
        }
        return btn;
    }
}
