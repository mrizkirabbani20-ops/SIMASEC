package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.PengajuanIzinModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

public class TambahPengajuanIzinController {

    @FXML private Label lblTitle, lblFile;
    @FXML private TextField txtNomor, txtLama;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<String> cbJenis;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private TextArea txtAlasan;
    @FXML private Button btnSimpan, btnKembali;
    @FXML private StackPane icoUpload;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final OperasionalRepository opRepo = new OperasionalRepository();
    private boolean isEdit = false;
    private String existingStatus = "Pending";
    private String existingFilePath;
    private File selectedFile;
    private PengajuanIzinModel editTarget;
    private List<SecurityModel> allSecurities = new ArrayList<>();
    private Set<String> activeCutiNiks = new HashSet<>();
    private FilteredList<SecurityModel> filteredSecurities;
    private boolean updatingSecurityText = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 16, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.CHECK_CIRCLE, 16, "#FFFFFF"));
        icoUpload.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
        cbJenis.setItems(FXCollections.observableArrayList(
                "Izin Sakit",
                "Izin Keperluan Keluarga",
                "Izin Urusan Pribadi",
                "Izin Tugas / Pelatihan",
                "Izin Tinjau Lokasi",
                "Izin Lainnya"));
        cbJenis.getSelectionModel().selectFirst();
        setupSearchableSecurityCombo();
        dpMulai.setValue(LocalDate.now());
        dpSelesai.setValue(LocalDate.now());
        DateUtil.configurePicker(dpMulai, dpSelesai);

        dpMulai.valueProperty().addListener((o, a, b) -> updateLama());
        dpSelesai.valueProperty().addListener((o, a, b) -> updateLama());
        updateLama();

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                opRepo.findAllPengajuanIzin(),
                isEdit ? null : opRepo.generateNextNomorPengajuanIzin(LocalDate.now().getYear())
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<PengajuanIzinModel> cutiList = (List<PengajuanIzinModel>) res[1];
            allSecurities = secs;
            LocalDate today = LocalDate.now();
            activeCutiNiks = cutiList.stream()
                    .filter(c -> "Disetujui".equalsIgnoreCase(c.getStatusPengajuan())
                            && c.getTanggalMulai() != null && c.getTanggalSelesai() != null
                            && !today.isBefore(c.getTanggalMulai()) && !today.isAfter(c.getTanggalSelesai()))
                    .map(PengajuanIzinModel::getNik)
                    .collect(Collectors.toSet());
            refreshSecurityCombo();
            if (res[2] != null && !isEdit) {
                txtNomor.setText((String) res[2]);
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
                return s == null ? "" : s.getNik() + " \u2014 " + s.getNamaLengkap();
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
            }
        });
    }

    private boolean isInactiveSecurity(SecurityModel s) {
        if (s == null || s.getStatus() == null) return false;
        String lower = s.getStatus().trim().toLowerCase();
        return lower.equals("nonaktif") || lower.equals("non-aktif") || lower.equals("resign");
    }

    private void refreshSecurityCombo() {
        String editNik = editTarget != null ? editTarget.getNik() : null;
        List<SecurityModel> filtered = allSecurities.stream()
                .filter(s -> (editNik != null && editNik.equals(s.getNik()))
                        || (!isInactiveSecurity(s) && !activeCutiNiks.contains(s.getNik())))
                .collect(Collectors.toList());
        filteredSecurities = new FilteredList<>(FXCollections.observableArrayList(filtered), p -> true);
        cbSecurity.setItems(filteredSecurities);
        if (editNik != null) {
            filtered.stream().filter(s -> editNik.equals(s.getNik())).findFirst().ifPresent(s -> {
                updatingSecurityText = true;
                try {
                    cbSecurity.setValue(s);
                    cbSecurity.getEditor().setText(cbSecurity.getConverter().toString(s));
                } finally {
                    updatingSecurityText = false;
                }
            });
        }
    }

    public void isiUntukEdit(PengajuanIzinModel m) {
        this.isEdit = true;
        this.editTarget = m;
        this.existingStatus = m.getStatusPengajuan();
        this.existingFilePath = m.getFilePengajuan();
        lblTitle.setText("Edit Pengajuan Izin");
        btnSimpan.setText("Simpan Perubahan");

        txtNomor.setText(m.getNomorPengajuan());
        if (m.getJenisPengajuan() != null) cbJenis.setValue(m.getJenisPengajuan());
        dpMulai.setValue(m.getTanggalMulai());
        dpSelesai.setValue(m.getTanggalSelesai());
        txtAlasan.setText(m.getAlasan());
        if (existingFilePath != null && !existingFilePath.isBlank()) {
            lblFile.setText(new File(existingFilePath).getName());
        }
        updateLama();
        refreshSecurityCombo();
    }

    private void updateLama() {
        long days = DateUtil.daysBetweenInclusive(dpMulai.getValue(), dpSelesai.getValue());
        txtLama.setText(days > 0 ? days + " Hari" : "0 Hari");
    }

    @FXML
    private void handlePilihFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih Dokumen Pendukung");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokumen/Gambar", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File file = fc.showOpenDialog(txtNomor.getScene().getWindow());
        if (file != null) {
            selectedFile = file;
            lblFile.setText(file.getName());
        }
    }

    @FXML
    private void handleSimpan() {
        long lama = DateUtil.daysBetweenInclusive(dpMulai.getValue(), dpSelesai.getValue());
        if (cbSecurity.getValue() == null || dpMulai.getValue() == null || dpSelesai.getValue() == null
                || lama <= 0 || ValidationUtil.isBlank(txtAlasan.getText())) {
            ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Validasi Input",
                    "Personel, Tanggal Mulai/Selesai yang valid, dan Alasan wajib diisi.");
            return;
        }
        int maxIzin = SystemSettingService.getEffectiveSettings().getMaxLamaIzinHari();
        if (lama > maxIzin) {
            ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Melebihi Batas Maksimal Izin",
                    "Lama pengajuan izin (" + lama + " hari) melebihi batas maksimal yang ditetapkan (" + maxIzin + " hari).");
            return;
        }

        PengajuanIzinModel m = new PengajuanIzinModel();
        m.setNomorPengajuan(txtNomor.getText());
        m.setNik(cbSecurity.getValue().getNik());
        m.setJenisPengajuan(cbJenis.getValue());
        m.setTanggalMulai(dpMulai.getValue());
        m.setTanggalSelesai(dpSelesai.getValue());
        m.setLamaIzin((int) lama);
        m.setAlasan(ValidationUtil.safeTrim(txtAlasan.getText()));
        m.setStatusPengajuan(isEdit ? existingStatus : "Pending");

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> opRepo.hasOverlappingPengajuanIzin(m.getNik(), m.getTanggalMulai(), m.getTanggalSelesai(), isEdit ? m.getNomorPengajuan() : ""), overlap -> {
            if (overlap) {
                btnSimpan.setDisable(false);
                ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Tanggal Bentrok",
                        "Personel ini sudah memiliki pengajuan izin pada rentang tanggal tersebut.");
                return;
            }
            AsyncUtil.runBg(() -> {
                try {
                    String path = existingFilePath;
                    if (selectedFile != null) {
                        path = FileUploadUtil.copyToDirectory(selectedFile, AppConfig.DIR_DOKUMEN_IZIN, m.getNomorPengajuan(), 10L * 1024 * 1024);
                    }
                    m.setFilePengajuan(path);
                    opRepo.savePengajuanIzin(m, isEdit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, () -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.info(txtNomor.getScene().getWindow(), "Berhasil", "Pengajuan izin berhasil disimpan.");
                handleBatal();
            }, err -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.error(txtNomor.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
            });
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtNomor.getScene().getWindow(), "Error", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/PengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", null);
    }
}
