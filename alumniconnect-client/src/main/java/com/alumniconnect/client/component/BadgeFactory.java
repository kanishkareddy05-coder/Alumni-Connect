package com.alumniconnect.client.component;

import javafx.scene.control.Label;

public final class BadgeFactory {

    private BadgeFactory() {}

    public static Label roleBadge(String role) {
        Label lbl = new Label(role != null ? role : "USER");
        lbl.getStyleClass().add("badge-info");
        return lbl;
    }

    public static Label verificationBadge(String status) {
        if (status == null || "NOT_APPLICABLE".equals(status)) {
            return new Label("");
        }
        Label lbl = new Label();
        switch (status) {
            case "VERIFIED" -> {
                lbl.setText("✓ Verified Alumni");
                lbl.getStyleClass().add("badge-verified");
            }
            case "PENDING" -> {
                lbl.setText("⏳ Pending Verification");
                lbl.getStyleClass().add("badge-pending");
            }
            default -> {
                lbl.setText("✗ Verification Rejected");
                lbl.getStyleClass().add("badge-danger");
            }
        }
        return lbl;
    }

    public static Label statusBadge(String status) {
        Label lbl = new Label(status != null ? status : "");
        if ("ACTIVE".equals(status) || "APPROVED_REMOVED".equals(status) || "ACCEPTED".equals(status)) {
            lbl.getStyleClass().add("badge-verified");
        } else if ("PENDING".equals(status)) {
            lbl.getStyleClass().add("badge-pending");
        } else if ("SUSPENDED".equals(status) || "CLOSED".equals(status) || "EXPIRED".equals(status) || "REJECTED".equals(status)) {
            lbl.getStyleClass().add("badge-danger");
        } else {
            lbl.getStyleClass().add("badge-info");
        }
        return lbl;
    }
}
