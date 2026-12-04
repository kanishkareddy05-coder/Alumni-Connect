package com.alumniconnect.client.view;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.AppShellView;
import com.alumniconnect.client.app.ScreenManager;
import com.alumniconnect.client.component.AvatarView;
import com.alumniconnect.client.component.BadgeFactory;
import com.alumniconnect.client.component.ProfileModal;
import com.alumniconnect.client.model.UserSummaryDto;
import com.alumniconnect.client.service.NetworkingApiService;
import com.alumniconnect.client.service.ProfileApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class AlumniDirectoryView {

    private final ScreenManager screenManager;
    private final AppShellView shell;
    private final VBox content = new VBox(16);
    private final FlowPane cardsPane = new FlowPane(16, 16);
    private final ProfileApiService profileApi = new ProfileApiService();
    private final NetworkingApiService networkingApi = new NetworkingApiService();

    private final TextField nameFilter = new TextField();
    private final TextField yearFilter = new TextField();
    private final TextField deptFilter = new TextField();
    private final TextField companyFilter = new TextField();
    private final TextField skillFilter = new TextField();

    public AlumniDirectoryView(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.shell = new AppShellView(screenManager, "ALUMNI_DIR", "Alumni Directory", content, true);
        buildLayout();
        search();
    }

    public AppShellView getShell() {
        return shell;
    }

    private void buildLayout() {
        VBox filterCard = new VBox(10);
        filterCard.getStyleClass().add("card");

        Label title = new Label("Discover & Filter Alumni");
        title.getStyleClass().add("section-title");

        nameFilter.setPromptText("Name...");
        yearFilter.setPromptText("Grad Year (e.g. 2019)");
        deptFilter.setPromptText("Department...");
        companyFilter.setPromptText("Company...");
        skillFilter.setPromptText("Skill (e.g. Java)...");

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("primary-button");
        searchBtn.setOnAction(e -> search());

        Button clearBtn = new Button("Reset");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> {
            nameFilter.clear();
            yearFilter.clear();
            deptFilter.clear();
            companyFilter.clear();
            skillFilter.clear();
            search();
        });

        HBox row1 = new HBox(10, nameFilter, yearFilter, deptFilter);
        HBox.setHgrow(nameFilter, Priority.ALWAYS);
        HBox.setHgrow(yearFilter, Priority.ALWAYS);
        HBox.setHgrow(deptFilter, Priority.ALWAYS);

        HBox row2 = new HBox(10, companyFilter, skillFilter, searchBtn, clearBtn);
        HBox.setHgrow(companyFilter, Priority.ALWAYS);
        HBox.setHgrow(skillFilter, Priority.ALWAYS);

        filterCard.getChildren().addAll(title, row1, row2);
        cardsPane.setPrefWrapLength(920);
        content.getChildren().addAll(filterCard, cardsPane);
    }

    private void search() {
        Integer year = null;
        if (!yearFilter.getText().isBlank()) {
            try {
                year = Integer.parseInt(yearFilter.getText().trim());
            } catch (NumberFormatException ex) {
                AlertUtils.showError("Invalid Filter", "Graduation year must be a valid number.");
                return;
            }
        }
        final Integer gradYear = year;
        shell.setLoading(true);
        AsyncRunner.run(() -> profileApi.searchAlumni(
                        nameFilter.getText(), gradYear, deptFilter.getText(), companyFilter.getText(), skillFilter.getText()),
                this::renderCards,
                err -> {
                    shell.setLoading(false);
                    AlertUtils.showError("Search Failed", AsyncRunner.extractMessage(err));
                });
    }

    private void renderCards(List<UserSummaryDto> alumni) {
        shell.setLoading(false);
        cardsPane.getChildren().clear();
        if (alumni.isEmpty()) {
            Label empty = new Label("No alumni matched your search filters.");
            empty.getStyleClass().add("muted-text");
            cardsPane.getChildren().add(empty);
            return;
        }
        for (UserSummaryDto a : alumni) {
            cardsPane.getChildren().add(buildCard(a));
        }
    }

    private VBox buildCard(UserSummaryDto a) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPrefWidth(295);
        card.setMinWidth(275);

        AvatarView av = new AvatarView(a.getFullName(), a.getProfilePictureUrl(), 48);
        Label name = new Label(a.getFullName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #0F2544;");
        name.setWrapText(true);

        Label headline = new Label(a.getHeadline() != null ? a.getHeadline() : "Alumni");
        headline.setWrapText(true);
        headline.setStyle("-fx-text-fill: #334155; -fx-font-size: 12.5px;");

        HBox top = new HBox(12, av, new VBox(3, name, headline));
        top.setAlignment(Pos.CENTER_LEFT);

        HBox badges = new HBox(6, BadgeFactory.verificationBadge(a.getAlumniVerificationStatus()));
        if (a.isAvailableForMentorship()) {
            Label mentorBadge = new Label("Mentor");
            mentorBadge.getStyleClass().add("badge-info");
            badges.getChildren().add(mentorBadge);
        }

        Label meta = new Label(a.getDepartment() + " • Class of " + a.getGraduationYear()
                + (a.getLocation() != null ? " • " + a.getLocation() : ""));
        meta.getStyleClass().add("muted-text");
        meta.setWrapText(true);

        Label skills = new Label(a.getSkills() != null ? "Skills: " + a.getSkills() : "Skills: Not specified");
        skills.getStyleClass().add("muted-text");
        skills.setWrapText(true);

        Button viewBtn = new Button("Profile");
        viewBtn.getStyleClass().add("secondary-button");
        viewBtn.setOnAction(e -> ProfileModal.show(a.getId(), screenManager));

        Button msgBtn = new Button("Message");
        msgBtn.getStyleClass().add("secondary-button");
        msgBtn.setOnAction(e -> screenManager.showMessaging(a.getId()));

        HBox actions = new HBox(8, viewBtn);

        boolean isSelf = a.getId().equals(AppSession.getInstance().getUserId());
        if (!isSelf) {
            Button connBtn = new Button(switch (a.getConnectionStatus() != null ? a.getConnectionStatus() : "NONE") {
                case "CONNECTED" -> "Connected";
                case "SENT_PENDING" -> "Requested";
                case "RECEIVED_PENDING" -> "Pending";
                default -> "Connect";
            });
            connBtn.getStyleClass().add("NONE".equals(a.getConnectionStatus()) ? "primary-button" : "secondary-button");
            connBtn.setDisable(!"NONE".equals(a.getConnectionStatus()));
            connBtn.setOnAction(e -> {
                connBtn.setDisable(true);
                AsyncRunner.run(() -> networkingApi.sendRequest(a.getId(),
                                "Hi " + a.getFullName() + ", let's connect on AlumniConnect!"),
                        req -> {
                            connBtn.setText("Requested");
                            AlertUtils.showInfo("Request Sent", "Connection request sent to " + a.getFullName());
                        },
                        err -> {
                            connBtn.setDisable(false);
                            AlertUtils.showError("Error", AsyncRunner.extractMessage(err));
                        });
            });
            actions.getChildren().addAll(connBtn, msgBtn);
        }

        card.getChildren().addAll(top, badges, meta, skills, actions);
        return card;
    }
}
