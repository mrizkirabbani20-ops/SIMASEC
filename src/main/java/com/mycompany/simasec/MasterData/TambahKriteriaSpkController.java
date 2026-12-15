package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.DetailSkalaKriteriaModel;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

public class TambahKriteriaSpkController {

    private static final String JENIS_BENEFIT = "Benefit (Semakin tinggi semakin baik)";
    private static final String JENIS_COST = "Cost (Semakin rendah semakin baik)";

    @FXML private Label lblTitle, lblSkorDesc;
    @FXML private TextField txtKode, txtNama, txtBobot, txtSkorDesc;
    @FXML private ComboBox<String> cbJenis;
    @FXML private ComboBox<Integer> cbStandarPerbankan, cbStandarPerkantoran, cbStandarIndustri, cbStandarGudang, cbStandarPerumahan;
    @FXML private TextArea txtKeterangan;
    @FXML private ToggleButton tbSkor1, tbSkor2, tbSkor3, tbSkor4, tbSkor5;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final Map<String, ComboBox<Integer>> standarAreaCombos = new LinkedHashMap<>();
    private boolean isEdit = false;
    private final String[] skorDescriptions = new String[6]; // index 1..5
    private int activeSkor = 1;
    private ToggleButton[] skorButtons;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        cbJenis.setItems(FXCollections.observableArrayList(JENIS_BENEFIT, JENIS_COST));
        cbJenis.getSelectionModel().selectFirst();
        txtKode.setDisable(true);
        AsyncUtil.runAsync(repo::generateNextKodeKriteria, kode -> {
            if (!isEdit && kode != null) txtKode.setText(kode);
        }, err -> {
        });

        skorButtons = new ToggleButton[]{null, tbSkor1, tbSkor2, tbSkor3, tbSkor4, tbSkor5};
        ToggleGroup tg = new ToggleGroup();
        for (int i = 1; i <= 5; i++) {
            final int score = i;
            ToggleButton tb = skorButtons[i];
            tb.setToggleGroup(tg);
            tb.setUserData(score);
            tb.setOnAction(e -> {
                if (!tb.isSelected()) {
                    tb.setSelected(true);
                    return;
                }
                switchSkor(score);
            });
        }
        txtSkorDesc.textProperty().addListener((obs, oldV, newV) -> skorDescriptions[activeSkor] = newV);
        tbSkor1.setSelected(true);
        switchSkor(1);

