package com.alumniconnect.client.component;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class StatCard extends VBox {

    private final Label valueLabel;
    private final Label subtitleLabel;

    public StatCard(String title, String value, String subtitle, String accentColor) {
        getStyleClass().add("stat-card");
        setSpacing(6);
        setPrefWidth(210);
        setMinWidth(175);

        Region accentBar = new Region();
        accentBar.setPrefHeight(4);
        accentBar.setMaxWidth(Double.MAX_VALUE);
        accentBar.setStyle("-fx-background-color: " + accentColor + "; -fx-background-radius: 4;");

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("stat-label");
        titleLbl.setWrapText(true);

        valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        subtitleLabel = new Label(subtitle != null ? subtitle : "");
        subtitleLabel.getStyleClass().add("muted-text");
        subtitleLabel.setWrapText(true);

        HBox.setHgrow(this, Priority.ALWAYS);
        setPadding(new Insets(12, 16, 14, 16));
        getChildren().addAll(accentBar, titleLbl, valueLabel, subtitleLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }
}
