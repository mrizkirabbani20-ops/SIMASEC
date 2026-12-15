package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Model.DetailSkalaKriteriaModel;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

public class PenilaianKompetensiController {

    @FXML private Button btnKembali, btnSimpan;
    @FXML private ImageView imgFoto;
    @FXML private Label lblInisial, lblNamaSecurity, lblMetaSecurity, lblMatriksTitle;
    @FXML private StackPane badgeHost;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtPenilai;
    @FXML private TableView<KriteriaRow> tableView;
    @FXML private TableColumn<KriteriaRow, String> colKode, colNama, colPanduan;
    @FXML private TableColumn<KriteriaRow, Integer> colSkor;

    private final MasterDataRepository repo = new MasterDataRepository();
    private SecurityModel security;
    private final List<KriteriaRow> rows = new ArrayList<>();

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));

        imgFoto.setClip(new Circle(28, 28, 28));
        imgFoto.setPreserveRatio(false);

        dpTanggal.setValue(LocalDate.now());
        DateUtil.configurePicker(dpTanggal);
        txtPenilai.setText(SessionManager.getInstance().getDisplayName());

        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().kriteria.getKodeKriteria()));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().kriteria.getNamaKriteria()));
        colPanduan.setCellValueFactory(c -> new SimpleStringProperty(buildPanduanText(c.getValue())));

        colSkor.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<Integer> cb = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));

            {
                cb.setMaxWidth(Double.MAX_VALUE);
                cb.setPrefHeight(34.0);
                cb.setMinHeight(34.0);
                cb.setStyle("-fx-padding: 1px 4px;");
                cb.setPromptText("Pilih Level Skor");
                cb.setCellFactory(lv -> new ListCell<>() {
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            KriteriaRow row = getTableRow() != null ? getTableRow().getItem() : null;
                            String desc = row != null ? row.skalaMap.get(item) : null;
                            setText(desc != null ? item + " — " + desc : String.valueOf(item));
                        }
                    }
                });
                cb.setButtonCell(new ListCell<>() {
                    {
                        setStyle("-fx-padding: 2px 6px; -fx-alignment: CENTER_LEFT;");
                    }

                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText("Pilih Level Skor");
                        } else {
                            setText("Skor " + item);
                        }
                    }
                });
                cb.setOnAction(e -> {
                    KriteriaRow row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) {
                        row.skor = cb.getValue();
                        tableView.refresh();
                    }
                });
                setStyle("-fx-padding: 4px 12px; -fx-alignment: CENTER_LEFT;");
            }

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    KriteriaRow row = getTableRow().getItem();
                    cb.setValue(row.skor);
                    StringBuilder tip = new StringBuilder();
                    for (int s = 1; s <= 5; s++) {
                        String d = row.skalaMap.get(s);
                        if (d != null) {
                            if (tip.length() > 0) tip.append("\n");
                            tip.append("Skor ").append(s).append(": ").append(d);
                        }
                    }
                    cb.setTooltip(tip.length() > 0 ? new Tooltip(tip.toString()) : null);
                    setGraphic(cb);
                }
            }
        });

        tableView.setFixedCellSize(52.0);
        TableCellHelper.forwardScrollToParent(tableView);
    }

    public void isiSecurity(SecurityModel m) {
        this.security = m;
        lblNamaSecurity.setText(m.getNamaLengkap());
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        String jab = m.getNamaJabatan() != null ? m.getNamaJabatan() : "-";
        String lok = m.getLokasiPenempatan() != null ? m.getLokasiPenempatan() : "Belum Ditempatkan";
        lblMetaSecurity.setText(m.getNik() + "  •  " + jab + "  •  " + lok);

        boolean fotoLoaded = false;
        if (m.getFotoProfil() != null && !m.getFotoProfil().isBlank()) {
            File f = new File(m.getFotoProfil());
            if (f.exists()) {
                Image img = new Image(f.toURI().toString());
                double w = img.getWidth();
                double h = img.getHeight();
                if (w > 0 && h > 0) {
                    double size = Math.min(w, h);
                    imgFoto.setViewport(new Rectangle2D((w - size) / 2.0, (h - size) / 2.0, size, size));
                }
                imgFoto.setImage(img);
                lblInisial.setVisible(false);
                fotoLoaded = true;
            }
        }
        if (!fotoLoaded && m.getNamaLengkap() != null && !m.getNamaLengkap().isBlank()) {
            imgFoto.setImage(null);
            lblInisial.setVisible(true);
            String[] parts = m.getNamaLengkap().trim().split("\\s+");
            lblInisial.setText(parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
                    : m.getNamaLengkap().substring(0, Math.min(2, m.getNamaLengkap().length())).toUpperCase());
        }

        loadPenilaian();
    }

    private String buildPanduanText(KriteriaRow row) {
        if (row.skalaMap.isEmpty()) {
            return "Peringatan: Data skala penilaian tidak ditemukan untuk " + row.kriteria.getKodeKriteria() + ".";
        }
        if (row.skor != null) {
            String desc = row.skalaMap.get(row.skor);
            if (desc != null && !desc.isBlank()) {
                return "Skor " + row.skor + ": " + desc;
            }
            return "Peringatan: Deskripsi untuk Skor " + row.skor + " tidak ditemukan.";
        }
        return row.kriteria.getKeterangan() != null && !row.kriteria.getKeterangan().isBlank()
                ? row.kriteria.getKeterangan()
                : "Pilih skor (1–5) untuk melihat deskripsi skala.";
    }

    private void loadPenilaian() {
        if (security == null) return;
        AsyncUtil.runAsync(() -> {
            List<KriteriaSpkModel> kriteria = repo.findAllKriteria();
            Map<String, Integer> existing = repo.findPenilaianByNik(security.getNik());
            return new Object[]{kriteria, existing};
        }, res -> {
            @SuppressWarnings("unchecked")
            List<KriteriaSpkModel> kriteria = (List<KriteriaSpkModel>) res[0];
            @SuppressWarnings("unchecked")
            Map<String, Integer> existing = (Map<String, Integer>) res[1];

            rows.clear();
            List<String> missingSkalaCodes = new ArrayList<>();
            for (KriteriaSpkModel k : kriteria) {
                Integer val = existing.get(k.getKodeKriteria());
                Map<Integer, String> skalaMap = new LinkedHashMap<>();
                for (DetailSkalaKriteriaModel d : k.getDetailSkala()) {
                    skalaMap.put(d.getSkor(), d.getDeskripsiSkor());
                }
                if (skalaMap.size() < 5) {
                    missingSkalaCodes.add(k.getKodeKriteria());
                }
                rows.add(new KriteriaRow(k, val, skalaMap));
            }
            tableView.setItems(FXCollections.observableArrayList(rows));
            tableView.setPrefHeight(46.0 + Math.max(1, rows.size()) * 52.0);
            tableView.setMinHeight(46.0 + Math.max(1, rows.size()) * 52.0);

            if (!kriteria.isEmpty()) {
                String first = kriteria.get(0).getKodeKriteria();
                String last = kriteria.get(kriteria.size() - 1).getKodeKriteria();
                lblMatriksTitle.setText("Matriks Asesmen Kriteria (" + first + " – " + last + ")");
            }
            if (!missingSkalaCodes.isEmpty()) {
                ConfirmDialog.warning(tableView.getScene().getWindow(), "Data Skala Belum Lengkap",
                        "Deskripsi skala penilaian (1–5) belum lengkap atau tidak ditemukan untuk kriteria: "
                                + String.join(", ", missingSkalaCodes) + ".");
            }
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    @FXML
    private void handleSimpan() {
        if (security == null) return;
        Map<String, Integer> scores = new LinkedHashMap<>();
        List<String> belumDiisi = new ArrayList<>();
        for (KriteriaRow r : rows) {
            if (r.skor == null || r.skor < 1 || r.skor > 5) {
                belumDiisi.add(r.kriteria.getKodeKriteria());
            } else {
                scores.put(r.kriteria.getKodeKriteria(), r.skor);
            }
        }
        if (!belumDiisi.isEmpty()) {
            ConfirmDialog.warning(tableView.getScene().getWindow(), "Validasi Penilaian",
                    "Semua kriteria wajib diberi skor (1–5). Belum diisi: " + String.join(", ", belumDiisi));
            return;
        }
        String penilai = txtPenilai.getText() == null || txtPenilai.getText().isBlank()
                ? "Admin Operasional" : txtPenilai.getText().trim();
        LocalDate tgl = dpTanggal.getValue() != null ? dpTanggal.getValue() : LocalDate.now();

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try {
                repo.savePenilaianBatch(security.getNik(), scores, tgl, penilai);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(tableView.getScene().getWindow(), "Berhasil", "Penilaian kompetensi berhasil disimpan.");
            handleKembali();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml",
                "Master Data", "Data Security", null
        );
    }

    public static class KriteriaRow {
        public final KriteriaSpkModel kriteria;
        public Integer skor;
        public final Map<Integer, String> skalaMap;

        public KriteriaRow(KriteriaSpkModel kriteria, Integer skor, Map<Integer, String> skalaMap) {
            this.kriteria = kriteria;
            this.skor = skor;
            this.skalaMap = skalaMap != null ? skalaMap : new LinkedHashMap<>();
        }
    }
}
