package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.JabatanModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ComboSearchHelper;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import com.mycompany.simasec.Utils.IndonesiaRegionData;
import com.mycompany.simasec.Utils.ValidationUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

public class TambahSecurityController {

    @FXML private Label lblTitle, lblFotoNama;
    @FXML private ImageView imgFoto;
    @FXML private VBox boxFotoPlaceholder;
    @FXML private StackPane icoFotoPlaceholder;
    @FXML private TextField txtNik, txtNama, txtTelepon;
    @FXML private TextArea txtAlamat;
    @FXML private DatePicker dpTanggalLahir, dpTanggalGabung;
    @FXML private RadioButton rbLaki, rbPerempuan;
    @FXML private ComboBox<String> cbStatus, cbTempatLahir;
    @FXML private ComboBox<JabatanModel> cbJabatan;
    @FXML private Button btnSimpan, btnPilihFoto;

    private final MasterDataRepository repo = new MasterDataRepository();
    private boolean isEdit = false;
    private String existingFotoPath = null;
    private File selectedFotoFile = null;

    @FXML
    private void initialize() {
        icoFotoPlaceholder.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 32, "#325F9E"));
        imgFoto.setClip(new Circle(72, 72, 72));
        imgFoto.setPreserveRatio(false);

        ToggleGroup genderGroup = new ToggleGroup();
        rbLaki.setToggleGroup(genderGroup);
        rbPerempuan.setToggleGroup(genderGroup);
        rbLaki.setSelected(true);

        DateUtil.configurePicker(dpTanggalLahir, dpTanggalGabung);

        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Izin", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();
        ComboSearchHelper.setupSearchable(cbTempatLahir, IndonesiaRegionData.getAllCities(), "Cari atau pilih kota kelahiran...");

        AsyncUtil.runAsync(repo::findAllJabatan, jabatans -> {
            cbJabatan.setItems(FXCollections.observableArrayList(jabatans));
            if (!jabatans.isEmpty() && cbJabatan.getValue() == null) {
                cbJabatan.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    public void isiUntukEdit(SecurityModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Data Security");
        btnSimpan.setText("Simpan Perubahan");

        txtNik.setText(m.getNik());
        txtNik.setDisable(true);
        txtNama.setText(m.getNamaLengkap());
        ComboSearchHelper.selectValue(cbTempatLahir, m.getTempatLahir());
        dpTanggalLahir.setValue(m.getTanggalLahir());
        if ("Perempuan".equalsIgnoreCase(m.getJenisKelamin())) {
            rbPerempuan.setSelected(true);
        } else {
            rbLaki.setSelected(true);
        }
        txtTelepon.setText(m.getNoTelepon());
        txtAlamat.setText(m.getAlamat());
        dpTanggalGabung.setValue(m.getTanggalBergabung());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());

        existingFotoPath = m.getFotoProfil();
        if (existingFotoPath != null && !existingFotoPath.isBlank()) {
            File f = new File(existingFotoPath);
            if (f.exists()) {
                applyAvatarImage(f);
            }
        }

        AsyncUtil.runAsync(repo::findAllJabatan, jabatans -> {
            cbJabatan.setItems(FXCollections.observableArrayList(jabatans));
            for (JabatanModel j : jabatans) {
                if (j.getKodeJabatan().equals(m.getKodeJabatan())) {
                    cbJabatan.setValue(j);
                    break;
                }
            }
        }, err -> {
        });
    }

    @FXML
    private void handlePilihFoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih Foto Profil Security");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png"));
        File file = fc.showOpenDialog(txtNik.getScene().getWindow());
        if (file != null) {
            selectedFotoFile = file;
            applyAvatarImage(file);
        }
    }

    private void applyAvatarImage(File file) {
        Image image = new Image(file.toURI().toString());
        double w = image.getWidth();
        double h = image.getHeight();
        if (w > 0 && h > 0) {
            double size = Math.min(w, h);
            double x = (w - size) / 2.0;
            double y = (h - size) / 2.0;
            imgFoto.setViewport(new Rectangle2D(x, y, size, size));
        }
        imgFoto.setImage(image);
        boxFotoPlaceholder.setVisible(false);
        boxFotoPlaceholder.setManaged(false);
        lblFotoNama.setText(file.getName());
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtNik.getText()) || ValidationUtil.isBlank(txtNama.getText())
                || ValidationUtil.isBlank(txtTelepon.getText()) || cbJabatan.getValue() == null) {
            ConfirmDialog.warning(txtNik.getScene().getWindow(), "Validasi Input",
                    "NIK, Nama Lengkap, No. Telepon, dan Jabatan wajib diisi.");
            return;
        }

        SecurityModel m = new SecurityModel();
        m.setNik(ValidationUtil.safeTrim(txtNik.getText()));
        m.setNamaLengkap(ValidationUtil.safeTrim(txtNama.getText()));
        m.setTempatLahir(ComboSearchHelper.getTextOrValue(cbTempatLahir));
        m.setTanggalLahir(dpTanggalLahir.getValue());
        m.setJenisKelamin(rbPerempuan.isSelected() ? "Perempuan" : "Laki-Laki");
        m.setNoTelepon(ValidationUtil.safeTrim(txtTelepon.getText()));
        m.setAlamat(ValidationUtil.safeTrim(txtAlamat.getText()));
        m.setKodeJabatan(cbJabatan.getValue().getKodeJabatan());
        m.setTanggalBergabung(dpTanggalGabung.getValue());
        m.setStatus(cbStatus.getValue());

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try {
                String fotoPath = existingFotoPath;
                if (selectedFotoFile != null) {
                    fotoPath = FileUploadUtil.copyToDirectory(selectedFotoFile, AppConfig.DIR_FOTO_PROFIL, m.getNik(), 5L * 1024 * 1024);
                }
                m.setFotoProfil(fotoPath);
                repo.saveSecurity(m, isEdit);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(txtNik.getScene().getWindow(), "Berhasil",
                    isEdit ? "Data security berhasil diperbarui." : "Data security baru berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtNik.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml",
                "Master Data", "Data Security", null
        );
    }
}
