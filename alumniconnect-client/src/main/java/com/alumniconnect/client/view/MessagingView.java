package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.model.ConversationSummaryDto;
import com.alumniconnect.client.model.MessageDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.MessageApiService;
import com.alumniconnect.client.service.ProfileApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

public class MessagingView {

    private final AppShellView shell;
    private final BorderPane rootPane = new BorderPane();
    private final VBox conversationListBox = new VBox(6);
    private final VBox messagesBox = new VBox(10);
    private final ScrollPane messagesScroll = new ScrollPane(messagesBox);
    private final Label activePartnerLabel = new Label("Select a conversation or start a new chat");
    private final TextField inputField = new TextField();
    private final Button sendBtn = new Button("Send");

    private final MessageApiService messageApi = new MessageApiService();
    private final ProfileApiService profileApi = new ProfileApiService();

    private Long activePartnerId;
    private Timeline refreshTimeline;

    public MessagingView(ScreenManager screenManager, Long initialPartnerId) {
        this.activePartnerId = initialPartnerId;
        this.shell = new AppShellView(screenManager, "MESSAGES", "Private Messaging", rootPane, false);
        buildLayout();
        loadConversations();
        if (initialPartnerId != null) {
            openConversation(initialPartnerId, "Chat");
        }
        startAutoRefresh();
    }

    public AppShellView getShell() {
        return shell;
    }

    public void stopAutoRefresh() {
        if (refreshTimeline != null) {
            refreshTimeline.stop();
        }
    }

