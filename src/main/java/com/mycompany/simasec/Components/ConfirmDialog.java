package com.mycompany.simasec.Components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Dialog konfirmasi dan notifikasi modern terpusat bergaya SIMASEC
 * tanpa membocorkan detail teknis sensitif.
 */
public final class ConfirmDialog {

    private enum DialogKind {
        INFO, WARNING, ERROR, CONFIRM
    }

    private ConfirmDialog() {
    }

    public static void info(Window owner, String title, String message) {
        showDialog(DialogKind.INFO, owner, title, message);
    }

    public static void warning(Window owner, String title, String message) {
        showDialog(DialogKind.WARNING, owner, title, message);
    }

    public static void error(Window owner, String title, String message) {
        showDialog(DialogKind.ERROR, owner, title, message);
    }

    public static boolean confirm(Window owner, String title, String message) {
        return showDialog(DialogKind.CONFIRM, owner, title, message);
    }

    /**
     * Memilih orientasi cetak laporan: {@code Boolean.TRUE} untuk Portrait Penuh,
     * {@code Boolean.FALSE} untuk Landscape, atau {@code null} jika dibatalkan.
     */
    public static Boolean choosePrintOrientation(Window owner) {
        final Boolean[] choice = {null};

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            dialog.initOwner(owner);
        }

        StackPane iconBadge = new StackPane(IconHelper.icon(IconHelper.DESCRIPTION, 22, "#1D4ED8"));
        iconBadge.setMinSize(44, 44);
        iconBadge.setPrefSize(44, 44);
        iconBadge.setMaxSize(44, 44);
        iconBadge.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 12px;");

        Label lblTitle = new Label("Pilih Orientasi Cetak");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label lblMessage = new Label("Pilih tata letak kertas sebelum membuka pratinjau cetak. Mode Portrait Penuh menyesuaikan lebar kolom dan menempelkan footer di bagian paling bawah kertas.");
        lblMessage.setWrapText(true);
        lblMessage.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-line-spacing: 3px;");

        VBox textCol = new VBox(6, lblTitle, lblMessage);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        HBox body = new HBox(16, iconBadge, textCol);
        body.setAlignment(Pos.TOP_LEFT);

