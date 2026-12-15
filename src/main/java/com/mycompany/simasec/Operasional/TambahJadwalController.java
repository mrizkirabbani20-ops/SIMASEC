package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Model.ShiftModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class TambahJadwalController {

    @FXML private Label lblTitle;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<LokasiModel> cbLokasi;
    @FXML private ComboBox<ShiftModel> cbShift;
    @FXML private ComboBox<String> cbStatus;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtJamKerja;
    @FXML private TextArea txtCatatan;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final OperasionalRepository opRepo = new OperasionalRepository();
    private boolean isEdit = false;
    private int editId = 0;

    private String preNik;
    private LocalDate preTanggal;
    private JadwalModel editTarget;

    private Map<String, PenempatanModel> activePenempatanMap = new LinkedHashMap<>();
    private FilteredList<SecurityModel> filteredSecurities;
    private boolean updatingSecurityText = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));

        dpTanggal.setValue(LocalDate.now());
        DateUtil.configurePicker(dpTanggal);
        cbLokasi.setDisable(true);
        cbStatus.setItems(FXCollections.observableArrayList("Terjadwal", "Selesai", "Izin", "Alpha"));
        cbStatus.getSelectionModel().selectFirst();

        cbShift.valueProperty().addListener((o, a, b) -> {
            if (b != null) txtJamKerja.setText(b.getJamKerjaFormatted());
        });

        setupSearchableSecurityCombo();

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                masterRepo.findAllLokasi(),
                masterRepo.findAllShift(),
                opRepo.findActivePenempatanByNikMap()
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<LokasiModel> loks = (List<LokasiModel>) res[1];
            @SuppressWarnings("unchecked") List<ShiftModel> shifts = (List<ShiftModel>) res[2];
            @SuppressWarnings("unchecked") Map<String, PenempatanModel> penMap = (Map<String, PenempatanModel>) res[3];
            this.activePenempatanMap = penMap;

            List<SecurityModel> placedSecs = secs.stream()
                    .filter(s -> penMap.containsKey(s.getNik())
                            || (editTarget != null && s.getNik().equals(editTarget.getNik())))
                    .collect(Collectors.toList());

            filteredSecurities = new FilteredList<>(FXCollections.observableArrayList(placedSecs), p -> true);
            cbSecurity.setItems(filteredSecurities);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbShift.setItems(FXCollections.observableArrayList(shifts));

            if (editTarget != null) {
                placedSecs.stream().filter(s -> s.getNik().equals(editTarget.getNik())).findFirst().ifPresent(s -> {
                    selectSecurityProgrammatically(s);
                    onSecuritySelected(s);
                });
                loks.stream().filter(l -> l.getKodeLokasi().equals(editTarget.getKodeLokasi())).findFirst().ifPresent(cbLokasi::setValue);
                shifts.stream().filter(sh -> sh.getKodeShift().equals(editTarget.getKodeShift())).findFirst().ifPresent(cbShift::setValue);
            } else {
                if (preNik != null) {
                    placedSecs.stream().filter(s -> s.getNik().equals(preNik)).findFirst().ifPresent(s -> {
                        selectSecurityProgrammatically(s);
                        onSecuritySelected(s);
                    });
                }
                if (preTanggal != null) {
                    dpTanggal.setValue(preTanggal);
                }
                if (!shifts.isEmpty() && cbShift.getValue() == null) cbShift.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    private void setupSearchableSecurityCombo() {
        cbSecurity.setEditable(true);
        cbSecurity.setPromptText("Cari atau pilih security...");
        cbSecurity.setConverter(new StringConverter<>() {
            @Override
            public String toString(SecurityModel s) {
                return s == null ? "" : s.getNik() + " — " + s.getNamaLengkap();
            }
            @Override
            public SecurityModel fromString(String text) {
                if (text == null || text.isBlank() || filteredSecurities == null) return null;
                String clean = text.trim().toLowerCase();
                return filteredSecurities.getSource().stream()
                        .filter(s -> toString(s).equalsIgnoreCase(text.trim())
                                || s.getNik().equalsIgnoreCase(text.trim())
                                || s.getNamaLengkap().toLowerCase().equals(clean))
                        .findFirst()
                        .orElse(null);
            }
        });

        cbSecurity.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (updatingSecurityText || filteredSecurities == null) return;
            SecurityModel selected = cbSecurity.getValue();
            if (selected != null && cbSecurity.getConverter().toString(selected).equals(newVal)) {
                return;
            }
            String kw = newVal == null ? "" : newVal.trim().toLowerCase();
            filteredSecurities.setPredicate(s -> kw.isEmpty()
                    || s.getNamaLengkap().toLowerCase().contains(kw)
                    || s.getNik().toLowerCase().contains(kw));
            if (cbSecurity.isFocused() && !cbSecurity.isShowing()) {
                cbSecurity.show();
            }
        });

        cbSecurity.valueProperty().addListener((obs, oldSec, newSec) -> {
            if (newSec != null) {
                updatingSecurityText = true;
                try {
                    cbSecurity.getEditor().setText(cbSecurity.getConverter().toString(newSec));
                } finally {
                    updatingSecurityText = false;
                }
                onSecuritySelected(newSec);
            }
        });
    }

    private void selectSecurityProgrammatically(SecurityModel s) {
        updatingSecurityText = true;
        try {
            cbSecurity.setValue(s);
            cbSecurity.getEditor().setText(cbSecurity.getConverter().toString(s));
        } finally {
            updatingSecurityText = false;
        }
    }

    private void onSecuritySelected(SecurityModel sec) {
        PenempatanModel p = activePenempatanMap.get(sec.getNik());
        if (p == null) return;

        if (p.getKodeLokasi() != null && cbLokasi.getItems() != null) {
            cbLokasi.getItems().stream()
                    .filter(l -> p.getKodeLokasi().equals(l.getKodeLokasi()))
                    .findFirst()
                    .ifPresent(cbLokasi::setValue);
        }

        LocalDate minDate = p.getTanggalMulai();
        LocalDate maxDate = p.getTanggalSelesai();

        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) return;
                boolean outOfRange = (minDate != null && item.isBefore(minDate))
                        || (maxDate != null && item.isAfter(maxDate));
                if (outOfRange) {
                    setDisable(true);
                    setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #94A3B8;");
                }
            }
        });

        LocalDate cur = dpTanggal.getValue();
        if (cur == null || (minDate != null && cur.isBefore(minDate)) || (maxDate != null && cur.isAfter(maxDate))) {
            LocalDate today = LocalDate.now();
            if (minDate != null && !today.isBefore(minDate) && (maxDate == null || !today.isAfter(maxDate))) {
                dpTanggal.setValue(today);
            } else if (minDate != null) {
                dpTanggal.setValue(minDate);
            }
        }
    }

    public void siapkanBaru(String nik, LocalDate tanggal) {
        this.preNik = nik;
        this.preTanggal = tanggal;
    }

    public void isiUntukEdit(JadwalModel m) {
        this.isEdit = true;
        this.editId = m.getIdJadwal();
        this.editTarget = m;
        lblTitle.setText("Edit Jadwal Kerja Personel Security");
        btnSimpan.setText("Simpan Perubahan");
        dpTanggal.setValue(m.getTanggal());
        txtJamKerja.setText(m.getJamKerja());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());
        txtCatatan.setText(m.getCatatan());
    }

    @FXML
    private void handleSimpan() {
        SecurityModel sec = cbSecurity.getValue();
        if (sec == null || cbLokasi.getValue() == null || cbShift.getValue() == null || dpTanggal.getValue() == null) {
            ConfirmDialog.warning(dpTanggal.getScene().getWindow(), "Validasi Input",
                    "Personel, Tanggal, Lokasi, dan Shift wajib diisi.");
            return;
        }
        PenempatanModel p = activePenempatanMap.get(sec.getNik());
        LocalDate tgl = dpTanggal.getValue();
        if (p != null) {
            if ((p.getTanggalMulai() != null && tgl.isBefore(p.getTanggalMulai()))
                    || (p.getTanggalSelesai() != null && tgl.isAfter(p.getTanggalSelesai()))) {
                ConfirmDialog.warning(dpTanggal.getScene().getWindow(), "Tanggal Di Luar Periode Penempatan",
                        "Tanggal jadwal harus berada di antara " + DateUtil.formatDate(p.getTanggalMulai())
                                + " s/d " + DateUtil.formatDate(p.getTanggalSelesai()) + ".");
                return;
            }
        }

        JadwalModel m = new JadwalModel();
        m.setIdJadwal(editId);
        m.setNik(sec.getNik());
        m.setKodeLokasi(cbLokasi.getValue().getKodeLokasi());
        m.setTanggal(tgl);
        m.setKodeShift(cbShift.getValue().getKodeShift());
        m.setJamKerja(txtJamKerja.getText());
        m.setStatus(cbStatus.getValue());
        m.setCatatan(ValidationUtil.safeTrim(txtCatatan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try { opRepo.saveJadwal(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(dpTanggal.getScene().getWindow(), "Berhasil", "Jadwal berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(dpTanggal.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/Jadwal.fxml",
                "Operasional", "Jadwal", null);
    }
}
