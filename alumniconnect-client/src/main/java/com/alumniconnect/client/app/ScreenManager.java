package com.alumniconnect.client.app;

import com.alumniconnect.client.service.AuthApiService;
import com.alumniconnect.client.view.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ScreenManager {

    private final Stage stage;
    private Runnable onNavigateAwayCleanup;

    public ScreenManager(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }

    public void setOnNavigateAwayCleanup(Runnable cleanup) {
        this.onNavigateAwayCleanup = cleanup;
    }

    private void runCleanup() {
        if (onNavigateAwayCleanup != null) {
            try {
                onNavigateAwayCleanup.run();
            } catch (Exception ignored) {}
            onNavigateAwayCleanup = null;
        }
    }

    private void setRoot(Parent root, String title) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1220, 780);
            if (getClass().getResource("/styles/alumniconnect.css") != null) {
                scene.getStylesheets().add(getClass().getResource("/styles/alumniconnect.css").toExternalForm());
            }
            stage.setScene(scene);
            stage.setMinWidth(980);
            stage.setMinHeight(640);
        } else {
            scene.setRoot(root);
        }
        stage.setTitle("AlumniConnect — " + title);
    }

    public void showWelcome() {
        runCleanup();
        setRoot(new WelcomeView(this), "Welcome");
    }

    public void showLogin() {
        runCleanup();
        setRoot(new LoginView(this), "Sign In");
    }

    public void showRegister() {
        runCleanup();
        setRoot(new RegisterView(this), "Create Account");
    }

    public void showDashboard() {
        runCleanup();
        String role = AppSession.getInstance().getRole();
        if ("ADMIN".equals(role)) {
            AdminDashboardView view = new AdminDashboardView(this);
            setRoot(view.getShell(), "Admin Dashboard");
        } else if ("ALUMNI".equals(role)) {
            AlumniDashboardView view = new AlumniDashboardView(this);
            setRoot(view.getShell(), "Alumni Dashboard");
        } else {
            StudentDashboardView view = new StudentDashboardView(this);
            setRoot(view.getShell(), "Student Dashboard");
        }
    }

    public void showProfile() {
        runCleanup();
        ProfileView view = new ProfileView(this);
        setRoot(view.getShell(), "My Profile");
    }

    public void showAlumniDirectory() {
        runCleanup();
        AlumniDirectoryView view = new AlumniDirectoryView(this);
        setRoot(view.getShell(), "Alumni Directory");
    }

    public void showConnections() {
        runCleanup();
        ConnectionsView view = new ConnectionsView(this);
        setRoot(view.getShell(), "Connections");
    }

    public void showJobs() {
        runCleanup();
        JobsView view = new JobsView(this);
        setRoot(view.getShell(), "Job Opportunities");
    }

    public void showFeed() {
        runCleanup();
        FeedView view = new FeedView(this);
        setRoot(view.getShell(), "Professional Updates");
    }

    public void showMessaging(Long initialPartnerId) {
        runCleanup();
        MessagingView view = new MessagingView(this, initialPartnerId);
        setOnNavigateAwayCleanup(view::stopAutoRefresh);
        setRoot(view.getShell(), "Messaging");
    }

    public void showForum() {
        runCleanup();
        ForumView view = new ForumView(this);
        setRoot(view.getShell(), "Discussion Forum");
    }

    public void showNotifications() {
        runCleanup();
        NotificationsView view = new NotificationsView(this);
        setRoot(view.getShell(), "Notifications");
    }

    public void showAdminManagement() {
        runCleanup();
        AdminManagementView view = new AdminManagementView(this);
        setRoot(view.getShell(), "Admin Management");
    }

    public void logout() {
        runCleanup();
        new AuthApiService().logout();
        showLogin();
    }
}
