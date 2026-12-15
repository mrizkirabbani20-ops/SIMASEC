package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Model.JabatanModel;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
import javafx.util.StringConverter;

public class TambahPenempatanController {

    @FXML private Label lblTitle;
    @FXML private TextField txtKode;
    @FXML private ComboBox<SecurityModel> cbSecurity;
    @FXML private ComboBox<ClientModel> cbClient;
    @FXML private ComboBox<LokasiModel> cbLokasi;
    @FXML private ComboBox<JabatanModel> cbJabatan;
    @FXML private ComboBox<String> cbStatus;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private TextArea txtKeterangan;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository masterRepo = new MasterDataRepository();
    private final OperasionalRepository opRepo = new OperasionalRepository();
    private List<LokasiModel> allLokasi = new ArrayList<>();
    private boolean isEdit = false;

    private String preselectNik;
    private LokasiModel preselectLokasi;
    private PenempatanModel editTarget;
    private FilteredList<SecurityModel> filteredSecurities;
    private boolean updatingSecurityText = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        txtKode.setDisable(true);
        cbJabatan.setDisable(true);
        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Selesai", "Dibatalkan"));
        cbStatus.getSelectionModel().selectFirst();
        dpMulai.setValue(LocalDate.now());
        DateUtil.configurePicker(dpMulai, dpSelesai);

        cbClient.valueProperty().addListener((o, a, b) -> filterLokasiByClient(b));
        setupSearchableSecurityCombo();