        standarAreaCombos.put("Perbankan", cbStandarPerbankan);
        standarAreaCombos.put("Perkantoran / Mall", cbStandarPerkantoran);
        standarAreaCombos.put("Kawasan Industri", cbStandarIndustri);
        standarAreaCombos.put("Gudang", cbStandarGudang);
        standarAreaCombos.put("Perumahan", cbStandarPerumahan);
        for (ComboBox<Integer> cb : standarAreaCombos.values()) {
            cb.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
            cb.setValue(4);
        }
    }

    private void switchSkor(int score) {
        activeSkor = score;
        lblSkorDesc.setText("Deskripsi Persyaratan Skor " + score);
        String val = skorDescriptions[score];
        txtSkorDesc.setText(val != null ? val : "");
        txtSkorDesc.setPromptText(promptForScore(score));
    }

    private String promptForScore(int score) {
        switch (score) {
            case 1: return "Contoh: Kurang dari 1 tahun pengalaman / Pemula";
            case 2: return "Contoh: 1 tahun pengalaman / Dasar";
            case 3: return "Contoh: 1 – 2 tahun pengalaman / Cukup";
            case 4: return "Contoh: 3 – 5 tahun pengalaman / Baik";
            case 5: return "Contoh: > 5 tahun pengalaman / Sangat Baik";
            default: return "Masukkan deskripsi persyaratan skor";
        }
    }

    public void isiUntukEdit(KriteriaSpkModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Kriteria SPK");
        btnSimpan.setText("Simpan Perubahan");
        txtKode.setText(m.getKodeKriteria());
        txtKode.setDisable(true);
        txtNama.setText(m.getNamaKriteria());
        if (m.getJenisKriteria() != null) {
            cbJenis.setValue("Cost".equalsIgnoreCase(m.getJenisKriteria().trim()) ? JENIS_COST : JENIS_BENEFIT);
        }
        double b = m.getBobotPersen();
        txtBobot.setText(b == Math.floor(b) ? String.valueOf((int) b) : String.valueOf(b));
        txtKeterangan.setText(m.getKeterangan());

        for (int i = 1; i <= 5; i++) {
            skorDescriptions[i] = "";
        }
        if (m.getDetailSkala() != null) {
            for (DetailSkalaKriteriaModel d : m.getDetailSkala()) {
                if (d.getSkor() >= 1 && d.getSkor() <= 5) {
                    skorDescriptions[d.getSkor()] = d.getDeskripsiSkor() != null ? d.getDeskripsiSkor() : "";
                }
            }
        }
        tbSkor1.setSelected(true);
        switchSkor(1);

        for (Map.Entry<String, ComboBox<Integer>> e : standarAreaCombos.entrySet()) {
            e.getValue().setValue(m.getStandarForArea(e.getKey()));
        }

        AsyncUtil.runAsync(() -> repo.findSkalaByKodeKriteria(m.getKodeKriteria()), list -> {
            for (int i = 1; i <= 5; i++) {
                skorDescriptions[i] = "";
            }
            for (DetailSkalaKriteriaModel d : list) {
                if (d.getSkor() >= 1 && d.getSkor() <= 5) {
                    skorDescriptions[d.getSkor()] = d.getDeskripsiSkor() != null ? d.getDeskripsiSkor() : "";
                }
            }
            switchSkor(activeSkor);
        }, err -> {
        });

        AsyncUtil.runAsync(() -> repo.findStandarAreaByKodeKriteria(m.getKodeKriteria()), areaMap -> {
            if (areaMap != null && !areaMap.isEmpty()) {
                for (Map.Entry<String, ComboBox<Integer>> e : standarAreaCombos.entrySet()) {
                    Integer val = areaMap.get(e.getKey());
                    if (val != null) {
                        e.getValue().setValue(val);
                    }
                }
            }
        }, err -> {
        });
    }

    @FXML
    private void handleSimpan() {
        skorDescriptions[activeSkor] = txtSkorDesc.getText();
        Double bobot = ValidationUtil.parseDoubleOrNull(txtBobot.getText());
        if (ValidationUtil.isBlank(txtKode.getText()) || ValidationUtil.isBlank(txtNama.getText())
                || bobot == null || bobot <= 0) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input",
                    "Kode, Nama Kriteria, dan Bobot Persen (> 0) wajib diisi.");
            return;
        }

        String kode = ValidationUtil.safeTrim(txtKode.getText());
        List<DetailSkalaKriteriaModel> skalaList = new ArrayList<>();
        List<Integer> missingScores = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String desc = ValidationUtil.safeTrim(skorDescriptions[i]);
            if (desc.isEmpty()) {
                missingScores.add(i);
            } else {
                skalaList.add(new DetailSkalaKriteriaModel(kode, i, desc));
            }
        }
        if (!missingScores.isEmpty()) {
            int firstMissing = missingScores.get(0);
            skorButtons[firstMissing].setSelected(true);
            switchSkor(firstMissing);
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Skala Penilaian",
                    "Deskripsi untuk seluruh skor (1–5) wajib diisi. Skor yang belum diisi: " + missingScores);
            return;
        }

        KriteriaSpkModel m = new KriteriaSpkModel();
        m.setKodeKriteria(kode);
        m.setNamaKriteria(ValidationUtil.safeTrim(txtNama.getText()));
        String selectedJenis = cbJenis.getValue();
        m.setJenisKriteria(JENIS_COST.equals(selectedJenis) ? "Cost" : "Benefit");
        m.setBobotPersen(bobot);
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));
        m.setDetailSkala(skalaList);
        Map<String, Integer> standarMap = new LinkedHashMap<>();
        for (Map.Entry<String, ComboBox<Integer>> e : standarAreaCombos.entrySet()) {
            Integer val = e.getValue().getValue();
            standarMap.put(e.getKey(), val != null ? val : 4);
        }
        m.setStandarArea(standarMap);

        btnSimpan.setDisable(true);
        AsyncUtil.runAsync(() -> {
            List<KriteriaSpkModel> existing = repo.findAllKriteria();
            double sumOther = existing.stream()
                    .filter(k -> !k.getKodeKriteria().equalsIgnoreCase(m.getKodeKriteria()))
                    .mapToDouble(KriteriaSpkModel::getBobotPersen)
                    .sum();
            repo.saveKriteria(m, skalaList, isEdit);
            return sumOther + bobot;
        }, totalBobot -> {
            btnSimpan.setDisable(false);
            if (totalBobot > 100.0) {
                ConfirmDialog.warning(txtKode.getScene().getWindow(), "Peringatan Bobot",
                        String.format("Data tersimpan, namun total bobot kriteria saat ini %.1f%% (melebihi 100%%).", totalBobot));
            } else {
                ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data kriteria SPK berhasil disimpan.");
            }
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("kriteria",
                "/com/mycompany/simasec/views/masterdata/KriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", null);
    }
}
