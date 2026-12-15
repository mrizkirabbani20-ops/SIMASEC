package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.TimePickerField;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.AbsensiModel;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Model.ShiftModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;

public class TambahAbsensiController {

    @FXML private Label lblTitle;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<LokasiModel> cbLokasi;
    @FXML private ComboBox<ShiftModel> cbShift;
    @FXML private ComboBox<String> cbStatus;
    @FXML private DatePicker dpTanggal;
    @FXML private TimePickerField tpJamMasuk, tpJamPulang;
    @FXML private TextArea txtKeterangan;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final OperasionalRepository opRepo = new OperasionalRepository();
    private boolean isEdit = false;
    private int editId = 0;
    private AbsensiModel editTarget;

    private List<SecurityModel> allSecurities = List.of();
    private Map<String, JadwalModel> jadwalByNikOnDate = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));

        dpTanggal.setValue(LocalDate.now());
        DateUtil.configurePicker(dpTanggal);
        cbLokasi.setDisable(true);
        cbShift.setDisable(true);

        cbStatus.setItems(FXCollections.observableArrayList("Hadir", "Terlambat", "Izin", "Sakit", "Alpha"));
        cbStatus.getSelectionModel().selectFirst();

        cbSecurity.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SecurityModel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(cbSecurity.getPromptText());
                    setStyle("-fx-text-fill: #64748B;");
                } else {
                    setText(item.toString());
                    setStyle("");
                }
            }
        });

        cbSecurity.valueProperty().addListener((o, a, sec) -> {
            if (sec != null) {
                applyScheduleForSecurity(sec);
            }
        });
        dpTanggal.valueProperty().addListener((o, a, newDate) -> {
            if (newDate != null) {
                refreshScheduledSecuritiesForDate(newDate);
            }
        });
        tpJamMasuk.valueProperty().addListener((o, a, newJam) -> {
            if (!isEdit) {
                autoUpdateStatusFromDateAndTime();
            }
        });

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                masterRepo.findAllLokasi(),
                masterRepo.findAllShift()
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<LokasiModel> loks = (List<LokasiModel>) res[1];
            @SuppressWarnings("unchecked") List<ShiftModel> shifts = (List<ShiftModel>) res[2];

            this.allSecurities = secs;
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbShift.setItems(FXCollections.observableArrayList(shifts));

            LocalDate tgl = dpTanggal.getValue() != null ? dpTanggal.getValue() : LocalDate.now();
            refreshScheduledSecuritiesForDate(tgl);
        }, err -> {
        });
    }

    private void refreshScheduledSecuritiesForDate(LocalDate tgl) {
        AsyncUtil.runAsync(() -> new Object[]{
                opRepo.findJadwalByRange(tgl, tgl),
                opRepo.findAbsensiByRange(tgl, tgl)
        }, res -> {
            @SuppressWarnings("unchecked") List<JadwalModel> jadwals = (List<JadwalModel>) res[0];
            @SuppressWarnings("unchecked") List<AbsensiModel> absensis = (List<AbsensiModel>) res[1];

            Map<String, JadwalModel> map = new LinkedHashMap<>();
            for (JadwalModel j : jadwals) {
                if (j.getNik() != null && !map.containsKey(j.getNik())) {
                    map.put(j.getNik(), j);
                }
            }
            this.jadwalByNikOnDate = map;

            Set<String> alreadyRecordedNiks = new HashSet<>();
            for (AbsensiModel a : absensis) {
                if (a.getNik() != null && (!isEdit || a.getIdAbsensi() != editId)) {
                    alreadyRecordedNiks.add(a.getNik());
                }
            }

            List<SecurityModel> scheduledSecs = allSecurities.stream()
                    .filter(s -> (map.containsKey(s.getNik()) && !alreadyRecordedNiks.contains(s.getNik()))
                            || (editTarget != null && s.getNik().equals(editTarget.getNik())))
                    .collect(Collectors.toList());

            cbSecurity.setItems(FXCollections.observableArrayList(scheduledSecs));
            if (scheduledSecs.isEmpty()) {
                cbSecurity.setPromptText(map.isEmpty()
                        ? "Tidak ada personel terjadwal pada tanggal ini"
                        : "Semua personel terjadwal sudah diabsen");
            } else {
                cbSecurity.setPromptText("Pilih personel security");
            }

            if (editTarget != null) {
                scheduledSecs.stream().filter(s -> s.getNik().equals(editTarget.getNik())).findFirst().ifPresent(cbSecurity::setValue);
                cbLokasi.getItems().stream().filter(l -> l.getKodeLokasi().equals(editTarget.getKodeLokasi())).findFirst().ifPresent(cbLokasi::setValue);
                cbShift.getItems().stream().filter(sh -> sh.getKodeShift().equals(editTarget.getKodeShift())).findFirst().ifPresent(cbShift::setValue);
            } else {
                cbLokasi.setValue(null);
                cbShift.setValue(null);
                if (!scheduledSecs.isEmpty()) {
                    cbSecurity.getSelectionModel().selectFirst();
                } else {
                    cbSecurity.getSelectionModel().clearSelection();
                    cbSecurity.setValue(null);
                    autoUpdateStatusFromDateAndTime();
                }
            }
        }, err -> {
        });
    }

    private void applyScheduleForSecurity(SecurityModel sec) {
        JadwalModel j = jadwalByNikOnDate.get(sec.getNik());
        if (j != null) {
            if (j.getKodeLokasi() != null) {
                cbLokasi.getItems().stream()
                        .filter(l -> j.getKodeLokasi().equals(l.getKodeLokasi()))
                        .findFirst()
                        .ifPresent(cbLokasi::setValue);
            }
            if (j.getKodeShift() != null) {
                cbShift.getItems().stream()
                        .filter(sh -> j.getKodeShift().equals(sh.getKodeShift()))
                        .findFirst()
                        .ifPresent(cbShift::setValue);
            }
        }
        if (!isEdit) {
            autoUpdateStatusFromDateAndTime();
        }
    }

    private void autoUpdateStatusFromDateAndTime() {
        SecurityModel sec = cbSecurity.getValue();
        JadwalModel j = sec != null ? jadwalByNikOnDate.get(sec.getNik()) : null;
        if (j != null && "Libur".equalsIgnoreCase(j.getStatus())) {
            cbStatus.setValue("Izin");
            return;
        }
        LocalTime masuk = tpJamMasuk.getValue();
        ShiftModel shift = cbShift.getValue();
        if (masuk != null && shift != null && shift.getJamMasuk() != null) {
            int tol = Math.max(0, SystemSettingService.getEffectiveSettings().getToleransiTerlambatMenit());
            cbStatus.setValue(masuk.isAfter(shift.getJamMasuk().plusMinutes(tol)) ? "Terlambat" : "Hadir");
            return;
        }
        cbStatus.setValue("Hadir");
    }

    public void isiUntukEdit(AbsensiModel m) {
        this.isEdit = true;
        this.editId = m.getIdAbsensi();
        this.editTarget = m;
        lblTitle.setText("Edit Absensi Personel");
        btnSimpan.setText("Simpan Perubahan");
        dpTanggal.setValue(m.getTanggal());
        tpJamMasuk.setValue(m.getJamMasuk());
        tpJamPulang.setValue(m.getJamPulang());
        if (m.getStatusKehadiran() != null) cbStatus.setValue(m.getStatusKehadiran());
        txtKeterangan.setText(m.getKeterangan());
    }

    @FXML
    private void handleSimpan() {
        if (cbSecurity.getValue() == null || dpTanggal.getValue() == null || cbLokasi.getValue() == null || cbShift.getValue() == null) {
            ConfirmDialog.warning(dpTanggal.getScene().getWindow(), "Validasi Input",
                    "Personel, Tanggal, Lokasi, dan Shift wajib diisi.");
            return;
        }
        AbsensiModel m = new AbsensiModel();
        m.setIdAbsensi(editId);
        m.setNik(cbSecurity.getValue().getNik());
        m.setTanggal(dpTanggal.getValue());
        m.setKodeLokasi(cbLokasi.getValue().getKodeLokasi());
        m.setKodeShift(cbShift.getValue().getKodeShift());
        m.setJamMasuk(tpJamMasuk.getValue());
        m.setJamPulang(tpJamPulang.getValue());
        m.setStatusKehadiran(cbStatus.getValue());
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> opRepo.existsAbsensi(m.getNik(), m.getTanggal(), isEdit ? editId : 0), dup -> {
            if (dup) {
                btnSimpan.setDisable(false);
                ConfirmDialog.warning(dpTanggal.getScene().getWindow(), "Absensi Sudah Tercatat",
                        "Personel ini sudah melakukan input absensi pada tanggal tersebut. Tidak dapat menginput absensi ganda pada hari yang sama.");
                refreshScheduledSecuritiesForDate(m.getTanggal());
                return;
            }
            AsyncUtil.runBg(() -> {
                try { opRepo.saveAbsensi(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
            }, () -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.info(dpTanggal.getScene().getWindow(), "Berhasil", "Absensi berhasil disimpan.");
                handleBatal();
            }, err -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.error(dpTanggal.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
            });
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(dpTanggal.getScene().getWindow(), "Error", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("absensi",
                "/com/mycompany/simasec/views/operasional/Absensi.fxml",
                "Operasional", "Absensi", null);
    }
}