        AsyncUtil.runAsync(() -> new Object[]{
                masterRepo.findAllSecurity(),
                masterRepo.findAllClient(),
                masterRepo.findAllLokasi(),
                masterRepo.findAllJabatan(),
                opRepo.generateNextKodePenempatan(),
                opRepo.findActivePenempatanByNikMap()
        }, res -> {
            @SuppressWarnings("unchecked") List<SecurityModel> secs = (List<SecurityModel>) res[0];
            @SuppressWarnings("unchecked") List<ClientModel> clients = (List<ClientModel>) res[1];
            @SuppressWarnings("unchecked") List<LokasiModel> lokasis = (List<LokasiModel>) res[2];
            @SuppressWarnings("unchecked") List<JabatanModel> jabatans = (List<JabatanModel>) res[3];
            String nextKode = (String) res[4];
            @SuppressWarnings("unchecked") java.util.Map<String, PenempatanModel> activeMap =
                    (java.util.Map<String, PenempatanModel>) res[5];

            allLokasi = lokasis;
            List<SecurityModel> availableSecs = secs.stream()
                    .filter(s -> (editTarget != null && s.getNik().equals(editTarget.getNik()))
                            || !activeMap.containsKey(s.getNik()))
                    .collect(Collectors.toList());
            filteredSecurities = new FilteredList<>(FXCollections.observableArrayList(availableSecs), p -> true);
            cbSecurity.setItems(filteredSecurities);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbJabatan.setItems(FXCollections.observableArrayList(jabatans));

            if (editTarget != null) {
                applyEditSelections(availableSecs, clients, lokasis, jabatans);
            } else {
                if (ValidationUtil.isBlank(txtKode.getText()) && nextKode != null) {
                    txtKode.setText(nextKode);
                }
                if (preselectNik != null || preselectLokasi != null) {
                    applyRekomendasiSelections(availableSecs, clients, lokasis, jabatans);
                } else {
                    if (!clients.isEmpty()) cbClient.getSelectionModel().selectFirst();
                    if (!jabatans.isEmpty()) cbJabatan.getSelectionModel().selectFirst();
                }
            }
        }, err -> {
        });
    }

    public void siapkanDariRekomendasi(String nik, LokasiModel lokasi) {
        this.preselectNik = nik;
        this.preselectLokasi = lokasi;
    }

    public void isiUntukEdit(PenempatanModel m) {
        this.isEdit = true;
        this.editTarget = m;
        lblTitle.setText("Edit Penempatan Security");
        btnSimpan.setText("Simpan Perubahan");
        txtKode.setText(m.getKodePenempatan());
        txtKode.setDisable(true);
        dpMulai.setValue(m.getTanggalMulai());
        dpSelesai.setValue(m.getTanggalSelesai());
        if (m.getStatus() != null) {
            cbStatus.setValue("Hampir Berakhir".equalsIgnoreCase(m.getStatus()) ? "Aktif" : m.getStatus());
        }
        txtKeterangan.setText(m.getKeterangan());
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
                autoSelectJabatanFromSecurity(newSec);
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

    private void applyEditSelections(List<SecurityModel> secs, List<ClientModel> clients, List<LokasiModel> lokasis, List<JabatanModel> jabatans) {
        secs.stream().filter(s -> s.getNik().equals(editTarget.getNik())).findFirst().ifPresent(this::selectSecurityProgrammatically);
        clients.stream().filter(c -> c.getKodeClient().equals(editTarget.getKodeClient())).findFirst().ifPresent(cbClient::setValue);
        filterLokasiByClient(cbClient.getValue());
        lokasis.stream().filter(l -> l.getKodeLokasi().equals(editTarget.getKodeLokasi())).findFirst().ifPresent(cbLokasi::setValue);
        jabatans.stream().filter(j -> j.getKodeJabatan().equals(editTarget.getKodeJabatan())).findFirst().ifPresent(cbJabatan::setValue);
    }

    private void applyRekomendasiSelections(List<SecurityModel> secs, List<ClientModel> clients, List<LokasiModel> lokasis, List<JabatanModel> jabatans) {
        if (preselectNik != null) {
            secs.stream().filter(s -> s.getNik().equals(preselectNik)).findFirst().ifPresent(s -> {
                selectSecurityProgrammatically(s);
                jabatans.stream().filter(j -> j.getKodeJabatan().equals(s.getKodeJabatan())).findFirst().ifPresent(cbJabatan::setValue);
            });
        }
        if (preselectLokasi != null) {
            clients.stream().filter(c -> c.getKodeClient().equals(preselectLokasi.getKodeClient())).findFirst().ifPresent(cbClient::setValue);
            filterLokasiByClient(cbClient.getValue());
            lokasis.stream().filter(l -> l.getKodeLokasi().equals(preselectLokasi.getKodeLokasi())).findFirst().ifPresent(cbLokasi::setValue);
        }
    }

    private void autoSelectJabatanFromSecurity(SecurityModel sec) {
        if (isEdit || sec == null || sec.getKodeJabatan() == null || cbJabatan.getItems() == null) {
            return;
        }
        cbJabatan.getItems().stream()
                .filter(j -> sec.getKodeJabatan().equals(j.getKodeJabatan()))
                .findFirst()
                .ifPresent(cbJabatan::setValue);
    }

    private void filterLokasiByClient(ClientModel client) {
        if (client == null) {
            cbLokasi.setItems(FXCollections.observableArrayList(allLokasi));
            return;
        }
        List<LokasiModel> filtered = allLokasi.stream()
                .filter(l -> client.getKodeClient().equals(l.getKodeClient()))
                .collect(Collectors.toList());
        cbLokasi.setItems(FXCollections.observableArrayList(filtered));
        if (!filtered.isEmpty() && cbLokasi.getValue() == null) {
            cbLokasi.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtKode.getText()) || cbSecurity.getValue() == null
                || cbClient.getValue() == null || cbLokasi.getValue() == null
                || cbJabatan.getValue() == null || dpMulai.getValue() == null
                || dpSelesai.getValue() == null) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Kode, Security, Client, Lokasi, Jabatan, Tanggal Mulai, dan Tanggal Selesai wajib diisi.");
            return;
        }
        if (dpSelesai.getValue().isBefore(dpMulai.getValue())) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Tanggal Selesai tidak boleh sebelum Tanggal Mulai.");
            return;
        }

        PenempatanModel m = new PenempatanModel();
        m.setKodePenempatan(ValidationUtil.safeTrim(txtKode.getText()));
        m.setNik(cbSecurity.getValue().getNik());
        m.setKodeClient(cbClient.getValue().getKodeClient());
        m.setKodeLokasi(cbLokasi.getValue().getKodeLokasi());
        m.setKodeJabatan(cbJabatan.getValue().getKodeJabatan());
        m.setTanggalMulai(dpMulai.getValue());
        m.setTanggalSelesai(dpSelesai.getValue());
        m.setStatus(cbStatus.getValue());
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> opRepo.findActivePenempatanKode(m.getNik(), isEdit ? m.getKodePenempatan() : ""), activeKode -> {
            if (activeKode != null && "Aktif".equalsIgnoreCase(m.getStatus())) {
                boolean lanjut = ConfirmDialog.confirm(txtKode.getScene().getWindow(), "Penempatan Aktif Lain",
                        "Personel ini masih memiliki penempatan aktif (" + activeKode + "). Tetap lanjutkan menyimpan?");
                if (!lanjut) {
                    btnSimpan.setDisable(false);
                    return;
                }
            }
            AsyncUtil.runBg(() -> {
                try { opRepo.savePenempatan(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
            }, () -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data penempatan berhasil disimpan.");
                handleBatal();
            }, err -> {
                btnSimpan.setDisable(false);
                ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
            });
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Error", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/Penempatan.fxml",
                "Operasional", "Penempatan Security", null);
    }
}
