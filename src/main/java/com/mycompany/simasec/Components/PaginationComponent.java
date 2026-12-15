package com.mycompany.simasec.Components;

import java.util.Collections;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Komponen pagination reusable untuk TableView SIMASEC.
 */
public class PaginationComponent<T> extends HBox {

    private final Label lblInfo = new Label("Menampilkan 0 dari 0 data");
    private final HBox pageButtonsBox = new HBox(4);
    private List<T> allItems = Collections.emptyList();
    private TableView<T> targetTable;
    private int pageSize = 10;
    private int currentPage = 1;

    public PaginationComponent() {
        getStyleClass().add("pagination-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);

        lblInfo.getStyleClass().add("section-subtitle");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        pageButtonsBox.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(lblInfo, spacer, pageButtonsBox);
    }

    public void bind(TableView<T> table, int pageSize) {
        this.targetTable = table;
        this.pageSize = Math.max(1, pageSize);
    }

    /**
     * Mengikat TableView dengan jumlah baris otomatis menyesuaikan tinggi tabel
     * sehingga seluruh baris tampil fit tanpa vertical scrollbar.
     */
    public void bindAutoFit(TableView<T> table) {
        this.targetTable = table;
        final double rowHeight = 46.0;
        final double headerBuffer = 54.0;
        table.setFixedCellSize(rowHeight);
        table.heightProperty().addListener((obs, oldH, newH) -> {
            double h = newH.doubleValue();
            if (h > headerBuffer + rowHeight) {
                int fitRows = Math.max(1, (int) Math.floor((h - headerBuffer) / rowHeight));
                if (fitRows != this.pageSize) {
                    this.pageSize = fitRows;
                    int totalPages = getTotalPages();
                    if (currentPage > totalPages) {
                        currentPage = Math.max(1, totalPages);
                    }
                    renderPage();
                }
            }
        });
    }

    public void setItems(List<T> items) {
        this.allItems = items == null ? Collections.emptyList() : items;
        int totalPages = getTotalPages();
        if (currentPage > totalPages) {
            currentPage = Math.max(1, totalPages);
        }
        renderPage();
    }

    public void setPageSize(int pageSize) {
        this.pageSize = Math.max(1, pageSize);
        this.currentPage = 1;
        renderPage();
    }

    public void goToPage(int page) {
        int totalPages = getTotalPages();
        this.currentPage = Math.max(1, Math.min(page, totalPages));
        renderPage();
    }

    private int getTotalPages() {
        if (allItems.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil((double) allItems.size() / pageSize);
    }

    private void renderPage() {
        int total = allItems.size();
        int totalPages = getTotalPages();
        if (total == 0) {
            lblInfo.setText("Menampilkan 0 dari 0 data");
            if (targetTable != null) {
                targetTable.setItems(FXCollections.observableArrayList());
            }
        } else {
            int fromIndex = (currentPage - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            lblInfo.setText(String.format("Menampilkan %d–%d dari %d data", fromIndex + 1, toIndex, total));
            if (targetTable != null) {
                ObservableList<T> slice = FXCollections.observableArrayList(allItems.subList(fromIndex, toIndex));
                targetTable.setItems(slice);
            }
        }

        pageButtonsBox.getChildren().clear();

        Button btnPrev = new Button("<");
        btnPrev.getStyleClass().add("page-btn");
        btnPrev.setDisable(currentPage <= 1);
        btnPrev.setOnAction(e -> goToPage(currentPage - 1));
        pageButtonsBox.getChildren().add(btnPrev);

        int startPage = Math.max(1, currentPage - 2);
        int endPage = Math.min(totalPages, startPage + 4);
        if (endPage - startPage < 4) {
            startPage = Math.max(1, endPage - 4);
        }

        for (int p = startPage; p <= endPage; p++) {
            final int pageNum = p;
            Button btn = new Button(String.valueOf(p));
            btn.getStyleClass().add("page-btn");
            if (p == currentPage) {
                btn.getStyleClass().add("page-btn-active");
            }
            btn.setOnAction(e -> goToPage(pageNum));
            pageButtonsBox.getChildren().add(btn);
        }

        Button btnNext = new Button(">");
        btnNext.getStyleClass().add("page-btn");
        btnNext.setDisable(currentPage >= totalPages);
        btnNext.setOnAction(e -> goToPage(pageNumOrNext(currentPage + 1)));
        pageButtonsBox.getChildren().add(btnNext);
    }

    private int pageNumOrNext(int next) {
        return next;
    }

    public List<T> getAllItems() {
        return allItems;
    }
}
