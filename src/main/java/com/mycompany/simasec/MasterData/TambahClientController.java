package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class TambahClientController {

    @FXML private Label lblTitle;
    @FXML private TextField txtKode, txtNama, txtPic, txtTelepon, txtEmail;
    @FXML private TextArea txtAlamat;
    @FXML private ComboBox<String> cbStatus;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository repo = new MasterDataRepository();
    private boolean isEdit = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();
        txtKode.setDisable(true);
        AsyncUtil.runAsync(repo::generateNextKodeClient, kode -> {
            if (!isEdit && kode != null) txtKode.setText(kode);
        }, err -> {
        });
    }

    public void isiUntukEdit(ClientModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Data Client");
        btnSimpan.setText("Simpan Perubahan");
        txtKode.setText(m.getKodeClient());
        txtKode.setDisable(true);
        txtNama.setText(m.getNamaClient());
        txtPic.setText(m.getNamaPic());
        txtTelepon.setText(m.getNoTelepon());
        txtEmail.setText(m.getEmail());
        txtAlamat.setText(m.getAlamat());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtKode.getText()) || ValidationUtil.isBlank(txtNama.getText())
                || ValidationUtil.isBlank(txtPic.getText()) || ValidationUtil.isBlank(txtTelepon.getText())) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Kode Client, Nama Client, Nama PIC, dan No. Telepon wajib diisi.");
            return;
        }
        ClientModel m = new ClientModel();
        m.setKodeClient(ValidationUtil.safeTrim(txtKode.getText()));
        m.setNamaClient(ValidationUtil.safeTrim(txtNama.getText()));
        m.setNamaPic(ValidationUtil.safeTrim(txtPic.getText()));
        m.setNoTelepon(ValidationUtil.safeTrim(txtTelepon.getText()));
        m.setEmail(ValidationUtil.safeTrim(txtEmail.getText()));
        m.setAlamat(ValidationUtil.safeTrim(txtAlamat.getText()));
        m.setStatus(cbStatus.getValue());

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try { repo.saveClient(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data client berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("client",
                "/com/mycompany/simasec/views/masterdata/DataClient.fxml",
                "Master Data", "Data Client", null);
    }
}
