package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.component.ReportDialog;
import com.alumniconnect.client.model.PostCommentDto;
import com.alumniconnect.client.model.PostDto;
import com.alumniconnect.client.service.PostApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class FeedView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(16);
    private final VBox feedList = new VBox(14);
    private final PostApiService postApi = new PostApiService();

    public FeedView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "FEED", "Professional Updates Feed", content, true);
        buildComposerIfAllowed();
        content.getChildren().add(feedList);
        loadFeed();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildComposerIfAllowed() {
        String role = AppSession.getInstance().getRole();
        if (!"ALUMNI".equals(role) && !"ADMIN".equals(role)) {
            return;
        }
        VBox composer = new VBox(10);
        composer.getStyleClass().add("card");

        Label hdr = new Label("Share a Professional Update");
        hdr.getStyleClass().add("section-title");

        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll("JOB_ANNOUNCEMENT", "CAREER_ACHIEVEMENT", "INTERNSHIP", "CERTIFICATION", "MILESTONE", "MENTORSHIP", "GENERAL");
        catBox.getSelectionModel().selectFirst();

        TextField titleField = new TextField();
        titleField.setPromptText("Headline / Title (optional)");
        HBox.setHgrow(titleField, Priority.ALWAYS);

        TextArea bodyArea = new TextArea();
        bodyArea.setPromptText("Share career milestones, mentorship availability, certifications, or opportunities...");
        bodyArea.setPrefRowCount(3);

        Button publishBtn = new Button("Publish Update");
        publishBtn.getStyleClass().add("accent-button");
        publishBtn.setOnAction(e -> {
            if (bodyArea.getText().isBlank()) {
                AlertUtils.showError("Validation", "Please write content for your update.");
                return;
            }
            publishBtn.setDisable(true);
            AsyncRunner.run(() -> postApi.createPost(catBox.getValue(), titleField.getText().trim(), bodyArea.getText().trim()),
                    res -> {
                        publishBtn.setDisable(false);
                        titleField.clear();
                        bodyArea.clear();
                        loadFeed();
                    },
                    err -> {
                        publishBtn.setDisable(false);
                        AlertUtils.showError("Publish Failed", AsyncRunner.extractMessage(err));
                    });
        });

        HBox top = new HBox(10, catBox, titleField);
        composer.getChildren().addAll(hdr, top, bodyArea, publishBtn);
        content.getChildren().add(composer);
    }

    private void loadFeed() {
        shell.setLoading(true);
        AsyncRunner.run(postApi::getFeed, this::renderFeed, err -> {
            shell.setLoading(false);
            AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
        });
    }

    private void renderFeed(List<PostDto> posts) {
        shell.setLoading(false);
        feedList.getChildren().clear();
        if (posts.isEmpty()) {
            Label empty = new Label("No professional updates have been posted yet.");
            empty.getStyleClass().add("muted-text");
            feedList.getChildren().add(empty);
            return;
        }
        for (PostDto p : posts) {
            feedList.getChildren().add(buildPostCard(p));
        }
    }

    private VBox buildPostCard(PostDto p) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        AvatarView av = new AvatarView(p.getAuthorName(), null, 42);
        Hyperlink authorLink = new Hyperlink(p.getAuthorName());
        authorLink.setStyle("-fx-font-weight: bold; -fx-font-size: 14.5px; -fx-text-fill: #0F2544; -fx-padding: 0;");
        authorLink.setOnAction(e -> ProfileModal.show(p.getAuthorId(), screenManager));

        Label meta = new Label((p.getAuthorHeadline() != null ? p.getAuthorHeadline() : p.getAuthorRole())
                + " • " + AlertUtils.formatDateTime(p.getCreatedAt()));
        meta.getStyleClass().add("muted-text");

        VBox authorBox = new VBox(2, authorLink, meta);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label catBadge = new Label(p.getCategory().replace('_', ' '));
        catBadge.getStyleClass().add("badge-info");

        HBox header = new HBox(10, av, authorBox, spacer,
                BadgeFactory.verificationBadge(p.getAuthorVerificationStatus()), catBadge);
        header.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().add(header);

        if (p.getTitle() != null && !p.getTitle().isBlank()) {
            Label titleLbl = new Label(p.getTitle());
            titleLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F2544;");
            titleLbl.setWrapText(true);
            card.getChildren().add(titleLbl);
        }

        Label bodyLbl = new Label(p.getContent());
        bodyLbl.setWrapText(true);
        card.getChildren().add(bodyLbl);

        // Action bar
        Button likeBtn = new Button((p.isLikedByCurrentUser() ? "♥ Liked (" : "♡ Like (") + p.getLikeCount() + ")");
        likeBtn.getStyleClass().add(p.isLikedByCurrentUser() ? "accent-button" : "secondary-button");
        likeBtn.setOnAction(e -> AsyncRunner.run(() -> postApi.toggleLike(p.getId()),
                updated -> loadFeed(),
                err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err))));

        Label commentCountLbl = new Label(p.getCommentCount() + " Comment(s)");
        commentCountLbl.getStyleClass().add("muted-text");

        Region s2 = new Region();
        HBox.setHgrow(s2, Priority.ALWAYS);

        HBox actionBar = new HBox(10, likeBtn, commentCountLbl, s2);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        boolean canDelete = p.getAuthorId().equals(AppSession.getInstance().getUserId())
                || "ADMIN".equals(AppSession.getInstance().getRole());
        if (canDelete) {
            Button delBtn = new Button("Delete");
            delBtn.getStyleClass().add("danger-button");
            delBtn.setOnAction(e -> {
                if (AlertUtils.confirm("Delete Post", "Delete this post permanently?")) {
                    AsyncRunner.run(() -> {
                        postApi.deletePost(p.getId());
                        return null;
                    }, v -> loadFeed(), err -> AlertUtils.showError("Error", AsyncRunner.extractMessage(err)));
                }
            });
            actionBar.getChildren().add(delBtn);
        }

        Button reportBtn = new Button("Report");
        reportBtn.getStyleClass().add("secondary-button");
        reportBtn.setOnAction(e -> ReportDialog.show("POST", p.getId(), "post by " + p.getAuthorName()));
        actionBar.getChildren().add(reportBtn);

        card.getChildren().addAll(new Separator(), actionBar);

        // Comments section
        VBox commentsBox = new VBox(6);
        commentsBox.setPadding(new Insets(4, 0, 0, 12));
        for (PostCommentDto c : p.getComments()) {
            Label cLbl = new Label(c.getAuthorName() + ": " + c.getContent());
            cLbl.setWrapText(true);
            cLbl.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 6 10; -fx-background-radius: 6;");
            commentsBox.getChildren().add(cLbl);
        }

        TextField commentInput = new TextField();
        commentInput.setPromptText("Write a comment...");
        HBox.setHgrow(commentInput, Priority.ALWAYS);
        Button sendCommentBtn = new Button("Comment");
        sendCommentBtn.getStyleClass().add("secondary-button");
        sendCommentBtn.setOnAction(e -> {
            if (commentInput.getText().isBlank()) return;
            sendCommentBtn.setDisable(true);
            AsyncRunner.run(() -> postApi.addComment(p.getId(), commentInput.getText().trim()),
                    c -> loadFeed(),
                    err -> {
                        sendCommentBtn.setDisable(false);
                        AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                    });
        });

        HBox addCommentRow = new HBox(8, commentInput, sendCommentBtn);
        card.getChildren().addAll(commentsBox, addCommentRow);
        return card;
    }
}
