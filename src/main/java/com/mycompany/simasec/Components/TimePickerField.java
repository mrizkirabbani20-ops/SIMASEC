package com.mycompany.simasec.Components;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;

/**
 * Komponen pemilih waktu (HH:mm) bergaya seragam dengan DatePicker SIMASEC.
 */
public class TimePickerField extends HBox {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final ObjectProperty<LocalTime> value = new SimpleObjectProperty<>(this, "value", null);
    private final StringProperty promptText = new SimpleStringProperty(this, "promptText", "Pilih jam (HH:mm)");
    private final BooleanProperty allowClear = new SimpleBooleanProperty(this, "allowClear", false);

    private final Label lblDisplay = new Label();
    private Popup popup;
    private ListView<Integer> lvHour;
    private ListView<Integer> lvMinute;
    private Button btnClear;
    private boolean updating = false;

    public TimePickerField() {
        getStyleClass().add("time-picker");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);
        setCursor(Cursor.HAND);
        setMaxWidth(Double.MAX_VALUE);

        lblDisplay.getStyleClass().add("time-picker-text");
        lblDisplay.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblDisplay, Priority.ALWAYS);

        Region iconBox = new Region();
        iconBox.setPrefSize(18, 18);
        iconBox.setMinSize(18, 18);
        iconBox.setMaxSize(18, 18);
        HBox iconWrapper = new HBox(IconHelper.icon(IconHelper.SCHEDULE, 16, "#475569"));
        iconWrapper.setAlignment(Pos.CENTER);

        getChildren().addAll(lblDisplay, iconWrapper);

        value.addListener((obs, oldV, newV) -> refreshDisplay());
        promptText.addListener((obs, oldV, newV) -> refreshDisplay());
        refreshDisplay();

        setOnMouseClicked(e -> togglePopup());
    }

    private void refreshDisplay() {
        LocalTime v = value.get();
        if (v == null) {
            lblDisplay.setText(promptText.get());
            if (!lblDisplay.getStyleClass().contains("time-picker-placeholder")) {
                lblDisplay.getStyleClass().add("time-picker-placeholder");
            }
            getStyleClass().remove("picker-filled");
        } else {
            lblDisplay.setText(v.format(FMT));
            lblDisplay.getStyleClass().remove("time-picker-placeholder");
            if (!getStyleClass().contains("picker-filled")) {
                getStyleClass().add("picker-filled");
            }
        }
    }

    private void togglePopup() {
        if (popup != null && popup.isShowing()) {
            popup.hide();
            return;
        }
        showPopup();
    }

    private void showPopup() {
        if (getScene() == null || getScene().getWindow() == null) {
            return;
        }
        if (popup == null) {
            buildPopup();
        }
        btnClear.setVisible(allowClear.get());
        btnClear.setManaged(allowClear.get());

        LocalTime current = value.get() != null ? value.get() : LocalTime.of(7, 0);
        updating = true;
        try {
            lvHour.getSelectionModel().select(Integer.valueOf(current.getHour()));
            lvMinute.getSelectionModel().select(Integer.valueOf(current.getMinute()));
        } finally {
            updating = false;
        }
        lvHour.scrollTo(Math.max(0, current.getHour() - 2));
        lvMinute.scrollTo(Math.max(0, current.getMinute() - 2));

        Window owner = getScene().getWindow();
        Bounds bounds = localToScreen(getBoundsInLocal());
        popup.show(owner, bounds.getMinX(), bounds.getMaxY() + 4);
    }

    private void buildPopup() {
        popup = new Popup();
        popup.setAutoHide(true);

        VBox root = new VBox(10);
        root.getStyleClass().add("time-picker-popup");
        root.setPadding(new Insets(12));
        root.setPrefWidth(270);
        root.setMinWidth(270);

        Label title = new Label("Pilih Waktu (HH:mm)");
        title.getStyleClass().add("time-picker-popup-title");

        lvHour = createNumberList(23);
        lvMinute = createNumberList(59);

        lvHour.getSelectionModel().selectedItemProperty().addListener((o, a, h) -> {
            if (!updating && h != null) {
                int m = lvMinute.getSelectionModel().getSelectedItem() != null
                        ? lvMinute.getSelectionModel().getSelectedItem() : 0;
                value.set(LocalTime.of(h, m));
            }
        });
        lvMinute.getSelectionModel().selectedItemProperty().addListener((o, a, m) -> {
            if (!updating && m != null) {
                int h = lvHour.getSelectionModel().getSelectedItem() != null
                        ? lvHour.getSelectionModel().getSelectedItem() : 7;
                value.set(LocalTime.of(h, m));
            }
        });
        lvMinute.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                popup.hide();
            }
        });

        VBox colHour = new VBox(4, createColHeader("Jam"), lvHour);
        VBox colMin = new VBox(4, createColHeader("Menit"), lvMinute);
        HBox.setHgrow(colHour, Priority.ALWAYS);
        HBox.setHgrow(colMin, Priority.ALWAYS);

        HBox lists = new HBox(10, colHour, colMin);

        btnClear = new Button("Hapus");
        btnClear.getStyleClass().addAll("btn-secondary", "time-picker-btn");
        btnClear.setMinWidth(Region.USE_PREF_SIZE);
        btnClear.setOnAction(e -> {
            value.set(null);
            popup.hide();
        });

        Button btnNow = new Button("Sekarang");
        btnNow.getStyleClass().addAll("btn-secondary", "time-picker-btn");
        btnNow.setMinWidth(Region.USE_PREF_SIZE);
        btnNow.setOnAction(e -> {
            LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
            value.set(now);
            popup.hide();
        });

        Button btnDone = new Button("OK");
        btnDone.getStyleClass().addAll("btn-primary", "time-picker-btn");
        btnDone.setMinWidth(Region.USE_PREF_SIZE);
        btnDone.setOnAction(e -> {
            if (value.get() == null) {
                int h = lvHour.getSelectionModel().getSelectedItem() != null
                        ? lvHour.getSelectionModel().getSelectedItem() : 7;
                int m = lvMinute.getSelectionModel().getSelectedItem() != null
                        ? lvMinute.getSelectionModel().getSelectedItem() : 0;
                value.set(LocalTime.of(h, m));
            }
            popup.hide();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(6, btnClear, btnNow, spacer, btnDone);
        footer.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(title, lists, footer);
        popup.getContent().add(root);
    }

    private Label createColHeader(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("time-picker-col-header");
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setAlignment(Pos.CENTER);
        return lbl;
    }

    private ListView<Integer> createNumberList(int maxInclusive) {
        Integer[] items = new Integer[maxInclusive + 1];
        for (int i = 0; i <= maxInclusive; i++) {
            items[i] = i;
        }
        ListView<Integer> lv = new ListView<>(FXCollections.observableArrayList(items));
        lv.getStyleClass().add("time-picker-list");
        lv.setPrefHeight(168);
        lv.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%02d", item));
                    setAlignment(Pos.CENTER);
                }
            }
        });
        return lv;
    }

    public ObjectProperty<LocalTime> valueProperty() {
        return value;
    }

    public LocalTime getValue() {
        return value.get();
    }

    public void setValue(LocalTime time) {
        value.set(time);
    }

    public StringProperty promptTextProperty() {
        return promptText;
    }

    public String getPromptText() {
        return promptText.get();
    }

    public void setPromptText(String text) {
        promptText.set(text);
    }

    public BooleanProperty allowClearProperty() {
        return allowClear;
    }

    public boolean isAllowClear() {
        return allowClear.get();
    }

    public void setAllowClear(boolean allow) {
        allowClear.set(allow);
    }
}
