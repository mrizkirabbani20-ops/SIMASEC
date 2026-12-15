package com.mycompany.simasec.Components;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

/**
 * Helper CellFactory untuk TableView: StatusBadge, MonoText, dan ActionButtons.
 */
public final class TableCellHelper {

    private TableCellHelper() {
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> badgeCell() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(StatusBadge.create(item));
                    setText(null);
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> monoCell() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("mono-text");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    getStyleClass().add("mono-text");
                }
            }
        };
    }

    public static <T> Callback<TableColumn<T, Void>, TableCell<T, Void>> actionCell(
            Consumer<T> onDetail,
            Consumer<T> onEdit,
            Consumer<T> onDelete) {
        return actionCell(onDetail, onEdit, null, onDelete);
    }

    public static <T> Callback<TableColumn<T, Void>, TableCell<T, Void>> actionCell(
            Consumer<T> onDetail,
            Consumer<T> onEdit,
            Consumer<T> onKompetensi,
            Consumer<T> onDelete) {
        return col -> new TableCell<>() {
            private final HBox box = new HBox(4);
            private final Button btnDetail = createIconBtn(IconHelper.VISIBILITY, "#325F9E", "Lihat Detail", "btn-icon");
            private final Button btnEdit = createIconBtn(IconHelper.EDIT, "#0F2747", "Edit Data", "btn-icon");
            private final Button btnStar = createIconBtn(IconHelper.STAR, "#9A4600", "Penilaian Kompetensi", "btn-icon");
            private final Button btnDelete = createIconBtn(IconHelper.DELETE, "#BC140D", "Hapus Data", "btn-icon-danger");

            {
                box.setAlignment(Pos.CENTER_LEFT);
                if (onDetail != null) {
                    btnDetail.setOnAction(e -> {
                        T row = getTableRow() != null ? getTableRow().getItem() : null;
                        if (row != null) onDetail.accept(row);
                    });
                    box.getChildren().add(btnDetail);
                }
                if (onEdit != null) {
                    btnEdit.setOnAction(e -> {
                        T row = getTableRow() != null ? getTableRow().getItem() : null;
                        if (row != null) onEdit.accept(row);
                    });
                    box.getChildren().add(btnEdit);
                }
                if (onKompetensi != null) {
                    btnStar.setOnAction(e -> {
                        T row = getTableRow() != null ? getTableRow().getItem() : null;
                        if (row != null) onKompetensi.accept(row);
                    });
                    box.getChildren().add(btnStar);
                }
                if (onDelete != null) {
                    btnDelete.setOnAction(e -> {
                        T row = getTableRow() != null ? getTableRow().getItem() : null;
                        if (row != null) onDelete.accept(row);
                    });
                    box.getChildren().add(btnDelete);
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        };
    }

    private static Button createIconBtn(String svgPath, String color, String tooltip, String styleClass) {
        Button btn = new Button();
        btn.setGraphic(IconHelper.icon(svgPath, 16, color));
        btn.getStyleClass().add(styleClass);
        btn.setTooltip(new Tooltip(tooltip));
        return btn;
    }

    private static final double SCROLL_MULTIPLIER = 2.5;

    /**
     * Meneruskan event scroll mouse-wheel dari TableView ke ScrollPane induk
     * agar halaman tetap bisa di-scroll saat kursor berada di atas tabel.
     */
    public static void forwardScrollToParent(TableView<?> table) {
        table.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() == 0) {
                return;
            }
            Node cur = table.getParent();
            while (cur != null && !(cur instanceof ScrollPane)) {
                cur = cur.getParent();
            }
            if (cur instanceof ScrollPane) {
                if (scrollPaneBy((ScrollPane) cur, event.getDeltaY())) {
                    event.consume();
                }
            }
        });
    }

    /**
     * Menyamakan kecepatan scroll mouse-wheel pada ScrollPane di seluruh halaman
     * agar scroll di luar tabel sama responsifnya dengan di atas tabel.
     */
    public static void enhanceScrollSpeed(Node root) {
        if (root == null) return;
        if (root instanceof ScrollPane) {
            ScrollPane sp = (ScrollPane) root;
            sp.addEventFilter(ScrollEvent.SCROLL, event -> {
                if (event.isConsumed() || event.getDeltaY() == 0) {
                    return;
                }
                if (isInsideTableOrTextArea(event.getTarget())) {
                    return;
                }
                if (scrollPaneBy(sp, event.getDeltaY())) {
                    event.consume();
                }
            });
        }
        if (root instanceof javafx.scene.Parent) {
            for (Node child : ((javafx.scene.Parent) root).getChildrenUnmodifiable()) {
                enhanceScrollSpeed(child);
            }
        }
    }

    private static boolean isInsideTableOrTextArea(Object target) {
        if (!(target instanceof Node)) return false;
        Node cur = (Node) target;
        while (cur != null) {
            if (cur instanceof TableView || cur instanceof javafx.scene.control.TextArea) {
                return true;
            }
            cur = cur.getParent();
        }
        return false;
    }

    private static boolean scrollPaneBy(ScrollPane sp, double deltaY) {
        double contentH = sp.getContent() != null ? sp.getContent().getBoundsInLocal().getHeight() : 0;
        double viewportH = sp.getViewportBounds().getHeight();
        double scrollableH = contentH - viewportH;
        if (scrollableH <= 0) {
            return false;
        }
        double deltaV = (-deltaY * SCROLL_MULTIPLIER) / scrollableH;
        double next = Math.max(0.0, Math.min(1.0, sp.getVvalue() + deltaV));
        sp.setVvalue(next);
        return true;
    }
}
