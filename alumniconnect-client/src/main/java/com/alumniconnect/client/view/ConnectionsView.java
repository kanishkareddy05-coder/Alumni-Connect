package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.model.ConnectionDto;
import com.alumniconnect.client.model.ConnectionRequestDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.NetworkingApiService;
import com.alumniconnect.client.service.ProfileApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ConnectionsView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(14);
    private final VBox acceptedBox = new VBox(10);
    private final VBox incomingBox = new VBox(10);
    private final VBox outgoingBox = new VBox(10);
    private final VBox discoverBox = new VBox(10);

    private final NetworkingApiService networkingApi = new NetworkingApiService();
    private final ProfileApiService profileApi = new ProfileApiService();

    public ConnectionsView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "CONNECTIONS", "Networking & Connections", content, true);
        buildTabs();
        loadAll();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab t1 = new Tab("My Connections", wrap(acceptedBox));
        Tab t2 = new Tab("Incoming Requests", wrap(incomingBox));
        Tab t3 = new Tab("Sent Requests", wrap(outgoingBox));

        TextField searchField = new TextField();
        searchField.setPromptText("Search students & alumni by name or department...");
        Button searchBtn = new Button("Find Members");
        searchBtn.getStyleClass().add("primary-button");
        searchBtn.setOnAction(e -> loadDiscover(searchField.getText()));
        HBox searchBar = new HBox(10, searchField, searchBtn);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        VBox discoverRoot = new VBox(12, searchBar, discoverBox);
        discoverRoot.setPadding(new Insets(12));
        Tab t4 = new Tab("Find Members", discoverRoot);

        tabs.getTabs().addAll(t1, t2, t3, t4);
        content.getChildren().add(tabs);
    }

    private VBox wrap(VBox box) {
        box.setPadding(new Insets(12));
        return box;
    }

    private void loadAll() {
        shell.setLoading(true);
        AsyncRunner.run(networkingApi::getConnections, list -> {
            shell.setLoading(false);
            renderAccepted(list);
        }, err -> shell.setLoading(false));

        AsyncRunner.run(networkingApi::getIncomingRequests, this::renderIncoming, err -> {});
        AsyncRunner.run(networkingApi::getOutgoingRequests, this::renderOutgoing, err -> {});
        loadDiscover("");
    }

    private void loadDiscover(String query) {
        AsyncRunner.run(() -> profileApi.searchUsers(query), this::renderDiscover, err -> {});
    }

    private void renderAccepted(List<ConnectionDto> list) {
        acceptedBox.getChildren().clear();
        if (list.isEmpty()) {
            acceptedBox.getChildren().add(muted("You have no connections yet. Explore the Alumni Directory or Find Members!"));
            return;
        }
        for (ConnectionDto c : list) {
            AvatarView av = new AvatarView(c.getFullName(), c.getProfilePictureUrl(), 44);
            Label name = new Label(c.getFullName());
            name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F2544;");
            Label meta = new Label((c.getHeadline() != null ? c.getHeadline() : c.getRole()) + " • " + c.getDepartment());
            meta.getStyleClass().add("muted-text");
            VBox info = new VBox(2, name, meta);
            HBox.setHgrow(info, Priority.ALWAYS);

            Button profileBtn = new Button("Profile");
            profileBtn.getStyleClass().add("secondary-button");
            profileBtn.setOnAction(e -> ProfileModal.show(c.getUserId(), screenManager));

            Button msgBtn = new Button("Message");
            msgBtn.getStyleClass().add("accent-button");
            msgBtn.setOnAction(e -> screenManager.showMessaging(c.getUserId()));

            Button removeBtn = new Button("Remove");
            removeBtn.getStyleClass().add("danger-button");
            removeBtn.setOnAction(e -> {
                if (AlertUtils.confirm("Remove Connection", "Remove " + c.getFullName() + " from your connections?")) {
                    AsyncRunner.run(() -> {
                        networkingApi.removeConnection(c.getConnectionId());
                        return null;
                    }, v -> loadAll(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                }
            });

            HBox row = new HBox(12, av, info, BadgeFactory.roleBadge(c.getRole()), profileBtn, msgBtn, removeBtn);
            row.getStyleClass().add("card");
            row.setAlignment(Pos.CENTER_LEFT);
            acceptedBox.getChildren().add(row);
        }
    }

    private void renderIncoming(List<ConnectionRequestDto> list) {
        incomingBox.getChildren().clear();
        if (list.isEmpty()) {
            incomingBox.getChildren().add(muted("No pending incoming connection requests."));
            return;
        }
        for (ConnectionRequestDto r : list) {
            Label name = new Label(r.getSenderName() + " • " + r.getSenderRole());
            name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
            Label sub = new Label(r.getSenderDepartment() + " '" + r.getSenderGraduationYear()
                    + (r.getMessage() != null && !r.getMessage().isBlank() ? " — \"" + r.getMessage() + "\"" : ""));
            sub.getStyleClass().add("muted-text");
            sub.setWrapText(true);
            VBox info = new VBox(3, name, sub);
            HBox.setHgrow(info, Priority.ALWAYS);

            Button acceptBtn = new Button("Accept");
            acceptBtn.getStyleClass().add("success-button");
            acceptBtn.setOnAction(e -> AsyncRunner.run(() -> networkingApi.acceptRequest(r.getId()),
                    res -> {
                        AlertUtils.showInfo("Connected", "Connected with " + r.getSenderName());
                        loadAll();
                    },
                    err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

            Button rejectBtn = new Button("Reject");
            rejectBtn.getStyleClass().add("danger-button");
            rejectBtn.setOnAction(e -> AsyncRunner.run(() -> {
                networkingApi.rejectRequest(r.getId());
                return null;
            }, v -> loadAll(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

            HBox row = new HBox(10, info, acceptBtn, rejectBtn);
            row.getStyleClass().add("card");
            row.setAlignment(Pos.CENTER_LEFT);
            incomingBox.getChildren().add(row);
        }
    }

    private void renderOutgoing(List<ConnectionRequestDto> list) {
        outgoingBox.getChildren().clear();
        if (list.isEmpty()) {
            outgoingBox.getChildren().add(muted("No outgoing pending requests."));
            return;
        }
        for (ConnectionRequestDto r : list) {
            Label name = new Label("To: " + r.getReceiverName());
            name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
            Label sub = new Label("Sent " + AlertUtils.formatDateTime(r.getCreatedAt()) + " • Status: " + r.getStatus());
            sub.getStyleClass().add("muted-text");
            VBox info = new VBox(2, name, sub);
            HBox.setHgrow(info, Priority.ALWAYS);

            Button cancelBtn = new Button("Withdraw");
            cancelBtn.getStyleClass().add("secondary-button");
            cancelBtn.setOnAction(e -> AsyncRunner.run(() -> {
                networkingApi.rejectRequest(r.getId());
                return null;
            }, v -> loadAll(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

            HBox row = new HBox(10, info, BadgeFactory.statusBadge(r.getStatus()), cancelBtn);
            row.getStyleClass().add("card");
            row.setAlignment(Pos.CENTER_LEFT);
            outgoingBox.getChildren().add(row);
        }
    }

    private void renderDiscover(List<UserSummaryDto> users) {
        discoverBox.getChildren().clear();
        if (users.isEmpty()) {
            discoverBox.getChildren().add(muted("No members found."));
            return;
        }
        for (UserSummaryDto u : users) {
            AvatarView av = new AvatarView(u.getFullName(), u.getProfilePictureUrl(), 40);
            Label name = new Label(u.getFullName());
            name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
            Label meta = new Label((u.getHeadline() != null ? u.getHeadline() : u.getRole()) + " • " + u.getDepartment());
            meta.getStyleClass().add("muted-text");
            VBox info = new VBox(2, name, meta);
            HBox.setHgrow(info, Priority.ALWAYS);

            Button profileBtn = new Button("Profile");
            profileBtn.getStyleClass().add("secondary-button");
            profileBtn.setOnAction(e -> ProfileModal.show(u.getId(), screenManager));

            Button connBtn = new Button("NONE".equals(u.getConnectionStatus()) ? "Connect" : u.getConnectionStatus());
            connBtn.getStyleClass().add("NONE".equals(u.getConnectionStatus()) ? "primary-button" : "secondary-button");
            connBtn.setDisable(!"NONE".equals(u.getConnectionStatus()));
            connBtn.setOnAction(e -> {
                connBtn.setDisable(true);
                AsyncRunner.run(() -> networkingApi.sendRequest(u.getId(), "Hi " + u.getFullName() + ", let's connect!"),
                        res -> loadAll(),
                        err -> {
                            connBtn.setDisable(false);
                            AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                        });
            });

            HBox row = new HBox(10, av, info, BadgeFactory.roleBadge(u.getRole()), profileBtn, connBtn);
            row.getStyleClass().add("card");
            row.setAlignment(Pos.CENTER_LEFT);
            discoverBox.getChildren().add(row);
        }
    }

    private Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted-text");
        return l;
    }
}
