package com.mycompany.simasec.Utils;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;

/**
 * Helper untuk membuat ComboBox&lt;String&gt; mendukung pencarian ketik langsung (searchable).
 */
public final class ComboSearchHelper {

    private static final String KEY_UPDATING = "simasec.combo.updating";

    private ComboSearchHelper() {
    }

    public static void setupSearchable(ComboBox<String> combo, List<String> items, String promptText) {
        combo.setEditable(true);
        if (promptText != null) {
            combo.setPromptText(promptText);
        }
        setItems(combo, items);

        combo.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (Boolean.TRUE.equals(combo.getProperties().get(KEY_UPDATING))) {
                return;
            }
            if (!(combo.getItems() instanceof FilteredList)) {
                return;
            }
            @SuppressWarnings("unchecked")
            FilteredList<String> fl = (FilteredList<String>) combo.getItems();
            String currentVal = combo.getValue();
            if (currentVal != null && currentVal.equals(newVal)) {
                return;
            }
            String kw = newVal == null ? "" : newVal.trim().toLowerCase();
            fl.setPredicate(item -> kw.isEmpty() || item.toLowerCase().contains(kw));
            if (combo.isFocused() && !combo.isShowing() && !fl.isEmpty()) {
                combo.show();
            }
        });

        combo.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                setTextSafe(combo, newV);
            }
        });
    }

    public static void setItems(ComboBox<String> combo, List<String> items) {
        String currentText = combo.getEditor() != null ? combo.getEditor().getText() : null;
        FilteredList<String> fl = new FilteredList<>(FXCollections.observableArrayList(items), p -> true);
        combo.setItems(fl);
        if (currentText != null && !currentText.isEmpty()) {
            setTextSafe(combo, currentText);
        }
    }

    public static void selectValue(ComboBox<String> combo, String value) {
        if (value == null || value.isBlank()) {
            setTextSafe(combo, "");
            combo.setValue(null);
            return;
        }
        combo.getProperties().put(KEY_UPDATING, Boolean.TRUE);
        try {
            combo.setValue(value);
            if (combo.getEditor() != null) {
                combo.getEditor().setText(value);
            }
        } finally {
            combo.getProperties().put(KEY_UPDATING, Boolean.FALSE);
        }
    }

    public static String getTextOrValue(ComboBox<String> combo) {
        if (combo == null) return "";
        if (combo.isEditable() && combo.getEditor() != null) {
            String ed = combo.getEditor().getText();
            if (ed != null && !ed.isBlank()) return ed.trim();
        }
        return combo.getValue() != null ? combo.getValue().trim() : "";
    }

    private static void setTextSafe(ComboBox<String> combo, String text) {
        combo.getProperties().put(KEY_UPDATING, Boolean.TRUE);
        try {
            if (combo.getEditor() != null) {
                combo.getEditor().setText(text);
            }
        } finally {
            combo.getProperties().put(KEY_UPDATING, Boolean.FALSE);
        }
    }
}
