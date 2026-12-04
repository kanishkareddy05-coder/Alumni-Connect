package com.alumniconnect.client.component;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.app.ScreenManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

public class NavigationSidebar extends VBox {

    private final ScreenManager screenManager;
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    private Button messagesBtn;
    private Button notificationsBtn;

    public NavigationSidebar(ScreenManager screenManager, String activeKey) {
        this.screenManager = screenManager;
        getStyleClass().add("navy-sidebar");
        setPrefWidth(235);
        setMinWidth(235);
        setSpacing(6);

        Label brand = new Label("AlumniConnect");
        brand.getStyleClass().add("brand-title");
        Label tagline = new Label("Academic & Career Network");
        tagline.getStyleClass().add("brand-subtitle");
        VBox brandBox = new VBox(2, brand, tagline);
        brandBox.setPadding(new Insets(0, 0, 12, 6));

        Separator topSep = new Separator();
        topSep.setOpacity(0.2);

        String role = AppSession.getInstance().getRole();
        VBox menuBox = new VBox(4);

        addNav(menuBox, "DASHBOARD", "Dashboard", () -> screenManager.showDashboard());
        addNav(menuBox, "PROFILE", "My Profile", () -> screenManager.showProfile());
        addNav(menuBox, "ALUMNI_DIR", "Alumni Directory", () -> screenManager.showAlumniDirectory());
        addNav(menuBox, "CONNECTIONS", "Connections", () -> screenManager.showConnections());
        addNav(menuBox, "JOBS", "Job Opportunities", () -> screenManager.showJobs());
        addNav(menuBox, "FEED", "Updates Feed", () -> screenManager.showFeed());
        messagesBtn = addNav(menuBox, "MESSAGES", "Messaging", () -> screenManager.showMessaging(null));
        addNav(menuBox, "FORUM", "Discussion Forum", () -> screenManager.showForum());
        notificationsBtn = addNav(menuBox, "NOTIFICATIONS", "Notifications", () -> screenManager.showNotifications());

        if ("ADMIN".equals(role)) {
            addNav(menuBox, "ADMIN_USERS", "Admin Management", () -> screenManager.showAdminManagement());
        }

        setActive(activeKey);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Separator bottomSep = new Separator();
        bottomSep.setOpacity(0.2);

        Label userName = new Label(AppSession.getInstance().getFullName());
        userName.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        userName.setWrapText(true);

        Label userRole = new Label(role + " • " + AppSession.getInstance().getDepartment());
        userRole.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");
        userRole.setWrapText(true);

        Button logoutBtn = new Button("Sign Out");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle("-fx-background-color: #1E3A5F; -fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 8 12; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> screenManager.logout());

        VBox footer = new VBox(6, bottomSep, userName, userRole, logoutBtn);
        footer.setPadding(new Insets(8, 4, 4, 4));
        footer.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(brandBox, topSep, menuBox, spacer, footer);
    }

    private Button addNav(VBox container, String key, String label, Runnable action) {
        Button btn = new Button(label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(e -> action.run());
        navButtons.put(key, btn);
        container.getChildren().add(btn);
        return btn;
    }

    public void setActive(String key) {
        navButtons.forEach((k, btn) -> {
            btn.getStyleClass().removeAll("nav-button", "nav-button-active");
            btn.getStyleClass().add(k.equals(key) ? "nav-button-active" : "nav-button");
        });
    }

    public void updateBadges(long unreadMessages, long unreadNotifications) {
        if (messagesBtn != null) {
            messagesBtn.setText(unreadMessages > 0 ? "Messaging (" + unreadMessages + ")" : "Messaging");
        }
        if (notificationsBtn != null) {
            notificationsBtn.setText(unreadNotifications > 0 ? "Notifications (" + unreadNotifications + ")" : "Notifications");
        }
    }
}
