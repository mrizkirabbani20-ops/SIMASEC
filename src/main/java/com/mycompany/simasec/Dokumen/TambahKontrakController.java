package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

public class TambahKontrakController {

    @FXML private Label lblTitle, lblFile;
    @FXML private TextField txtNomor, txtDurasi, txtKeterangan;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<ClientModel> cbClient;
    @FXML private ComboBox<String> cbJenis, cbStatus;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private Button btnSimpan, btnKembali;
    @FXML private StackPane icoUpload;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final DokumenRepository dokRepo = new DokumenRepository();
    private boolean isEdit = false;
    private int editId = 0;
    private String existingFilePath;
    private File selectedFile;
    private KontrakModel editTarget;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 16, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.CHECK_CIRCLE, 16, "#FFFFFF"));
        icoUpload.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
        cbJenis.setItems(FXCollections.observableArrayList("PKWT", "PKWTT", "Harian Lepas", "Lainnya"));
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Berakhir"));
        cbStatus.getSelectionModel().selectFirst();
        int defaultMonths = Math.max(1, SystemSettingService.getEffectiveSettings().getDurasiDefaultKontrakBulan());
        dpMulai.setValue(LocalDate.now());
        dpSelesai.setValue(LocalDate.now().plusMonths(defaultMonths));
        DateUtil.configurePicker(dpMulai, dpSelesai);

        dpMulai.valueProperty().addListener((o, a, b) -> updateDurasi());
        dpSelesai.valueProperty().addListener((o, a, b) -> updateDurasi());
        updateDurasi();

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                masterRepo.findAllClient()
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<ClientModel> clients = (List<ClientModel>) res[1];
            cbSecurity.setItems(FXCollections.observableArrayList(secs));
            cbClient.setItems(FXCollections.observableArrayList(clients));

            if (editTarget != null) {
                secs.stream().filter(s -> s.getNik().equals(editTarget.getNik())).findFirst().ifPresent(cbSecurity::setValue);
                clients.stream().filter(c -> c.getKodeClient().equals(editTarget.getKodeClient())).findFirst().ifPresent(cbClient::setValue);
            } else if (!clients.isEmpty()) {
                cbClient.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    public void isiUntukEdit(KontrakModel m) {
        this.isEdit = true;
        this.editId = m.getIdKontrak();
        this.editTarget = m;
        this.existingFilePath = m.getFileKontrak();
        lblTitle.setText("Edit Kontrak Kerja");
        btnSimpan.setText("Simpan Perubahan");

        txtNomor.setText(m.getNomorKontrak());
        if (m.getJenisKontrak() != null) cbJenis.setValue(m.getJenisKontrak());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());
        dpMulai.setValue(m.getTanggalMulai());
        dpSelesai.setValue(m.getTanggalSelesai());
        txtKeterangan.setText(m.getKeterangan());
        if (existingFilePath != null && !existingFilePath.isBlank()) {
            lblFile.setText(new File(existingFilePath).getName());
        }
        updateDurasi();
    }

    private void updateDurasi() {
        if (dpMulai.getValue() == null || dpSelesai.getValue() == null || dpSelesai.getValue().isBefore(dpMulai.getValue())) {
            txtDurasi.setText("0 Bulan");
            return;
        }
        long months = ChronoUnit.MONTHS.between(dpMulai.getValue(), dpSelesai.getValue());
        txtDurasi.setText(Math.max(1, months) + " Bulan");
    }

    @FXML
    private void handlePilihFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih File Kontrak");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokumen/Gambar", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File file = fc.showOpenDialog(txtNomor.getScene().getWindow());
        if (file != null) {
            selectedFile = file;
            lblFile.setText(file.getName());
        }
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtNomor.getText()) || cbSecurity.getValue() == null || cbClient.getValue() == null || dpMulai.getValue() == null) {
            ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Validasi Input",
                    "Nomor Kontrak, Security, Client, dan Tanggal Mulai wajib diisi.");
            return;
        }
        if ("PKWT".equalsIgnoreCase(cbJenis.getValue()) && dpSelesai.getValue() == null) {
            ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Validasi Input",
                    "Tanggal Selesai wajib diisi untuk kontrak PKWT.");
            return;
        }

        KontrakModel m = new KontrakModel();
        m.setIdKontrak(editId);
        m.setNomorKontrak(ValidationUtil.safeTrim(txtNomor.getText()));
        m.setNik(cbSecurity.getValue().getNik());
        m.setKodeClient(cbClient.getValue().getKodeClient());
        m.setJenisKontrak(cbJenis.getValue());
        m.setTanggalMulai(dpMulai.getValue());
        m.setTanggalSelesai(dpSelesai.getValue());
        String durasiDigits = txtDurasi.getText() == null ? "" : txtDurasi.getText().replaceAll("[^0-9]", "");
        Integer durasiVal = ValidationUtil.parseIntOrNull(durasiDigits);
        m.setDurasiBulan(durasiVal != null ? durasiVal : 0);
        m.setStatus(cbStatus.getValue());
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> new boolean[]{
                dokRepo.existsNomorKontrak(m.getNomorKontrak(), isEdit ? editId : 0),
                dokRepo.hasOverlappingKontrak(m.getNik(), m.getTanggalMulai(), m.getTanggalSelesai(), isEdit ? editId : 0)
        }, flags -> {
            if (flags[0]) {
                btnSimpan.setDisable(false);
                ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Nomor Kontrak Terdaftar",
                        "Nomor kontrak " + m.getNomorKontrak() + " sudah digunakan.");
                return;
            }
            if (flags[1] && "Aktif".equalsIgnoreCase(m.getStatus())) {
                boolean lanjut = ConfirmDialog.confirm(txtNomor.getScene().getWindow(), "Kontrak Aktif Tumpang Tindih",
                        "Personel ini masih memiliki kontrak aktif pada periode tersebut. Tetap simpan?");
                if (!lanjut) {
                    btnSimpan.setDisable(false);
                    return;
                }
            }
            AsyncUtil.runBg(() -> {
                try {
                    String path = existingFilePath;
                    if (selectedFile != null) {
                        path = FileUploadUtil.copyToDirectory(selectedFile, AppConfig.DIR_DOKUMEN_KONTRAK, m.getNomorKontrak(), 10L * 1024 * 1024);
                    }
                    m.setFileKontrak(path);
                    dokRepo.saveKontrak(m, isEdit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, () -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.info(txtNomor.getScene().getWindow(), "Berhasil", "Data kontrak berhasil disimpan.");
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
        NavigationManager.getInstance().navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/Kontrak.fxml",
                "Dokumen", "Kontrak", null);
    }
}
