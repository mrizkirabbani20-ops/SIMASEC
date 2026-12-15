package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Model.RekomendasiSpkModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.SpkService;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

public class RekomendasiPenempatanController {

    @FXML private ComboBox<LokasiModel> cbLokasi;
    @FXML private ComboBox<String> cbFilterStatus;
    @FXML private StackPane icoKpiBertugas, icoKpiBebas;
    @FXML private Label lblBertugas, lblBebas, lblMetodeInfo;
    @FXML private Button btnHitung, btnKembali;
    @FXML private TableView<RekomendasiSpkModel> tableView;
    @FXML private TableColumn<RekomendasiSpkModel, String> colRank, colNikNama, colJabatan, colSkor, colStatus;
    @FXML private TableColumn<RekomendasiSpkModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final SpkService spkService = new SpkService();
    private final PaginationComponent<RekomendasiSpkModel> pagination = new PaginationComponent<>();
    private List<RekomendasiSpkModel> masterResults = new ArrayList<>();

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnHitung.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        icoKpiBertugas.getChildren().setAll(IconHelper.icon(IconHelper.SHIELD, 18, "#00210F"));
        icoKpiBebas.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#001B3D"));

        colRank.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getPeringkat()));
        colRank.setCellFactory(TableCellHelper.monoCell());
        colNikNama.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNik() + " • " + c.getValue().getNamaSecurity()));
        colJabatan.setCellValueFactory(new PropertyValueFactory<>("jabatan"));
        colSkor.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.3f", c.getValue().getSkorAkhir())));
        colSkor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    RekomendasiSpkModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    int ambang = SystemSettingService.getEffectiveSettings().getAmbangSkorSpk();
                    boolean meets = row != null && (row.getSkorAkhir() * 100.0) >= ambang;
                    setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-weight: bold;"
                            + (meets ? " -fx-text-fill: #006C46;" : " -fx-text-fill: #B45309;"));
                }
            }
        });
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusPenempatan"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());

        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnPilih = new Button("Pilih");
            {
                btnPilih.setOnAction(e -> {
                    RekomendasiSpkModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) pilihKandidat(row);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                RekomendasiSpkModel row = (!empty && getTableRow() != null) ? getTableRow().getItem() : null;
                if (empty || row == null) {
                    setGraphic(null);
                } else {
                    boolean bertugas = "Bertugas".equalsIgnoreCase(row.getStatusPenempatan());
                    btnPilih.getStyleClass().setAll("btn-pilih-spk");
                    btnPilih.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                    btnPilih.setDisable(bertugas);
                    btnPilih.setText(bertugas ? "Bertugas" : "Pilih");
                    btnPilih.setTooltip(new Tooltip(bertugas
                            ? "Personel ini sudah memiliki penempatan aktif"
                            : "Pilih kandidat untuk penempatan"));
                    setGraphic(btnPilih);
                }
            }
        });

        cbFilterStatus.setItems(FXCollections.observableArrayList(
                "Hanya Bebas Tugas", "Semua Status", "Sedang Bertugas"));
        cbFilterStatus.getSelectionModel().selectFirst();
        cbFilterStatus.valueProperty().addListener((o, a, b) -> applyFilter());

        tableView.setPlaceholder(new Label("Pilih lokasi tujuan lalu klik Hitung & Tampilkan Rekomendasi Kandidat."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbLokasi.setConverter(new StringConverter<>() {
            @Override
            public String toString(LokasiModel m) {
                if (m == null) return "";
                String tipe = m.getTipeArea() != null && !m.getTipeArea().isBlank()
                        ? " (" + m.getTipeArea() + ")" : "";
                return m.getKodeLokasi() + " — " + m.getNamaLokasi() + tipe;
            }
            @Override
            public LokasiModel fromString(String s) {
                return null;
            }
        });

        AsyncUtil.runAsync(() -> new Object[]{
            masterRepo.findAllLokasi(),
            masterRepo.findAllKriteria().size()
        }, res -> {
            @SuppressWarnings("unchecked")
            java.util.List<LokasiModel> list = (java.util.List<LokasiModel>) res[0];
            int jmlKriteria = (Integer) res[1];
            lblMetodeInfo.setText("Metode SAW • " + jmlKriteria + " Kriteria");
            cbLokasi.setItems(FXCollections.observableArrayList(list));
            if (!list.isEmpty()) {
                cbLokasi.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    @FXML
    private void handleHitung() {
        LokasiModel lok = cbLokasi.getValue();
        if (lok == null) {
            ConfirmDialog.warning(tableView.getScene().getWindow(), "Pilih Lokasi", "Silakan pilih lokasi terlebih dahulu.");
            return;
        }
        btnHitung.setDisable(true);
        AsyncUtil.runAsync(() -> spkService.hitungRekomendasiLokasi(lok.getKodeLokasi(), lok.getTipeArea()), list -> {
            btnHitung.setDisable(false);
            masterResults = list;
            long bertugas = list.stream().filter(r -> "Bertugas".equalsIgnoreCase(r.getStatusPenempatan())).count();
            lblBertugas.setText(String.valueOf(bertugas));
            lblBebas.setText(String.valueOf(list.size() - bertugas));
            applyFilter();
        }, err -> {
            btnHitung.setDisable(false);
            ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menghitung SPK", err.getMessage());
        });
    }

    private void applyFilter() {
        String filter = cbFilterStatus.getValue();
        List<RekomendasiSpkModel> filtered;
        if ("Hanya Bebas Tugas".equals(filter)) {
            filtered = masterResults.stream()
                    .filter(r -> !"Bertugas".equalsIgnoreCase(r.getStatusPenempatan()))
                    .collect(Collectors.toList());
        } else if ("Sedang Bertugas".equals(filter)) {
            filtered = masterResults.stream()
                    .filter(r -> "Bertugas".equalsIgnoreCase(r.getStatusPenempatan()))
                    .collect(Collectors.toList());
        } else {
            filtered = masterResults;
        }
        pagination.setItems(filtered);
    }

    private void pilihKandidat(RekomendasiSpkModel row) {
        int ambang = SystemSettingService.getEffectiveSettings().getAmbangSkorSpk();
        double persen = row.getSkorAkhir() * 100.0;
        if (persen < ambang) {
            boolean lanjut = ConfirmDialog.confirm(tableView.getScene().getWindow(),
                    "Skor Di Bawah Ambang Batas",
                    String.format("Skor kandidat %s (%.1f%%) berada di bawah ambang batas rekomendasi SPK (%d%%).\nTetap lanjutkan ke penempatan?",
                            row.getNamaSecurity(), persen, ambang));
            if (!lanjut) return;
        }
        LokasiModel lok = cbLokasi.getValue();
        NavigationManager.getInstance().<TambahPenempatanController>navigate(
                "penempatan",
                "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml",
                "Operasional", "Penempatan", "Tambah Penempatan (SPK)",
                c -> c.siapkanDariRekomendasi(row.getNik(), lok)
        );
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/Penempatan.fxml",
                "Operasional", "Penempatan", null);
    }
}
