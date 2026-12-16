package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.AuthorizationService;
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
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class DataSecurityController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiIzin, icoKpiNon;
    @FXML private Label lblTotal, lblAktif, lblIzin, lblNonAktif, lblPctAktif, lblPctIzin, lblPctNon;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus, cbJabatan;
    @FXML private TableView<SecurityModel> tableView;
    @FXML private TableColumn<SecurityModel, String> colNik, colNama, colJabatan, colLokasi, colStatus;
    @FXML private TableColumn<SecurityModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<SecurityModel> pagination = new PaginationComponent<>();
    private List<SecurityModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.SECURITY_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);

        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 18, "#00210F"));
        icoKpiIzin.getChildren().setAll(IconHelper.icon(IconHelper.EVENT_BUSY, 18, "#321200"));
        icoKpiNon.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#410000"));

        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Izin", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNik.setCellValueFactory(new PropertyValueFactory<>("nik"));
        colNik.setCellFactory(TableCellHelper.monoCell());

        colNama.setCellValueFactory(new PropertyValueFactory<>("namaLengkap"));
        colNama.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    SecurityModel row = getTableRow().getItem();
                    Label lblName = new Label(row.getNamaLengkap());
                    lblName.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #111C2D;");
                    Label lblTelp = new Label(row.getNoTelepon() != null ? row.getNoTelepon() : "-");
                    lblTelp.setStyle("-fx-font-size: 11px; -fx-text-fill: #44474E;");
                    setGraphic(new VBox(1, lblName, lblTelp));
                }
            }
        });

        colJabatan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNamaJabatan() != null ? c.getValue().getNamaJabatan() : "-"));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getLokasiPenempatan() != null ? c.getValue().getLokasiPenempatan() : "Belum Ditempatkan"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(col -> new TableCell<>() {
            private final HBox box = new HBox(4);
            private final Button btnDetail = createActionBtn(IconHelper.VISIBILITY, "#325F9E", "Lihat Detail", "btn-icon");
            private final Button btnEdit = createActionBtn(IconHelper.EDIT, "#0F2747", "Edit Data", "btn-icon");
            private final Button btnStar = new Button();
            private final Button btnDelete = createActionBtn(IconHelper.DELETE, "#BC140D", "Hapus Data", "btn-icon-danger");

            {
                box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                btnStar.getStyleClass().add("btn-icon");
                for (Button b : new Button[]{btnDetail, btnEdit, btnStar, btnDelete}) {
                    b.setMinSize(30, 30);
                    b.setPrefSize(30, 30);
                    b.setMaxSize(30, 30);
                    b.setPadding(javafx.geometry.Insets.EMPTY);
                }
                btnDetail.setOnAction(e -> {
                    SecurityModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) bukaDetail(row);
                });
                btnEdit.setOnAction(e -> {
                    SecurityModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) bukaEdit(row);
                });
                btnStar.setOnAction(e -> {
                    SecurityModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) bukaKompetensi(row);
                });
                btnDelete.setOnAction(e -> {
                    SecurityModel row = getTableRow() != null ? getTableRow().getItem() : null;
                    if (row != null) hapusData(row);
                });
                boolean canUpdate = AuthorizationService.hasPermission(Permission.SECURITY_UPDATE);
                boolean canDelete = AuthorizationService.hasPermission(Permission.SECURITY_DELETE);
                btnEdit.setVisible(canUpdate);
                btnEdit.setManaged(canUpdate);
                btnStar.setVisible(canUpdate);
                btnStar.setManaged(canUpdate);
                btnDelete.setVisible(canDelete);
                btnDelete.setManaged(canDelete);
                box.getChildren().setAll(btnDetail, btnEdit, btnStar, btnDelete);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                SecurityModel row = getTableRow().getItem();
                if (row.isKompetensiLengkap()) {
                    btnStar.setGraphic(IconHelper.icon(IconHelper.STAR, 16, "#EAB308"));
                    btnStar.setTooltip(new Tooltip("Penilaian Kompetensi (Lengkap 100%)"));
                } else {
                    btnStar.setGraphic(IconHelper.iconOutline(IconHelper.STAR, 16, "#74777F", 1.8));
                    btnStar.setTooltip(new Tooltip("Penilaian Kompetensi (Belum Lengkap 100%)"));
                }
                setGraphic(box);
            }
        });

        tableView.setPlaceholder(new Label("Belum ada data security yang sesuai filter."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        cbJabatan.valueProperty().addListener((o, a, b) -> applyFilter());

        loadData();
    }

    private Button createActionBtn(String svgPath, String color, String tooltip, String styleClass) {
        Button btn = new Button();
        btn.setGraphic(IconHelper.icon(svgPath, 16, color));
        btn.getStyleClass().add(styleClass);
        btn.setTooltip(new Tooltip(tooltip));
        return btn;
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllSecurity, list -> {
            masterList = list;
            List<String> jabatans = new ArrayList<>();
            jabatans.add("Semua Jabatan");
            list.stream()
                    .map(SecurityModel::getNamaJabatan)
                    .filter(j -> j != null && !j.isBlank())
                    .distinct()
                    .sorted()
                    .forEach(jabatans::add);
            cbJabatan.setItems(FXCollections.observableArrayList(jabatans));
            cbJabatan.getSelectionModel().selectFirst();
            updateSummary();
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat Data", err.getMessage()));
    }

    private void updateSummary() {
        int total = masterList.size();
        double div = Math.max(1.0, total);
        long aktif = masterList.stream().filter(s -> "Aktif".equalsIgnoreCase(s.getStatus())).count();
        long izin = masterList.stream().filter(s -> "Izin".equalsIgnoreCase(s.getStatus())).count();
        long non = total - aktif - izin;

        lblTotal.setText(String.valueOf(total));
        lblAktif.setText(String.valueOf(aktif));
        lblIzin.setText(String.valueOf(izin));
        lblNonAktif.setText(String.valueOf(non));

        lblPctAktif.setText(String.format("%.0f%% dari total", aktif * 100.0 / div));
        lblPctIzin.setText(String.format("%.0f%% dari total", izin * 100.0 / div));
        lblPctNon.setText(String.format("%.0f%% dari total", non * 100.0 / div));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String st = cbStatus.getValue();
        String jb = cbJabatan.getValue();

        List<SecurityModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getNik() != null && m.getNik().toLowerCase().contains(kw))
                    || (m.getNamaLengkap() != null && m.getNamaLengkap().toLowerCase().contains(kw))
                    || (m.getNoTelepon() != null && m.getNoTelepon().toLowerCase().contains(kw))
                    || (m.getLokasiPenempatan() != null && m.getLokasiPenempatan().toLowerCase().contains(kw));
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getStatus());
            boolean matchJb = jb == null || "Semua Jabatan".equals(jb) || jb.equalsIgnoreCase(m.getNamaJabatan());
            return matchKw && matchSt && matchJb;
        }).collect(Collectors.toList());

        pagination.setItems(filtered);
    }

    @FXML
    private void handleResetFilter() {
        txtSearch.clear();
        cbStatus.getSelectionModel().selectFirst();
        cbJabatan.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/TambahSecurity.fxml",
                "Master Data", "Data Security", "Tambah Security",
                null
        );
    }

    private void bukaDetail(SecurityModel m) {
        NavigationManager.getInstance().<DetailSecurityController>navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/DetailSecurity.fxml",
                "Master Data", "Data Security", "Detail Security",
                c -> c.isiDetail(m)
        );
    }

    private void bukaEdit(SecurityModel m) {
        NavigationManager.getInstance().<TambahSecurityController>navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/TambahSecurity.fxml",
                "Master Data", "Data Security", "Edit Security",
                c -> c.isiUntukEdit(m)
        );
    }

    private void bukaKompetensi(SecurityModel m) {
        NavigationManager.getInstance().<PenilaianKompetensiController>navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/PenilaianKompetensi.fxml",
                "Master Data", "Data Security", "Penilaian Kompetensi",
                c -> c.isiSecurity(m)
        );
    }

    private void hapusData(SecurityModel m) {
        boolean ok = ConfirmDialog.confirm(tableView.getScene().getWindow(),
                "Hapus Security",
                "Yakin ingin menghapus data security " + m.getNamaLengkap() + " (" + m.getNik() + ")?");
        if (!ok) return;

        AsyncUtil.runBg(() -> {
            try {
                repo.deleteSecurity(m.getNik());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", "Data tidak dapat dihapus karena masih digunakan di modul lain."));
    }
}
