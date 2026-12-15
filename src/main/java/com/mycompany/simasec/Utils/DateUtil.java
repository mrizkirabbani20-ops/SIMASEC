package com.mycompany.simasec.Utils;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import javafx.scene.Cursor;
import javafx.scene.control.DatePicker;

/**
 * Utilitas pemformatan dan kalkulasi tanggal/waktu lokal Indonesia.
 */
public final class DateUtil {

    public static final Locale LOCALE_ID = new Locale("id", "ID");
    public static final DateTimeFormatter FMT_DATE_DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    public static final DateTimeFormatter FMT_DATE_SHORT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FMT_MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);
    public static final DateTimeFormatter FMT_TIME_SHORT = DateTimeFormatter.ofPattern("HH:mm");

    private DateUtil() {
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(FMT_DATE_DISPLAY);
    }

    public static String formatDate(Date date) {
        return date == null ? "-" : date.toLocalDate().format(FMT_DATE_DISPLAY);
    }

    public static String formatShort(LocalDate date) {
        return date == null ? "-" : date.format(FMT_DATE_SHORT);
    }

    public static String formatTime(Time time) {
        return time == null ? "-" : time.toLocalTime().format(FMT_TIME_SHORT);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "-" : time.format(FMT_TIME_SHORT);
    }

    public static String formatCurrentMonthYear() {
        String text = LocalDate.now().format(FMT_MONTH_YEAR);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    public static long daysBetweenInclusive(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public static String formatDurationText(LocalDate start, LocalDate end) {
        if (start == null) {
            return "-";
        }
        if (end == null) {
            return "Berjalan";
        }
        if (end.isBefore(start)) {
            return "-";
        }
        Period p = Period.between(start, end.plusDays(1));
        StringBuilder sb = new StringBuilder();
        if (p.getYears() > 0) {
            sb.append(p.getYears()).append(" Tahun ");
        }
        if (p.getMonths() > 0) {
            sb.append(p.getMonths()).append(" Bulan ");
        }
        if (p.getDays() > 0 || sb.length() == 0) {
            sb.append(p.getDays()).append(" Hari");
        }
        return sb.toString().trim();
    }

    public static LocalTime parseTimeFlexible(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String clean = text.trim().replace('.', ':');
        if (clean.matches("^\\d{1,2}:\\d{2}(:\\d{2})?$")) {
            if (clean.indexOf(':') == 1) {
                clean = "0" + clean;
            }
            if (clean.length() == 5) {
                return LocalTime.parse(clean, FMT_TIME_SHORT);
            }
            return LocalTime.parse(clean);
        }
        return null;
    }

    /**
     * Menonaktifkan input ketik manual pada DatePicker, langsung membuka popup kalender saat diklik,
     * dan menandai secara visual perbedaan kondisi belum diisi vs sudah diisi.
     */
    public static void configurePicker(DatePicker... pickers) {
        if (pickers == null) {
            return;
        }
        for (DatePicker dp : pickers) {
            if (dp == null) {
                continue;
            }
            dp.setEditable(false);
            dp.setCursor(Cursor.HAND);
            if (dp.getPromptText() == null || dp.getPromptText().isBlank()) {
                dp.setPromptText("Pilih tanggal...");
            }
            if (dp.getEditor() != null) {
                dp.getEditor().setEditable(false);
                dp.getEditor().setCursor(Cursor.HAND);
                dp.getEditor().setOnMouseClicked(e -> dp.show());
            }
            dp.setOnMouseClicked(e -> dp.show());
            updatePickerFilledClass(dp);
            dp.valueProperty().addListener((obs, oldVal, newVal) -> updatePickerFilledClass(dp));
        }
    }

    private static void updatePickerFilledClass(DatePicker dp) {
        if (dp.getValue() != null) {
            if (!dp.getStyleClass().contains("picker-filled")) {
                dp.getStyleClass().add("picker-filled");
            }
        } else {
            dp.getStyleClass().remove("picker-filled");
        }
    }
}