    private void startAutoRefresh() {
        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            loadConversations();
            if (activePartnerId != null) {
                refreshMessagesSilently();
            }
            shell.refreshBadges();
        }));
        refreshTimeline.setCycleCount(Timeline.INDEFINITE);
        refreshTimeline.play();
    }

    private void buildLayout() {
        // Left: conversations list + new chat picker
        VBox leftPane = new VBox(10);
        leftPane.setPrefWidth(300);
        leftPane.setMinWidth(270);
        leftPane.setPadding(new Insets(16));
        leftPane.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 1 0 0;");

        Label convHeader = new Label("Conversations");
        convHeader.getStyleClass().add("section-title");

        TextField userSearchField = new TextField();
        userSearchField.setPromptText("Find member to message...");
        Button findBtn = new Button("Chat");
        findBtn.getStyleClass().add("primary-button");
        findBtn.setOnAction(e -> openNewChatPicker(userSearchField.getText()));
        HBox newChatRow = new HBox(6, userSearchField, findBtn);
        HBox.setHgrow(userSearchField, Priority.ALWAYS);

        ScrollPane leftScroll = new ScrollPane(conversationListBox);
        leftScroll.setFitToWidth(true);
        VBox.setVgrow(leftScroll, Priority.ALWAYS);

        leftPane.getChildren().addAll(convHeader, newChatRow, new Separator(), leftScroll);
        rootPane.setLeft(leftPane);

        // Right: chat area
        VBox rightPane = new VBox();
        rightPane.setStyle("-fx-background-color: #F3F6F9;");

        HBox chatHeader = new HBox(10);
        chatHeader.setPadding(new Insets(14, 20, 14, 20));
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");
        activePartnerLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");
        chatHeader.getChildren().add(activePartnerLabel);

        messagesBox.setPadding(new Insets(16));
        messagesScroll.setFitToWidth(true);
        VBox.setVgrow(messagesScroll, Priority.ALWAYS);

        inputField.setPromptText("Write a private message...");
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputField.setDisable(activePartnerId == null);
        sendBtn.getStyleClass().add("accent-button");
        sendBtn.setDisable(activePartnerId == null);

        Runnable sendAction = () -> {
            if (activePartnerId == null || inputField.getText().isBlank()) return;
            String text = inputField.getText().trim();
            inputField.clear();
            AsyncRunner.run(() -> messageApi.sendMessage(activePartnerId, text),
                    msg -> {
                        refreshMessagesSilently();
                        loadConversations();
                    },
                    err -> AlertUtils.showError("Send Failed", AsyncRunner.extractMessage(err)));
        };
        sendBtn.setOnAction(e -> sendAction.run());
        inputField.setOnAction(e -> sendAction.run());

        HBox inputBar = new HBox(10, inputField, sendBtn);
        inputBar.setPadding(new Insets(12, 18, 12, 18));
        inputBar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        rightPane.getChildren().addAll(chatHeader, messagesScroll, inputBar);
        rootPane.setCenter(rightPane);
    }

    private void loadConversations() {
        AsyncRunner.run(messageApi::getConversations, this::renderConversations, err -> {});
    }

    private void renderConversations(List<ConversationSummaryDto> convs) {
        conversationListBox.getChildren().clear();
        if (convs.isEmpty()) {
            Label empty = new Label("No conversations yet. Search a member above to start messaging.");
            empty.getStyleClass().add("muted-text");
            empty.setWrapText(true);
            conversationListBox.getChildren().add(empty);
            return;
        }
        for (ConversationSummaryDto c : convs) {
            if (c.getPartnerId().equals(activePartnerId)) {
                activePartnerLabel.setText(c.getPartnerName() + " (" + c.getPartnerRole() + ")");
            }
            AvatarView av = new AvatarView(c.getPartnerName(), c.getPartnerProfilePictureUrl(), 36);
            Label name = new Label(c.getPartnerName());
            name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544;");
            Label preview = new Label(c.getLastMessage() != null ? c.getLastMessage() : "");
            preview.getStyleClass().add("muted-text");
            preview.setMaxWidth(170);

            VBox info = new VBox(2, name, preview);
            HBox.setHgrow(info, Priority.ALWAYS);

            HBox row = new HBox(10, av, info);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(9));
            boolean selected = c.getPartnerId().equals(activePartnerId);
            row.setStyle("-fx-background-radius: 8; -fx-cursor: hand; -fx-background-color: "
                    + (selected ? "#DBEAFE;" : "#F8FAFC;"));

            if (c.getUnreadCount() > 0) {
                Label badge = new Label(String.valueOf(c.getUnreadCount()));
                badge.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 10; -fx-font-size: 11px;");
                row.getChildren().add(badge);
            }

            row.setOnMouseClicked(e -> openConversation(c.getPartnerId(), c.getPartnerName() + " (" + c.getPartnerRole() + ")"));
            conversationListBox.getChildren().add(row);
        }
    }

    private void openConversation(Long partnerId, String displayLabel) {
        this.activePartnerId = partnerId;
        activePartnerLabel.setText(displayLabel);
        inputField.setDisable(false);
        sendBtn.setDisable(false);
        refreshMessagesSilently();
        loadConversations();
    }

    private void refreshMessagesSilently() {
        if (activePartnerId == null) return;
        AsyncRunner.run(() -> messageApi.getConversation(activePartnerId), msgs -> {
            renderMessages(msgs);
            shell.refreshBadges();
        }, err -> {});
    }

    private void renderMessages(List<MessageDto> msgs) {
        messagesBox.getChildren().clear();
        Long myId = AppSession.getInstance().getUserId();
        if (msgs.isEmpty()) {
            Label empty = new Label("No messages yet. Say hello!");
            empty.getStyleClass().add("muted-text");
            messagesBox.getChildren().add(empty);
            return;
        }
        for (MessageDto m : msgs) {
            boolean isMine = m.getSenderId().equals(myId);
            Label textLbl = new Label(m.getContent());
            textLbl.setWrapText(true);
            textLbl.setMaxWidth(440);
            textLbl.setStyle(isMine ? "-fx-text-fill: white;" : "-fx-text-fill: #1E293B;");

            Label timeLbl = new Label(AlertUtils.formatDateTime(m.getCreatedAt()) + (isMine && m.isRead() ? " • Read" : ""));
            timeLbl.setStyle("-fx-font-size: 10.5px; -fx-text-fill: " + (isMine ? "#CBD5E1;" : "#64748B;"));

            VBox bubble = new VBox(4, textLbl, timeLbl);
            bubble.getStyleClass().add(isMine ? "message-bubble-sent" : "message-bubble-received");

            HBox wrapper = new HBox(bubble);
            wrapper.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            messagesBox.getChildren().add(wrapper);
        }
        messagesScroll.setVvalue(1.0);
    }

    private void openNewChatPicker(String query) {
        AsyncRunner.run(() -> profileApi.searchUsers(query), users -> {
            if (users.isEmpty()) {
                AlertUtils.showInfo("No Members Found", "No active users matched '" + query + "'.");
                return;
            }
            ListView<UserSummaryDto> listView = new ListView<>();
            listView.getItems().addAll(users);
            listView.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(UserSummaryDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getFullName() + " (" + item.getRole() + " • " + item.getDepartment() + ")");
                }
            });
            Dialog<UserSummaryDto> customDialog = new Dialog<>();
            customDialog.setTitle("Start New Conversation");
            customDialog.setHeaderText("Select a member to message");
            customDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            customDialog.getDialogPane().setContent(listView);
            customDialog.setResultConverter(btn -> btn == ButtonType.OK ? listView.getSelectionModel().getSelectedItem() : null);
            customDialog.showAndWait().ifPresent(selected ->
                    openConversation(selected.getId(), selected.getFullName() + " (" + selected.getRole() + ")"));
        }, err -> AlertUtils.showError("Search Failed", AsyncRunner.extractMessage(err)));
    }
}
