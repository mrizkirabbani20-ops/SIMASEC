package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.SpkService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

public class DetailSecurityController {

    @FXML private Button btnKembali, btnKompetensi, btnEdit;
    @FXML private ImageView imgFoto;
    @FXML private Label lblInisial, lblNama, lblMeta, lblLokasiHeader;
    @FXML private StackPane badgeHost, icoPersonal, icoKualifikasi, sertBadgeHost;
    @FXML private Label lblNik, lblGender, lblTtl, lblTelepon, lblAlamat;
    @FXML private Label lblSertJudul, lblSertSub, lblSpkSub, lblSpkSkor, lblAbsSub, lblAbsPct;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final SpkService spkService = new SpkService();
    private SecurityModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.SECURITY_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        if (btnKompetensi != null) {
            btnKompetensi.setVisible(canEdit);
            btnKompetensi.setManaged(canEdit);
        }
        icoPersonal.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#325F9E"));
        icoKualifikasi.getChildren().setAll(IconHelper.icon(IconHelper.AWARD, 18, "#325F9E"));
        imgFoto.setClip(new Circle(36, 36, 36));
        imgFoto.setPreserveRatio(false);
    }

    public void isiDetail(SecurityModel m) {
        this.current = m;
        lblNama.setText(m.getNamaLengkap());
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));

        String jab = m.getNamaJabatan() != null ? m.getNamaJabatan() : "-";
        String gabung = m.getTanggalBergabung() != null ? "Bergabung " + DateUtil.formatDate(m.getTanggalBergabung()) : "-";
        lblMeta.setText("ID: " + m.getNik() + "  •  " + jab + "  •  " + gabung);
        lblLokasiHeader.setText(m.getLokasiPenempatan() != null ? m.getLokasiPenempatan() : "Belum Ditempatkan");

        lblNik.setText(m.getNik());
        lblGender.setText(m.getJenisKelamin() != null ? m.getJenisKelamin() : "-");
        String tl = m.getTempatLahir() != null && !m.getTempatLahir().isBlank() ? m.getTempatLahir() : "-";
        lblTtl.setText(tl + ", " + DateUtil.formatDate(m.getTanggalLahir()));
        lblTelepon.setText(m.getNoTelepon() != null ? m.getNoTelepon() : "-");
        lblAlamat.setText(m.getAlamat() != null && !m.getAlamat().isBlank() ? m.getAlamat() : "-");

        // Tombol Penilaian Kompetensi: icon bintang fill emas jika sudah 100%, outline jika belum
        if (m.isKompetensiLengkap()) {
            btnKompetensi.setGraphic(IconHelper.icon(IconHelper.STAR, 16, "#EAB308"));
        } else {
            btnKompetensi.setGraphic(IconHelper.iconOutline(IconHelper.STAR, 16, "#74777F", 1.8));
        }

        boolean fotoLoaded = false;
        if (m.getFotoProfil() != null && !m.getFotoProfil().isBlank()) {
            File f = new File(m.getFotoProfil());
            if (f.exists()) {
                Image img = new Image(f.toURI().toString());
                double w = img.getWidth();
                double h = img.getHeight();
                if (w > 0 && h > 0) {
                    double size = Math.min(w, h);
                    imgFoto.setViewport(new Rectangle2D((w - size) / 2.0, (h - size) / 2.0, size, size));
                }
                imgFoto.setImage(img);
                lblInisial.setVisible(false);
                fotoLoaded = true;
            }
        }
        if (!fotoLoaded && m.getNamaLengkap() != null && !m.getNamaLengkap().isBlank()) {
            imgFoto.setImage(null);
            lblInisial.setVisible(true);
            String[] parts = m.getNamaLengkap().trim().split("\\s+");
            String ini = parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
                    : m.getNamaLengkap().substring(0, Math.min(2, m.getNamaLengkap().length())).toUpperCase();
            lblInisial.setText(ini);
        }

        // Muat data Kualifikasi & Sertifikasi secara async
        AsyncUtil.runAsync(() -> {
            Object[] extras = repo.findSecurityDetailExtras(m.getNik());
            double skor = spkService.hitungSkorGlobalNik(m.getNik());
            return new Object[]{extras, skor};
        }, res -> {
            Object[] extras = (Object[]) res[0];
            double skor = (Double) res[1];

            String jenisSert = (String) extras[0];
            LocalDate tglBerlaku = (LocalDate) extras[1];
            int hadir = (Integer) extras[2];
            int totalAbs = (Integer) extras[3];

            if (jenisSert != null) {
                lblSertJudul.setText("Sertifikat " + jenisSert);
                lblSertSub.setText("Berlaku s/d " + DateUtil.formatDate(tglBerlaku));
                String statusSert = "Valid";
                if (tglBerlaku != null) {
                    LocalDate today = LocalDate.now();
                    if (tglBerlaku.isBefore(today)) statusSert = "Berakhir";
                    else if (!tglBerlaku.isAfter(today.plusDays(AppConfig.SERTIFIKASI_EXPIRING_DAYS))) statusSert = "Segera Berakhir";
                }
                sertBadgeHost.getChildren().setAll(StatusBadge.create(statusSert));
            } else {
                lblSertJudul.setText("Sertifikasi");
                lblSertSub.setText("Belum ada data sertifikasi");
                sertBadgeHost.getChildren().setAll(StatusBadge.create("Belum Ada"));
            }

            if (skor > 0) {
                lblSpkSkor.setText(String.format("%.4f", skor));
                lblSpkSub.setText("Metode SAW • Penilaian Lengkap");
            } else {
                lblSpkSkor.setText("-");
                lblSpkSub.setText("Belum dinilai lengkap");
            }

            double pct = totalAbs > 0 ? (hadir * 100.0 / totalAbs) : 0.0;
            lblAbsPct.setText(String.format("%.0f%%", pct));
            lblAbsSub.setText(hadir + " hadir dari " + totalAbs + " hari kerja");
        }, err -> {
        });
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml",
                "Master Data", "Data Security", null
        );
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahSecurityController>navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/TambahSecurity.fxml",
                "Master Data", "Data Security", "Edit Security",
                c -> c.isiUntukEdit(current)
        );
    }

    @FXML
    private void handleKompetensi() {
        if (current == null) return;
        NavigationManager.getInstance().<PenilaianKompetensiController>navigate(
                "security",
                "/com/mycompany/simasec/views/masterdata/PenilaianKompetensi.fxml",
                "Master Data", "Data Security", "Penilaian Kompetensi",
                c -> c.isiSecurity(current)
        );
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        boolean ok = ConfirmDialog.confirm(lblNama.getScene().getWindow(),
                "Hapus Security", "Yakin ingin menghapus " + current.getNamaLengkap() + "?");
        if (!ok) return;

        AsyncUtil.runBg(() -> {
            try {
                repo.deleteSecurity(current.getNik());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNama.getScene().getWindow(),
                "Gagal Menghapus", "Data tidak dapat dihapus karena masih digunakan di modul lain."));
    }
}
