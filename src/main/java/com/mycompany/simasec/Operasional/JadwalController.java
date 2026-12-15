package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

public class JadwalController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiPersonel, icoKpiClient, icoKpiLokasi;
    @FXML private Label lblTotalSecurity, lblTotalClient, lblTotalLokasi, lblMonthYear;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbLokasi, cbShift, cbWeekRange;
    @FXML private TableView<WeeklyRow> tableView;
    @FXML private TableColumn<WeeklyRow, String> colPersonel;
    @FXML private TableColumn<WeeklyRow, JadwalCell> colMon, colTue, colWed, colThu, colFri, colSat, colSun;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository opRepo = new OperasionalRepository();
    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final PaginationComponent<WeeklyRow> pagination = new PaginationComponent<>();

    private LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
    private List<WeeklyRow> allRows = new ArrayList<>();
    private final List<LocalDate> weekOptions = new ArrayList<>();
    private boolean updatingWeekCombo = false;

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.JADWAL_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiPersonel.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#00210F"));
        icoKpiClient.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 18, "#001B3D"));
        icoKpiLokasi.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 18, "#321200"));

        colPersonel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().security.getNamaLengkap()));
        setupDayColumn(colMon, 0);
        setupDayColumn(colTue, 1);
        setupDayColumn(colWed, 2);
        setupDayColumn(colThu, 3);
        setupDayColumn(colFri, 4);
        setupDayColumn(colSat, 5);
        setupDayColumn(colSun, 6);

        tableView.setPlaceholder(new Label("Belum ada data personel/jadwal."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbShift.valueProperty().addListener((o, a, b) -> applyFilter());
        cbWeekRange.getSelectionModel().selectedIndexProperty().addListener((o, a, idx) -> {
            if (!updatingWeekCombo && idx != null && idx.intValue() >= 0 && idx.intValue() < weekOptions.size()) {
                weekStart = weekOptions.get(idx.intValue());
                loadWeek();
            }
        });

        loadWeek();
    }

    private void setupDayColumn(TableColumn<WeeklyRow, JadwalCell> col, int dayOffset) {
        col.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().days[dayOffset]));
        col.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(JadwalCell item, boolean empty) {
                super.updateItem(item, empty);
                setAlignment(Pos.CENTER);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                if (item.jadwal != null) {
                    String shiftName = item.jadwal.getNamaShift() != null ? item.jadwal.getNamaShift() : item.jadwal.getKodeShift();
                    String shortLabel = shortShiftLabel(shiftName);
                    Button pill = new Button(shortLabel);
                    pill.getStyleClass().add("shift-pill");
                    String low = shiftName.toLowerCase();
                    if ("Libur".equalsIgnoreCase(item.jadwal.getStatus()) || low.contains("libur")) {
                        pill.setText("Libur");
                        pill.getStyleClass().add("shift-pill-libur");
                    } else if (low.contains("pagi")) {
                        pill.getStyleClass().add("shift-pill-pagi");
                    } else if (low.contains("siang")) {
                        pill.getStyleClass().add("shift-pill-siang");
                    } else if (low.contains("malam")) {
                        pill.getStyleClass().add("shift-pill-malam");
                    } else {
                        pill.getStyleClass().add("shift-pill-libur");
                    }
                    String tipText = shiftName
                            + (item.jadwal.getNamaLokasi() != null ? " • " + item.jadwal.getNamaLokasi() : "")
                            + (item.jadwal.getJamKerja() != null ? "\n" + item.jadwal.getJamKerja() : "");
                    pill.setTooltip(new Tooltip(tipText));
                    pill.setOnAction(e -> bukaDetail(item.jadwal));
                    setGraphic(pill);
                } else {
                    if (AuthorizationService.hasPermission(Permission.JADWAL_CREATE)) {
                        Button btnAdd = new Button("+");
                        btnAdd.getStyleClass().add("btn-icon");
                        btnAdd.setOnAction(e -> bukaTambahBaru(item.nik, item.tanggal));
                        setGraphic(btnAdd);
                    } else {
                        Label lblEmpty = new Label("-");
                        lblEmpty.setStyle("-fx-text-fill: #94A3B8;");
                        setGraphic(lblEmpty);
                    }
                }
            }
        });
    }

    private String shortShiftLabel(String shiftName) {
        if (shiftName == null) return "-";
        String low = shiftName.toLowerCase();
        if (low.contains("pagi")) return "Pagi";
        if (low.contains("siang")) return "Siang";
        if (low.contains("malam")) return "Malam";
        if (low.contains("libur")) return "Libur";
        return shiftName;
    }

    private void rebuildWeekSelector() {
        updatingWeekCombo = true;
        weekOptions.clear();
        List<String> labels = new ArrayList<>();
        DateTimeFormatter shortFmt = DateTimeFormatter.ofPattern("dd MMM", DateUtil.LOCALE_ID);
        for (int i = -2; i <= 2; i++) {
            LocalDate start = weekStart.plusWeeks(i);
            LocalDate end = start.plusDays(6);
            weekOptions.add(start);
            int weekOfMonth = ((start.getDayOfMonth() - 1) / 7) + 1;
            labels.add("Minggu " + weekOfMonth + " (" + start.getDayOfMonth() + "–" + end.format(shortFmt) + ")");
        }
        cbWeekRange.setItems(FXCollections.observableArrayList(labels));
        cbWeekRange.getSelectionModel().select(2);
        updatingWeekCombo = false;
    }

    private void loadWeek() {
        LocalDate weekEnd = weekStart.plusDays(6);
        String monthText = weekStart.format(DateUtil.FMT_MONTH_YEAR);
        lblMonthYear.setText(Character.toUpperCase(monthText.charAt(0)) + monthText.substring(1));
        rebuildWeekSelector();

        DateTimeFormatter dayNum = DateTimeFormatter.ofPattern("d");
        colMon.setText("Sen " + weekStart.format(dayNum));
        colTue.setText("Sel " + weekStart.plusDays(1).format(dayNum));
        colWed.setText("Rab " + weekStart.plusDays(2).format(dayNum));
        colThu.setText("Kam " + weekStart.plusDays(3).format(dayNum));
        colFri.setText("Jum " + weekStart.plusDays(4).format(dayNum));
        colSat.setText("Sab " + weekStart.plusDays(5).format(dayNum));
        colSun.setText("Min " + weekStart.plusDays(6).format(dayNum));

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                opRepo.findJadwalByRange(weekStart, weekEnd),
                opRepo.findActivePenempatanByNikMap()
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<JadwalModel> jadwals = (List<JadwalModel>) res[1];
            @SuppressWarnings("unchecked") Map<String, PenempatanModel> penMap = (Map<String, PenempatanModel>) res[2];

            Map<String, JadwalModel> map = new HashMap<>();
            for (JadwalModel j : jadwals) {
                map.put(j.getNik() + "|" + j.getTanggal(), j);
            }

            allRows = new ArrayList<>();
            for (SecurityModel s : secs) {
                if (!"Aktif".equalsIgnoreCase(s.getStatus())) continue;
                if (!penMap.containsKey(s.getNik())) continue;
                WeeklyRow row = new WeeklyRow(s);
                for (int d = 0; d < 7; d++) {
                    LocalDate tgl = weekStart.plusDays(d);
                    row.days[d] = new JadwalCell(s.getNik(), tgl, map.get(s.getNik() + "|" + tgl));
                }
                allRows.add(row);
            }

            lblTotalSecurity.setText(String.valueOf(allRows.size()));
            lblTotalClient.setText(String.valueOf(jadwals.stream().map(JadwalModel::getNamaClient).filter(c -> c != null && !c.isBlank()).distinct().count()));
            lblTotalLokasi.setText(String.valueOf(jadwals.stream().map(JadwalModel::getKodeLokasi).filter(l -> l != null).distinct().count()));

            List<String> loks = new ArrayList<>();
            loks.add("Semua Lokasi");
            jadwals.stream().map(JadwalModel::getNamaLokasi).filter(l -> l != null && !l.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            List<String> shifts = new ArrayList<>();
            shifts.add("Semua Shift");
            jadwals.stream().map(JadwalModel::getNamaShift).filter(sh -> sh != null && !sh.isBlank()).distinct().sorted().forEach(shifts::add);
            cbShift.setItems(FXCollections.observableArrayList(shifts));
            cbShift.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String lok = cbLokasi.getValue();
        String shf = cbShift.getValue();

        List<WeeklyRow> filtered = allRows.stream().filter(r -> {
            boolean matchKw = kw.isEmpty()
                    || r.security.getNamaLengkap().toLowerCase().contains(kw)
                    || r.security.getNik().toLowerCase().contains(kw);
            boolean matchLok = lok == null || "Semua Lokasi".equals(lok) || hasLokasi(r, lok);
            boolean matchShf = shf == null || "Semua Shift".equals(shf) || hasShift(r, shf);
            return matchKw && matchLok && matchShf;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    private boolean hasLokasi(WeeklyRow r, String lok) {
        for (JadwalCell c : r.days) {
            if (c.jadwal != null && lok.equalsIgnoreCase(c.jadwal.getNamaLokasi())) return true;
        }
        return false;
    }

    private boolean hasShift(WeeklyRow r, String shf) {
        for (JadwalCell c : r.days) {
            if (c.jadwal != null && shf.equalsIgnoreCase(c.jadwal.getNamaShift())) return true;
        }
        return false;
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbLokasi.getSelectionModel().selectFirst();
        cbShift.getSelectionModel().selectFirst();
    }

    @FXML
    private void handlePrevWeek() {
        weekStart = weekStart.minusWeeks(1);
        loadWeek();
    }

    @FXML
    private void handleNextWeek() {
        weekStart = weekStart.plusWeeks(1);
        loadWeek();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/TambahJadwal.fxml",
                "Operasional", "Jadwal", "Atur Jadwal Personel", null);
    }

    private void bukaTambahBaru(String nik, LocalDate tanggal) {
        NavigationManager.getInstance().<TambahJadwalController>navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/TambahJadwal.fxml",
                "Operasional", "Jadwal", "Atur Jadwal Personel", c -> c.siapkanBaru(nik, tanggal));
    }

    private void bukaDetail(JadwalModel j) {
        NavigationManager.getInstance().<DetailJadwalController>navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/DetailJadwal.fxml",
                "Operasional", "Jadwal", "Detail Jadwal", c -> c.isiDetail(j));
    }

    public static class WeeklyRow {
        final SecurityModel security;
        final JadwalCell[] days = new JadwalCell[7];

        WeeklyRow(SecurityModel security) {
            this.security = security;
        }
    }

    public static class JadwalCell {
        final String nik;
        final LocalDate tanggal;
        final JadwalModel jadwal;

        JadwalCell(String nik, LocalDate tanggal, JadwalModel jadwal) {
            this.nik = nik;
            this.tanggal = tanggal;
            this.jadwal = jadwal;
        }
    }
}
