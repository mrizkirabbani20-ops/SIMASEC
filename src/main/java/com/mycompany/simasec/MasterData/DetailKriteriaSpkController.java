package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.DetailSkalaKriteriaModel;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class DetailKriteriaSpkController {

    @FXML private Button btnKembali, btnEdit;
    @FXML private Label lblNama, lblKode, lblBobotHeader, lblMetaKode, lblMetaJenis, lblMetaBobot, lblKeterangan;
    @FXML private StackPane icoBox, badgeHost;
    @FXML private GridPane gridSkala, gridStandarArea;

    private final MasterDataRepository repo = new MasterDataRepository();
    private KriteriaSpkModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEditKriteria = AuthorizationService.hasPermission(Permission.KRITERIA_UPDATE);
        btnEdit.setVisible(canEditKriteria);
        btnEdit.setManaged(canEditKriteria);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 28, "#FFFFFF"));
    }

    public void isiDetail(KriteriaSpkModel m) {
        this.current = m;
        lblNama.setText(m.getNamaKriteria());
        lblKode.setText("Kode Kriteria: " + m.getKodeKriteria() + " • Metode SAW");
        badgeHost.getChildren().setAll(StatusBadge.create(m.getJenisKriteria()));

        String bobotStr = formatBobot(m.getBobotPersen());
        lblBobotHeader.setText(bobotStr);
        lblMetaKode.setText(m.getKodeKriteria());
        lblMetaJenis.setText("Cost".equalsIgnoreCase(m.getJenisKriteria())
                ? "Cost (Semakin rendah semakin baik)"
                : "Benefit (Semakin tinggi semakin baik)");
        lblMetaBobot.setText(bobotStr + " dari total bobot");
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "-");

        renderSkalaCards(m.getDetailSkala());
        renderStandarAreaCards(m.getStandarArea());
        AsyncUtil.runAsync(() -> repo.findSkalaByKodeKriteria(m.getKodeKriteria()), list -> {
            if (current == m) {
                m.setDetailSkala(list);
                renderSkalaCards(list);
            }
        }, err -> {
        });
        AsyncUtil.runAsync(() -> repo.findStandarAreaByKodeKriteria(m.getKodeKriteria()), areaMap -> {
            if (current == m && areaMap != null && !areaMap.isEmpty()) {
                m.setStandarArea(areaMap);
                renderStandarAreaCards(areaMap);
            }
        }, err -> {
        });
    }

    private String formatBobot(double bobot) {
        if (bobot == Math.floor(bobot)) {
            return String.format("%d%%", (int) bobot);
        }
        return String.format("%.1f%%", bobot);
    }

    private void renderSkalaCards(List<DetailSkalaKriteriaModel> items) {
        gridSkala.getChildren().clear();
        if (items == null || items.isEmpty()) {
            Label empty = new Label("Belum ada konfigurasi skala penilaian pada tabel detail_skala_kriteria.");
            empty.setStyle("-fx-text-fill: #B45309; -fx-font-weight: bold;");
            gridSkala.add(empty, 0, 0, 2, 1);
            return;
        }
        List<DetailSkalaKriteriaModel> sorted = new java.util.ArrayList<>(items);
        sorted.sort(Comparator.comparingInt(DetailSkalaKriteriaModel::getSkor));

        int rowOffset = 0;
        if (sorted.size() < 5) {
            Label warn = new Label("Peringatan: Skala penilaian belum lengkap (" + sorted.size() + " dari 5 skor tersedia).");
            warn.setStyle("-fx-text-fill: #B45309; -fx-font-weight: bold;");
            gridSkala.add(warn, 0, 0, 2, 1);
            rowOffset = 1;
        }

        for (int i = 0; i < sorted.size(); i++) {
            DetailSkalaKriteriaModel entry = sorted.get(i);
            HBox card = new HBox(14);
            card.getStyleClass().add("skala-item-card");
            card.setAlignment(Pos.CENTER_LEFT);

            Label lblScore = new Label("Skor " + entry.getSkor());
            lblScore.getStyleClass().add("skala-item-score");
            lblScore.setMinWidth(Region.USE_PREF_SIZE);

            Label lblDesc = new Label(entry.getDeskripsiSkor() != null ? entry.getDeskripsiSkor() : "-");
            lblDesc.getStyleClass().add("skala-item-desc");
            lblDesc.setWrapText(true);
            lblDesc.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblDesc, Priority.ALWAYS);

            card.getChildren().addAll(lblScore, lblDesc);
            gridSkala.add(card, i % 2, rowOffset + (i / 2));
        }
    }

    private void renderStandarAreaCards(Map<String, Integer> areaMap) {
        if (gridStandarArea == null) return;
        gridStandarArea.getChildren().clear();
        List<String> areas = MasterDataRepository.TIPE_AREA_STANDAR;
        for (int i = 0; i < areas.size(); i++) {
            String area = areas.get(i);
            int skor = (areaMap != null && areaMap.get(area) != null) ? areaMap.get(area) : 4;

            HBox card = new HBox(14);
            card.getStyleClass().add("skala-item-card");
            card.setAlignment(Pos.CENTER_LEFT);

            Label lblArea = new Label(area);
            lblArea.getStyleClass().add("skala-item-desc");
            lblArea.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblArea, Priority.ALWAYS);

            Label lblScore = new Label("Skor " + skor);
            lblScore.getStyleClass().add("skala-item-score");
            lblScore.setMinWidth(Region.USE_PREF_SIZE);

            card.getChildren().addAll(lblArea, lblScore);
            gridStandarArea.add(card, i % 2, i / 2);
        }
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("kriteria",
                "/com/mycompany/simasec/views/masterdata/KriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahKriteriaSpkController>navigate("kriteria",
                "/com/mycompany/simasec/views/masterdata/TambahKriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", "Edit Kriteria", c -> c.isiUntukEdit(current));
    }
}