        Button btnCancel = new Button("Batal");
        btnCancel.setMinWidth(Region.USE_PREF_SIZE);
        btnCancel.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; "
                + "-fx-border-color: #CBD5E1; -fx-border-width: 1px; -fx-border-radius: 8px; "
                + "-fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 8px 14px; -fx-cursor: hand;");
        btnCancel.setOnAction(e -> {
            choice[0] = null;
            dialog.close();
        });

        Button btnPortrait = new Button("Portrait (A4 Penuh)");
        btnPortrait.setMinWidth(Region.USE_PREF_SIZE);
        styleSolidButton(btnPortrait, "#1D4ED8", "#1E40AF");
        btnPortrait.setOnAction(e -> {
            choice[0] = Boolean.TRUE;
            dialog.close();
        });

        Button btnLandscape = new Button("Landscape (A4)");
        btnLandscape.setMinWidth(Region.USE_PREF_SIZE);
        styleSolidButton(btnLandscape, "#0F2747", "#1E3A5F");
        btnLandscape.setOnAction(e -> {
            choice[0] = Boolean.FALSE;
            dialog.close();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(8, btnCancel, spacer, btnPortrait, btnLandscape);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 0, 0, 0));
        footer.setStyle("-fx-border-color: #E2E8F0 transparent transparent transparent; -fx-border-width: 1px 0 0 0;");

        VBox card = new VBox(18, body, footer);
        card.setMinWidth(440);
        card.setPrefWidth(480);
        card.setMaxWidth(510);
        card.setPadding(new Insets(22, 24, 20, 24));
        card.setStyle("-fx-background-color: #FFFFFF; "
                + "-fx-border-color: #E2E8F0; -fx-border-width: 1px; "
                + "-fx-border-radius: 14px; -fx-background-radius: 14px; "
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.22), 26, 0.15, 0, 8);");

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(24));
        wrapper.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(wrapper);
        scene.setFill(Color.TRANSPARENT);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                choice[0] = null;
                dialog.close();
            }
        });

        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            if (owner != null) {
                dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
                dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
            } else {
                dialog.centerOnScreen();
            }
            btnLandscape.requestFocus();
        });
        dialog.showAndWait();
        return choice[0];
    }

    private static boolean showDialog(DialogKind kind, Window owner, String title, String message) {
        final boolean[] result = {false};

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            dialog.initOwner(owner);
        }

        String safeTitle = title != null && !title.isBlank() ? title.trim() : defaultTitle(kind);
        String safeMsg = cleanMessage(message);
        String lowerTitle = safeTitle.toLowerCase();
        String lowerMsg = safeMsg.toLowerCase();

        boolean isDestructive = kind == DialogKind.CONFIRM
                && (lowerTitle.contains("hapus") || lowerTitle.contains("tolak")
                || lowerMsg.contains("menghapus") || lowerMsg.contains("hapus"));
        boolean isLogout = kind == DialogKind.CONFIRM
                && (lowerTitle.contains("logout") || lowerMsg.contains("keluar dari aplikasi"));

        String iconSvg;
        String iconColor;
        String iconBg;
        switch (kind) {
            case INFO:
                iconSvg = IconHelper.CHECK_CIRCLE;
                iconColor = "#059669";
                iconBg = "#ECFDF5";
                break;
            case WARNING:
                iconSvg = IconHelper.WARNING;
                iconColor = "#D97706";
                iconBg = "#FFFBEB";
                break;
            case ERROR:
                iconSvg = IconHelper.BLOCK;
                iconColor = "#DC2626";
                iconBg = "#FEF2F2";
                break;
            case CONFIRM:
            default:
                if (isDestructive) {
                    iconSvg = IconHelper.DELETE;
                    iconColor = "#DC2626";
                    iconBg = "#FEF2F2";
                } else if (isLogout) {
                    iconSvg = IconHelper.LOGOUT;
                    iconColor = "#0F2747";
                    iconBg = "#EFF6FF";
                } else {
                    iconSvg = IconHelper.VERIFIED;
                    iconColor = "#1D4ED8";
                    iconBg = "#EFF6FF";
                }
                break;
        }

        StackPane iconBadge = new StackPane(IconHelper.icon(iconSvg, 22, iconColor));
        iconBadge.setMinSize(44, 44);
        iconBadge.setPrefSize(44, 44);
        iconBadge.setMaxSize(44, 44);
        iconBadge.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 12px;");

        Label lblTitle = new Label(safeTitle);
        lblTitle.setWrapText(true);
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label lblMessage = new Label(safeMsg);
        lblMessage.setWrapText(true);
        lblMessage.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #475569; -fx-line-spacing: 3px;");

        VBox textCol = new VBox(6, lblTitle, lblMessage);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        HBox body = new HBox(16, iconBadge, textCol);
        body.setAlignment(Pos.TOP_LEFT);

        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 0, 0, 0));
        footer.setStyle("-fx-border-color: #E2E8F0 transparent transparent transparent; -fx-border-width: 1px 0 0 0;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button primaryBtn;
        if (kind == DialogKind.CONFIRM) {
            Button btnCancel = new Button("Batal");
            btnCancel.setMinWidth(Region.USE_PREF_SIZE);
            btnCancel.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; "
                    + "-fx-border-color: #CBD5E1; -fx-border-width: 1px; -fx-border-radius: 8px; "
                    + "-fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-padding: 8px 16px; -fx-cursor: hand;");
            btnCancel.setOnMouseEntered(e -> btnCancel.setStyle("-fx-background-color: #F8FAFC; -fx-text-fill: #0F172A; "
                    + "-fx-border-color: #94A3B8; -fx-border-width: 1px; -fx-border-radius: 8px; "
                    + "-fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-padding: 8px 16px; -fx-cursor: hand;"));
            btnCancel.setOnMouseExited(e -> btnCancel.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; "
                    + "-fx-border-color: #CBD5E1; -fx-border-width: 1px; -fx-border-radius: 8px; "
                    + "-fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-padding: 8px 16px; -fx-cursor: hand;"));
            btnCancel.setOnAction(e -> {
                result[0] = false;
                dialog.close();
            });

            String okLabel = isLogout ? "Ya, Keluar" : (isDestructive ? "Ya, Hapus" : "Ya, Lanjutkan");
            String okBg = isDestructive ? "#DC2626" : "#0F2747";
            String okHover = isDestructive ? "#B91C1C" : "#1E3A5F";

            primaryBtn = new Button(okLabel);
            primaryBtn.setMinWidth(Region.USE_PREF_SIZE);
            styleSolidButton(primaryBtn, okBg, okHover);
            primaryBtn.setOnAction(e -> {
                result[0] = true;
                dialog.close();
            });

            footer.getChildren().addAll(spacer, btnCancel, primaryBtn);
        } else {
            String okBg = kind == DialogKind.ERROR ? "#DC2626" : "#0F2747";
            String okHover = kind == DialogKind.ERROR ? "#B91C1C" : "#1E3A5F";
            primaryBtn = new Button("Tutup");
            primaryBtn.setMinWidth(Region.USE_PREF_SIZE);
            styleSolidButton(primaryBtn, okBg, okHover);
            primaryBtn.setOnAction(e -> dialog.close());
            footer.getChildren().addAll(spacer, primaryBtn);
        }

        VBox card = new VBox(18, body, footer);
        card.setMinWidth(380);
        card.setPrefWidth(420);
        card.setMaxWidth(450);
        card.setPadding(new Insets(22, 24, 20, 24));
        card.setStyle("-fx-background-color: #FFFFFF; "
                + "-fx-border-color: #E2E8F0; -fx-border-width: 1px; "
                + "-fx-border-radius: 14px; -fx-background-radius: 14px; "
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.22), 26, 0.15, 0, 8);");

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(24));
        wrapper.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(wrapper);
        scene.setFill(Color.TRANSPARENT);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                result[0] = false;
                dialog.close();
            } else if (e.getCode() == KeyCode.ENTER) {
                result[0] = (kind == DialogKind.CONFIRM);
                dialog.close();
            }
        });

        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            if (owner != null) {
                double cx = owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0;
                double cy = owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0;
                dialog.setX(cx);
                dialog.setY(cy);
            } else {
                dialog.centerOnScreen();
            }
            primaryBtn.requestFocus();
        });
        dialog.showAndWait();
        return result[0];
    }

    private static void styleSolidButton(Button btn, String bg, String hoverBg) {
        String base = "-fx-background-color: " + bg + "; -fx-text-fill: #FFFFFF; "
                + "-fx-border-radius: 8px; -fx-background-radius: 8px; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 8px 18px; -fx-cursor: hand;";
        String hover = "-fx-background-color: " + hoverBg + "; -fx-text-fill: #FFFFFF; "
                + "-fx-border-radius: 8px; -fx-background-radius: 8px; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 8px 18px; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private static String defaultTitle(DialogKind kind) {
        switch (kind) {
            case INFO:
                return "Informasi";
            case WARNING:
                return "Peringatan";
            case ERROR:
                return "Terjadi Kesalahan";
            case CONFIRM:
            default:
                return "Konfirmasi";
        }
    }

    private static String cleanMessage(String msg) {
        if (msg == null) return "";
        String cleaned = msg.trim();
        String[] prefixes = {
                "java.lang.RuntimeException: ",
                "java.lang.SecurityException: ",
                "java.lang.IllegalArgumentException: ",
                "java.sql.SQLException: "
        };
        boolean changed = true;
        while (changed) {
            changed = false;
            for (String p : prefixes) {
                if (cleaned.startsWith(p)) {
                    cleaned = cleaned.substring(p.length()).trim();
                    changed = true;
                }
            }
        }
        return cleaned;
    }
}
