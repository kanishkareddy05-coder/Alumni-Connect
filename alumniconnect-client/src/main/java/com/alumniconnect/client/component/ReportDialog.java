package com.alumniconnect.client.component;

import com.alumniconnect.client.service.ReportApiService;
import com.alumniconnect.client.util.AlertUtils;
import com.alumniconnect.client.util.AsyncRunner;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class ReportDialog {

    private ReportDialog() {}

    public static void show(String targetType, Long targetId, String description) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Report Inappropriate Content");

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label header = new Label("Report " + description);
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F2544;");
        header.setWrapText(true);

        ComboBox<String> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll(
                "Spam or misleading information",
                "Harassment or abusive language",
                "Inappropriate or off-topic content",
                "Fraudulent job or scam",
                "Other policy violation"
        );
        reasonBox.getSelectionModel().selectFirst();
        reasonBox.setMaxWidth(Double.MAX_VALUE);

        TextArea detailsArea = new TextArea();
        detailsArea.setPromptText("Provide additional details for administrators...");
        detailsArea.setPrefRowCount(4);

        Button submitBtn = new Button("Submit Report");
        submitBtn.getStyleClass().add("danger-button");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");

        cancelBtn.setOnAction(e -> stage.close());
        submitBtn.setOnAction(e -> {
            submitBtn.setDisable(true);
            ReportApiService service = new ReportApiService();
            AsyncRunner.run(() -> service.submitReport(targetType, targetId, reasonBox.getValue(), detailsArea.getText()),
                    res -> {
                        stage.close();
                        AlertUtils.showInfo("Report Submitted", "Thank you. Administrators will review this report.");
                    },
                    err -> {
                        submitBtn.setDisable(false);
                        AlertUtils.showError("Report Failed", AsyncRunner.extractMessage(err));
                    });
        });

        HBox actions = new HBox(10, cancelBtn, submitBtn);
        root.getChildren().addAll(header, new Label("Reason"), reasonBox, new Label("Details"), detailsArea, actions);

        Scene scene = new Scene(root, 420, 310);
        if (ReportDialog.class.getResource("/styles/alumniconnect.css") != null) {
            scene.getStylesheets().add(ReportDialog.class.getResource("/styles/alumniconnect.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.showAndWait();
    }
}
