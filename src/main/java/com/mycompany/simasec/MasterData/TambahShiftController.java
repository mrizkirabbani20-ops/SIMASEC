package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.TimePickerField;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ShiftModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.time.LocalTime;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class TambahShiftController {

    @FXML private Label lblTitle;
    @FXML private TextField txtKode, txtNama;
    @FXML private TimePickerField tpJamMasuk, tpJamPulang;
    @FXML private RadioButton rbLintasTidak, rbLintasYa;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TextArea txtKeterangan;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository repo = new MasterDataRepository();
    private boolean isEdit = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        ToggleGroup tg = new ToggleGroup();
        rbLintasTidak.setToggleGroup(tg);
        rbLintasYa.setToggleGroup(tg);
        rbLintasTidak.setSelected(true);

        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();
        txtKode.setDisable(true);
        AsyncUtil.runAsync(repo::generateNextKodeShift, kode -> {
            if (!isEdit && kode != null) txtKode.setText(kode);
        }, err -> {
        });
    }

    public void isiUntukEdit(ShiftModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Shift");
        btnSimpan.setText("Simpan Perubahan");
        txtKode.setText(m.getKodeShift());
        txtKode.setDisable(true);
        txtNama.setText(m.getNamaShift());
        tpJamMasuk.setValue(m.getJamMasuk());
        tpJamPulang.setValue(m.getJamPulang());
        rbLintasYa.setSelected(m.isMelewatiHariBerikutnya());
        rbLintasTidak.setSelected(!m.isMelewatiHariBerikutnya());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());
        txtKeterangan.setText(m.getKeterangan());
    }

    @FXML
    private void handleSimpan() {
        LocalTime jm = tpJamMasuk.getValue();
        LocalTime jp = tpJamPulang.getValue();
        if (ValidationUtil.isBlank(txtKode.getText()) || ValidationUtil.isBlank(txtNama.getText())
                || jm == null || jp == null) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Kode Shift, Nama Shift, dan Jam Masuk/Pulang wajib diisi.");
            return;
        }
        ShiftModel m = new ShiftModel();
        m.setKodeShift(ValidationUtil.safeTrim(txtKode.getText()));
        m.setNamaShift(ValidationUtil.safeTrim(txtNama.getText()));
        m.setJamMasuk(jm);
        m.setJamPulang(jp);
        m.setMelewatiHariBerikutnya(rbLintasYa.isSelected());
        m.setStatus(cbStatus.getValue());
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try { repo.saveShift(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data shift berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("shift",
                "/com/mycompany/simasec/views/masterdata/Shift.fxml",
                "Master Data", "Shift", null);
    }
}
