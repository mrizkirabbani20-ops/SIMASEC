package com.mycompany.simasec.Components;

import javafx.scene.control.Label;

/**
 * Komponen badge status standar SIMASEC sesuai design system.
 */
public final class StatusBadge {

    private StatusBadge() {
    }

    public static Label create(String statusText) {
        String text = (statusText == null || statusText.isBlank()) ? "-" : statusText.trim();
        Label badge = new Label(text);
        badge.getStyleClass().add("badge");
        badge.getStyleClass().add(resolveStyleClass(text));
        return badge;
    }

    public static String resolveStyleClass(String statusText) {
        if (statusText == null) {
            return "badge-neutral";
        }
        String lower = statusText.trim().toLowerCase();
        if (lower.equals("aktif") || lower.equals("valid") || lower.equals("bertugas")
                || lower.equals("hadir") || lower.equals("disetujui") || lower.equals("benefit")) {
            return "badge-success";
        }
        if (lower.equals("cuti") || lower.equals("terlambat") || lower.equals("diproses")
                || lower.equals("pending") || lower.contains("segera") || lower.contains("hampir")
                || lower.equals("siang") || lower.equals("cost")) {
            return "badge-warning";
        }
        if (lower.equals("nonaktif") || lower.equals("non-aktif") || lower.equals("alpa")
                || lower.equals("alpha") || lower.equals("ditolak") || lower.equals("expired")
                || lower.equals("berakhir") || lower.equals("dibatalkan")) {
            return "badge-error";
        }
        if (lower.equals("bebas tugas") || lower.equals("izin") || lower.equals("sakit")
                || lower.equals("pagi") || lower.equals("terjadwal")) {
            return "badge-info";
        }
        if (lower.equals("malam")) {
            return "badge-navy";
        }
        if (lower.endsWith("%")) {
            try {
                double pct = Double.parseDouble(lower.replace("%", "").replace(",", ".").trim());
                if (pct >= 90.0) {
                    return "badge-success";
                }
                if (pct >= 75.0) {
                    return "badge-warning";
                }
                return "badge-error";
            } catch (NumberFormatException ignored) {
            }
        }
        return "badge-neutral";
    }
}
