package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ComboSearchHelper;
import com.mycompany.simasec.Utils.IndonesiaRegionData;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class TambahLokasiController {

    @FXML private Label lblTitle;
    @FXML private TextField txtKode, txtNama, txtPicSite, txtTeleponSite, txtKodePos;
    @FXML private TextArea txtAlamat;
    @FXML private ComboBox<ClientModel> cbClient;
    @FXML private ComboBox<String> cbTipeArea, cbStatus, cbProvinsi, cbKota;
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

        ComboSearchHelper.setupSearchable(cbProvinsi, IndonesiaRegionData.getProvinces(), "Cari atau pilih provinsi...");
        ComboSearchHelper.setupSearchable(cbKota, IndonesiaRegionData.getAllCities(), "Cari atau pilih kota / kabupaten...");
        cbProvinsi.valueProperty().addListener((obs, oldProv, newProv) -> {
            if (newProv != null && !newProv.isBlank()) {
                ComboSearchHelper.setItems(cbKota, IndonesiaRegionData.getCitiesForProvince(newProv));
            }
        });

        List<String> defaultTipes = List.of("Perbankan", "Perkantoran / Mall", "Kawasan Industri", "Gudang", "Perumahan");
        AsyncUtil.runAsync(() -> {
            List<String> enums = repo.getEnumValues("lokasi", "tipe_area");
            List<ClientModel> clients = repo.findAllClient();
            String nextKode = isEdit ? null : repo.generateNextKodeLokasi();
            return new Object[]{enums.isEmpty() ? defaultTipes : enums, clients, nextKode};
        }, res -> {
            @SuppressWarnings("unchecked")
            List<String> tipes = (List<String>) res[0];
            @SuppressWarnings("unchecked")
            List<ClientModel> clients = (List<ClientModel>) res[1];
            String nextKode = (String) res[2];
            if (!isEdit && nextKode != null) {
                txtKode.setText(nextKode);
            }
            cbTipeArea.setItems(FXCollections.observableArrayList(tipes));
            if (cbTipeArea.getValue() == null && !tipes.isEmpty()) {
                cbTipeArea.getSelectionModel().selectFirst();
            }
            cbClient.setItems(FXCollections.observableArrayList(clients));
            if (cbClient.getValue() == null && !clients.isEmpty()) {
                cbClient.getSelectionModel().selectFirst();
            }
        }, err -> {
        });
    }

    public void isiUntukEdit(LokasiModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Data Lokasi");
        btnSimpan.setText("Simpan Perubahan");

        txtKode.setText(m.getKodeLokasi());
        txtKode.setDisable(true);
        txtNama.setText(m.getNamaLokasi());
        txtPicSite.setText(m.getNamaPicSite());
        txtTeleponSite.setText(m.getNoTeleponSite());
        ComboSearchHelper.selectValue(cbProvinsi, m.getProvinsi());
        ComboSearchHelper.selectValue(cbKota, m.getKotaKabupaten());
        txtKodePos.setText(m.getKodePos());
        txtAlamat.setText(m.getAlamatLengkap());
        if (m.getTipeArea() != null) cbTipeArea.setValue(m.getTipeArea());
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());

        AsyncUtil.runAsync(repo::findAllClient, clients -> {
            cbClient.setItems(FXCollections.observableArrayList(clients));
            for (ClientModel c : clients) {
                if (c.getKodeClient().equals(m.getKodeClient())) {
                    cbClient.setValue(c);
                    break;
                }
            }
        }, err -> {
        });
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtKode.getText()) || ValidationUtil.isBlank(txtNama.getText())
                || cbClient.getValue() == null) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Kode Lokasi, Nama Lokasi, dan Client wajib diisi.");
            return;
        }
        LokasiModel m = new LokasiModel();
        m.setKodeLokasi(ValidationUtil.safeTrim(txtKode.getText()));
        m.setNamaLokasi(ValidationUtil.safeTrim(txtNama.getText()));
        m.setKodeClient(cbClient.getValue().getKodeClient());
        m.setTipeArea(cbTipeArea.getValue());
        m.setNamaPicSite(ValidationUtil.safeTrim(txtPicSite.getText()));
        m.setNoTeleponSite(ValidationUtil.safeTrim(txtTeleponSite.getText()));
        m.setProvinsi(ComboSearchHelper.getTextOrValue(cbProvinsi));
        m.setKotaKabupaten(ComboSearchHelper.getTextOrValue(cbKota));
        m.setKodePos(ValidationUtil.safeTrim(txtKodePos.getText()));
        m.setAlamatLengkap(ValidationUtil.safeTrim(txtAlamat.getText()));
        m.setStatus(cbStatus.getValue());

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try { repo.saveLokasi(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data lokasi berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("lokasi",
                "/com/mycompany/simasec/views/masterdata/DataLokasi.fxml",
                "Master Data", "Data Lokasi", null);
    }
}
