package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.component.ReportDialog;
import com.alumniconnect.client.model.DiscussionDto;
import com.alumniconnect.client.model.DiscussionReplyDto;
import com.alumniconnect.client.service.DiscussionApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class ForumView {

    private static final List<String> CATEGORIES = List.of(
            "CAREER_GUIDANCE",
            "PLACEMENT_PREPARATION",
            "TECHNICAL_DISCUSSIONS",
            "HIGHER_EDUCATION",
            "ALUMNI_EXPERIENCES",
            "INTERNSHIPS_AND_JOBS"
    );

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(16);
    private final VBox listContainer = new VBox(12);
    private final DiscussionApiService discussionApi = new DiscussionApiService();

    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final TextField queryField = new TextField();

    public ForumView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "FORUM", "Discussion Forum", content, true);
        showTopicsList();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void showTopicsList() {
        content.getChildren().clear();

        VBox filterCard = new VBox(10);
        filterCard.getStyleClass().add("card");

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label heading = new Label("Community Q&A & Discussions");
        heading.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newTopicBtn = new Button("+ Start Discussion");
        newTopicBtn.getStyleClass().add("accent-button");
        newTopicBtn.setOnAction(e -> openNewTopicModal());
        headerRow.getChildren().addAll(heading, spacer, newTopicBtn);

        categoryFilter.getItems().clear();
        categoryFilter.getItems().add("ALL");
        categoryFilter.getItems().addAll(CATEGORIES);
        categoryFilter.getSelectionModel().select("ALL");

        queryField.setPromptText("Search discussion topics or questions...");
        HBox.setHgrow(queryField, Priority.ALWAYS);
        queryField.setOnAction(e -> loadDiscussions());

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("primary-button");
        searchBtn.setOnAction(e -> loadDiscussions());

        Button resetBtn = new Button("Reset");
        resetBtn.getStyleClass().add("secondary-button");
        resetBtn.setOnAction(e -> {
            categoryFilter.getSelectionModel().select("ALL");
            queryField.clear();
            loadDiscussions();
        });

        HBox filterRow = new HBox(10, categoryFilter, queryField, searchBtn, resetBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        filterCard.getChildren().addAll(headerRow, filterRow);
        content.getChildren().addAll(filterCard, listContainer);
        loadDiscussions();
    }

    private void loadDiscussions() {
        shell.setLoading(true);
        String cat = categoryFilter.getValue();
        String query = queryField.getText();
        AsyncRunner.run(() -> discussionApi.searchDiscussions(cat, query),
                this::renderTopics,
                err -> {
                    shell.setLoading(false);
                    AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                });
    }

    private void renderTopics(List<DiscussionDto> discussions) {
        shell.setLoading(false);
        listContainer.getChildren().clear();
        if (discussions.isEmpty()) {
            Label empty = new Label("No discussions found. Start a new topic to ask a question or share insights!");
            empty.getStyleClass().add("muted-text");
            listContainer.getChildren().add(empty);
            return;
        }
        for (DiscussionDto d : discussions) {
            listContainer.getChildren().add(buildTopicCard(d));
        }
    }

    private VBox buildTopicCard(DiscussionDto d) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label catBadge = new Label(formatCategory(d.getCategory()));
        catBadge.getStyleClass().add("badge-info");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label replyBadge = new Label(d.getReplyCount() + (d.getReplyCount() == 1 ? " Reply" : " Replies"));
        replyBadge.getStyleClass().add("muted-text");

        HBox topRow = new HBox(8, catBadge, spacer, replyBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLbl = new Label(d.getTitle());
        titleLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F2544; -fx-cursor: hand;");
        titleLbl.setWrapText(true);
        titleLbl.setOnMouseClicked(e -> openThread(d.getId()));

        Label bodyPreview = new Label(d.getContent());
        bodyPreview.setWrapText(true);
        bodyPreview.setMaxHeight(60);

        Hyperlink authorLink = new Hyperlink(d.getAuthorName());
        authorLink.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544; -fx-padding: 0;");
        authorLink.setOnAction(e -> ProfileModal.show(d.getAuthorId(), screenManager));

        Label meta = new Label(" • " + AlertUtils.formatDateTime(d.getCreatedAt()));
        meta.getStyleClass().add("muted-text");

        HBox authorRow = new HBox(6, new Label("Started by"), authorLink, BadgeFactory.roleBadge(d.getAuthorRole()), meta);
        authorRow.setAlignment(Pos.CENTER_LEFT);

        Button openBtn = new Button("Open Thread");
        openBtn.getStyleClass().add("primary-button");
        openBtn.setOnAction(e -> openThread(d.getId()));

        Region s2 = new Region();
        HBox.setHgrow(s2, Priority.ALWAYS);

        HBox actions = new HBox(8, openBtn, s2);
        actions.setAlignment(Pos.CENTER_LEFT);

        boolean canDelete = d.getAuthorId().equals(AppSession.getInstance().getUserId())
                || "ADMIN".equals(AppSession.getInstance().getRole());
        if (canDelete) {
            Button deleteBtn = new Button("Delete");
            deleteBtn.getStyleClass().add("danger-button");
            deleteBtn.setOnAction(e -> {
                if (AlertUtils.confirm("Delete Discussion", "Delete discussion '" + d.getTitle() + "'?")) {
                    AsyncRunner.run(() -> {
                        discussionApi.deleteDiscussion(d.getId());
                        return null;
                    }, v -> loadDiscussions(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                }
            });
            actions.getChildren().add(deleteBtn);
        }

        Button reportBtn = new Button("Report");
        reportBtn.getStyleClass().add("secondary-button");
        reportBtn.setOnAction(e -> ReportDialog.show("DISCUSSION", d.getId(), "discussion: " + d.getTitle()));
        actions.getChildren().add(reportBtn);

        card.getChildren().addAll(topRow, titleLbl, bodyPreview, authorRow, actions);
        return card;
    }

    private void openThread(Long discussionId) {
        shell.setLoading(true);
        AsyncRunner.run(() -> discussionApi.getDiscussion(discussionId),
                this::renderThreadView,
                err -> {
                    shell.setLoading(false);
                    AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                });
    }

    private void renderThreadView(DiscussionDto d) {
        shell.setLoading(false);
        content.getChildren().clear();

        Button backBtn = new Button("← Back to Discussions");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> showTopicsList());

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Thread");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> openThread(d.getId()));

        HBox topNav = new HBox(10, backBtn, topSpacer, refreshBtn);
        topNav.setAlignment(Pos.CENTER_LEFT);

        // Main question card
        VBox topicCard = new VBox(12);
        topicCard.getStyleClass().add("card");

        Label catBadge = new Label(formatCategory(d.getCategory()));
        catBadge.getStyleClass().add("badge-info");

        Label titleLbl = new Label(d.getTitle());
        titleLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");
        titleLbl.setWrapText(true);

        Hyperlink authorLink = new Hyperlink(d.getAuthorName());
        authorLink.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544; -fx-padding: 0;");
        authorLink.setOnAction(e -> ProfileModal.show(d.getAuthorId(), screenManager));

        Label timeLbl = new Label(" • " + AlertUtils.formatDateTime(d.getCreatedAt()));
        timeLbl.getStyleClass().add("muted-text");

        HBox authorBar = new HBox(8, authorLink, BadgeFactory.roleBadge(d.getAuthorRole()), timeLbl);
        authorBar.setAlignment(Pos.CENTER_LEFT);

        Label bodyLbl = new Label(d.getContent());
        bodyLbl.setWrapText(true);
        bodyLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #1E293B;");

        HBox topicActions = new HBox(8);
        boolean canDelete = d.getAuthorId().equals(AppSession.getInstance().getUserId())
                || "ADMIN".equals(AppSession.getInstance().getRole());
        if (canDelete) {
            Button delBtn = new Button("Delete Discussion");
            delBtn.getStyleClass().add("danger-button");
            delBtn.setOnAction(e -> {
                if (AlertUtils.confirm("Delete Discussion", "Delete this discussion thread?")) {
                    AsyncRunner.run(() -> {
                        discussionApi.deleteDiscussion(d.getId());
                        return null;
                    }, v -> showTopicsList(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                }
            });
            topicActions.getChildren().add(delBtn);
        }

        Button reportTopicBtn = new Button("Report Topic");
        reportTopicBtn.getStyleClass().add("secondary-button");
        reportTopicBtn.setOnAction(e -> ReportDialog.show("DISCUSSION", d.getId(), "discussion: " + d.getTitle()));
        topicActions.getChildren().add(reportTopicBtn);

        topicCard.getChildren().addAll(catBadge, titleLbl, authorBar, new Separator(), bodyLbl, topicActions);

        // Replies section
        VBox repliesCard = new VBox(12);
        repliesCard.getStyleClass().add("card");

        Label repliesTitle = new Label("Replies (" + d.getReplies().size() + ")");
        repliesTitle.getStyleClass().add("section-title");
        repliesCard.getChildren().add(repliesTitle);

        if (d.getReplies().isEmpty()) {
            Label empty = new Label("No replies yet. Be the first to contribute an answer!");
            empty.getStyleClass().add("muted-text");
            repliesCard.getChildren().add(empty);
        } else {
            for (DiscussionReplyDto r : d.getReplies()) {
                repliesCard.getChildren().add(buildReplyRow(r));
            }
        }

        // Reply composer
        VBox replyComposer = new VBox(10);
        replyComposer.getStyleClass().add("card");
        Label composerTitle = new Label("Post a Reply");
        composerTitle.getStyleClass().add("section-title");

        TextArea replyArea = new TextArea();
        replyArea.setPromptText("Share your advice, guidance, or follow-up question...");
        replyArea.setPrefRowCount(3);

        Button postReplyBtn = new Button("Submit Reply");
        postReplyBtn.getStyleClass().add("accent-button");
        postReplyBtn.setOnAction(e -> {
            if (replyArea.getText().isBlank()) {
                AlertUtils.showError("Validation", "Please write a reply before submitting.");
                return;
            }
            postReplyBtn.setDisable(true);
            AsyncRunner.run(() -> discussionApi.addReply(d.getId(), replyArea.getText().trim()),
                    res -> openThread(d.getId()),
                    err -> {
                        postReplyBtn.setDisable(false);
                        AlertUtils.showError("Reply Failed", AsyncRunner.extractMessage(err));
                    });
        });

        replyComposer.getChildren().addAll(composerTitle, replyArea, postReplyBtn);
        content.getChildren().addAll(topNav, topicCard, repliesCard, replyComposer);
    }

    private VBox buildReplyRow(DiscussionReplyDto r) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-border-color: #E2E8F0; -fx-border-radius: 8;");

        Hyperlink authorLink = new Hyperlink(r.getAuthorName());
        authorLink.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F2544; -fx-padding: 0;");
        authorLink.setOnAction(e -> ProfileModal.show(r.getAuthorId(), screenManager));

        Label timeLbl = new Label(" • " + AlertUtils.formatDateTime(r.getCreatedAt()));
        timeLbl.getStyleClass().add("muted-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button reportReplyBtn = new Button("Report");
        reportReplyBtn.getStyleClass().add("secondary-button");
        reportReplyBtn.setStyle("-fx-padding: 4 10; -fx-font-size: 11px;");
        reportReplyBtn.setOnAction(e -> ReportDialog.show("DISCUSSION_REPLY", r.getId(), "reply by " + r.getAuthorName()));

        HBox header = new HBox(8, authorLink, BadgeFactory.roleBadge(r.getAuthorRole()), timeLbl, spacer, reportReplyBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        Label body = new Label(r.getContent());
        body.setWrapText(true);

        box.getChildren().addAll(header, body);
        return box;
    }

    private void openNewTopicModal() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Start a New Discussion Topic");

        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll(CATEGORIES);
        catBox.getSelectionModel().selectFirst();
        catBox.setMaxWidth(Double.MAX_VALUE);

        TextField titleField = new TextField();
        titleField.setPromptText("Enter a clear discussion title or question...");

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Provide background context or details for the community...");
        contentArea.setPrefRowCount(5);

        Button submitBtn = new Button("Publish Discussion");
        submitBtn.getStyleClass().add("accent-button");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> stage.close());

        submitBtn.setOnAction(e -> {
            if (titleField.getText().isBlank() || contentArea.getText().isBlank()) {
                AlertUtils.showError("Validation", "Title and details are required.");
                return;
            }
            submitBtn.setDisable(true);
            AsyncRunner.run(() -> discussionApi.createDiscussion(
                            catBox.getValue(), titleField.getText().trim(), contentArea.getText().trim()),
                    created -> {
                        stage.close();
                        openThread(created.getId());
                    },
                    err -> {
                        submitBtn.setDisable(false);
                        AlertUtils.showError("Create Failed", AsyncRunner.extractMessage(err));
                    });
        });

        VBox root = new VBox(12,
                new Label("Category *"), catBox,
                new Label("Topic Title *"), titleField,
                new Label("Question / Content *"), contentArea,
                new HBox(10, cancelBtn, submitBtn));
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 520, 420);
        if (getClass().getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/styles/alumniconnect.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.showAndWait();
    }

    private static String formatCategory(String cat) {
        return cat != null ? cat.replace('_', ' ') : "GENERAL";
    }
}
