package com.alumniconnect.client.app;

import com.alumniconnect.client.component.NavigationSidebar;
import com.alumniconnect.client.service.MessageApiService;
import com.alumniconnect.client.service.NotificationApiService;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class AppShellView extends BorderPane {

    private final NavigationSidebar sidebar;
    private final Label titleLabel;
    private final ProgressIndicator loadingIndicator;
    private final ScrollPane scrollPane;
    private final HBox topBar;

    public AppShellView(ScreenManager screenManager, String activeNavKey, String pageTitle, Node content, boolean wrapInScroll) {
        this.sidebar = new NavigationSidebar(screenManager, activeNavKey);
        setLeft(sidebar);

        titleLabel = new Label(pageTitle);
        titleLabel.getStyleClass().add("page-title");

        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(20, 20);
        loadingIndicator.setMaxSize(20, 20);
        loadingIndicator.setVisible(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label roleChip = new Label(AppSession.getInstance().getRole());
        roleChip.getStyleClass().add("badge-info");

        topBar = new HBox(12, titleLabel, spacer, loadingIndicator, roleChip);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        BorderPane centerContainer = new BorderPane();
        centerContainer.setTop(topBar);

        if (wrapInScroll) {
            scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setPadding(new Insets(20, 24, 24, 24));
            centerContainer.setCenter(scrollPane);
        } else {
            scrollPane = null;
            centerContainer.setCenter(content);
        }

        setCenter(centerContainer);
        refreshBadges();
    }

    public void setLoading(boolean loading) {
        loadingIndicator.setVisible(loading);
    }

    public void refreshBadges() {
        MessageApiService msgApi = new MessageApiService();
        NotificationApiService notifApi = new NotificationApiService();
        AsyncRunner.run(() -> new long[]{msgApi.getUnreadCount(), notifApi.getUnreadCount()},
                counts -> sidebar.updateBadges(counts[0], counts[1]),
                err -> {});
    }
}
