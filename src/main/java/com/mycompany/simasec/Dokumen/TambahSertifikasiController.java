package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

public class TambahSertifikasiController {

    @FXML private Label lblTitle, lblFile;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<String> cbJenis;
    @FXML private TextField txtNomor, txtInstansi;
    @FXML private DatePicker dpTerbit, dpBerlaku;
    @FXML private TextArea txtKeterangan;
    @FXML private Button btnSimpan, btnKembali;
    @FXML private StackPane icoUpload;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final DokumenRepository dokRepo = new DokumenRepository();
    private boolean isEdit = false;
    private int editId = 0;
    private String existingFilePath;
    private File selectedFile;
    private SertifikasiModel editTarget;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 16, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.CHECK_CIRCLE, 16, "#FFFFFF"));
        icoUpload.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
        dpTerbit.setValue(LocalDate.now());
        dpBerlaku.setValue(LocalDate.now().plusYears(3));
        DateUtil.configurePicker(dpTerbit, dpBerlaku);

        List<String> defaultJenis = List.of("Gada Pratama", "Gada Madya", "Gada Utama", "KTA Security", "Pelatihan Khusus", "Lainnya");
        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                masterRepo.getEnumValues("sertifikasi", "jenis_sertifikasi")
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<String> enums = (List<String>) res[1];
            cbSecurity.setItems(FXCollections.observableArrayList(secs));
            cbJenis.setItems(FXCollections.observableArrayList(enums.isEmpty() ? defaultJenis : enums));

            if (editTarget != null) {
                secs.stream().filter(s -> s.getNik().equals(editTarget.getNik())).findFirst().ifPresent(cbSecurity::setValue);
                if (editTarget.getJenisSertifikasi() != null) cbJenis.setValue(editTarget.getJenisSertifikasi());
            } else if (!cbJenis.getItems().isEmpty()) {
                cbJenis.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    public void isiUntukEdit(SertifikasiModel m) {
        this.isEdit = true;
        this.editId = m.getIdSertifikasi();
        this.editTarget = m;
        this.existingFilePath = m.getFileSertifikat();
        lblTitle.setText("Edit Sertifikasi Security");
        btnSimpan.setText("Simpan Perubahan");

        txtNomor.setText(m.getNomorSertifikat());
        txtInstansi.setText(m.getInstansiPenerbit());
        dpTerbit.setValue(m.getTanggalTerbit());
        dpBerlaku.setValue(m.getTanggalBerlaku());
        txtKeterangan.setText(m.getKeterangan());
        if (existingFilePath != null && !existingFilePath.isBlank()) {
            lblFile.setText(new File(existingFilePath).getName());
        }
    }

    @FXML
    private void handlePilihFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih File Sertifikat");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokumen/Gambar", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File file = fc.showOpenDialog(txtNomor.getScene().getWindow());
        if (file != null) {
            selectedFile = file;
            lblFile.setText(file.getName());
        }
    }

    @FXML
    private void handleSimpan() {
        if (cbSecurity.getValue() == null || cbJenis.getValue() == null || ValidationUtil.isBlank(txtNomor.getText())
                || ValidationUtil.isBlank(txtInstansi.getText()) || dpTerbit.getValue() == null || dpBerlaku.getValue() == null) {
            ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Validasi Input",
                    "Semua field bertanda * wajib diisi.");
            return;
        }
        SertifikasiModel m = new SertifikasiModel();
        m.setIdSertifikasi(editId);
        m.setNik(cbSecurity.getValue().getNik());
        m.setJenisSertifikasi(cbJenis.getValue());
        m.setNomorSertifikat(ValidationUtil.safeTrim(txtNomor.getText()));
        m.setInstansiPenerbit(ValidationUtil.safeTrim(txtInstansi.getText()));
        m.setTanggalTerbit(dpTerbit.getValue());
        m.setTanggalBerlaku(dpBerlaku.getValue());
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> dokRepo.existsDuplicateSertifikasi(m.getNik(), m.getJenisSertifikasi(), m.getNomorSertifikat(), isEdit ? editId : 0), dup -> {
            if (dup) {
                btnSimpan.setDisable(false);
                ConfirmDialog.warning(txtNomor.getScene().getWindow(), "Duplikat Sertifikat",
                        "Sertifikat dengan kombinasi NIK, Jenis, dan Nomor tersebut sudah terdaftar.");
                return;
            }
            AsyncUtil.runBg(() -> {
                try {
                    String path = existingFilePath;
                    if (selectedFile != null) {
                        path = FileUploadUtil.copyToDirectory(selectedFile, AppConfig.DIR_DOKUMEN_SERTIFIKAT, m.getNik(), 5L * 1024 * 1024);
                    }
                    m.setFileSertifikat(path);
                    dokRepo.saveSertifikasi(m, isEdit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, () -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.info(txtNomor.getScene().getWindow(), "Berhasil", "Data sertifikasi berhasil disimpan.");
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
        NavigationManager.getInstance().navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml",
                "Dokumen", "Sertifikasi", null);
    }
}
