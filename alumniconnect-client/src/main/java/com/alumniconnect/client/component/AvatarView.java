package com.alumniconnect.client.component;

import com.alumniconnect.client.app.AppSession;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class AvatarView extends StackPane {

    public AvatarView(String fullName, String profilePictureUrl, double size) {
        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);
        setAlignment(Pos.CENTER);

        String initials = extractInitials(fullName);
        Circle bg = new Circle(size / 2.0);
        bg.setFill(Color.web("#1E3A8A"));

        Label initialsLbl = new Label(initials);
        initialsLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + Math.max(11, (int) (size * 0.36)) + "px;");
        getChildren().addAll(bg, initialsLbl);

        if (profilePictureUrl != null && !profilePictureUrl.isBlank()) {
            String fullUrl = profilePictureUrl.startsWith("http")
                    ? profilePictureUrl
                    : AppSession.getInstance().getBaseUrl() + profilePictureUrl;
            Image img = new Image(fullUrl, size, size, true, true, true);
            img.progressProperty().addListener((obs, oldV, newV) -> {
                if (newV.doubleValue() >= 1.0 && !img.isError()) {
                    ImageView iv = new ImageView(img);
                    iv.setFitWidth(size);
                    iv.setFitHeight(size);
                    iv.setPreserveRatio(false);
                    Circle clip = new Circle(size / 2.0, size / 2.0, size / 2.0);
                    iv.setClip(clip);
                    getChildren().setAll(iv);
                }
            });
        }
    }

    private String extractInitials(String name) {
        if (name == null || name.isBlank()) return "AC";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
