package com.mycompany.simasec;

import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.config.AppConfig;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.util.Duration;
import javax.imageio.ImageIO;

/**
 * Utility runner to automatically capture screenshots of all SIMASEC pages
 * into C:\Users\ASUS\Downloads\UIUX SIMASEC without modifying src/main code.
 *
 * Run via NetBeans: Right-click this file -> Run File (Shift + F6).
 */
public class ScreenshotCaptureRunner {

    private static final Path OUTPUT_DIR = Path.of("C:\\Users\\ASUS\\Downloads\\UIUX SIMASEC");
    private static final Duration RENDER_WAIT = Duration.millis(1200);

    public static void main(String[] args) {
        Application.launch(FxApp.class, args);
    }

    public static class FxApp extends Application {
        private Stage primaryStage;
        private int successCount = 0;
        private int failCount = 0;

    private static final class PageSpec {
        final String folder;
        final String fileName;
        final String navKey;
        final String fxmlPath;
        final String group;
        final String module;
        final String page;

        PageSpec(String folder, String fileName, String navKey, String fxmlPath,
                 String group, String module, String page) {
            this.folder = folder;
            this.fileName = fileName;
            this.navKey = navKey;
            this.fxmlPath = fxmlPath;
            this.group = group;
            this.module = module;
            this.page = page;
        }
    }

    private static final List<PageSpec> PAGES = List.of(
        // Master Data (19 pages)
        new PageSpec("02_MasterData", "03_DataSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml", "Master Data", null, "Data Security"),
        new PageSpec("02_MasterData", "04_TambahSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/TambahSecurity.fxml", "Master Data", "Data Security", "Tambah Security"),
        new PageSpec("02_MasterData", "05_DetailSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/DetailSecurity.fxml", "Master Data", "Data Security", "Detail Security"),
        new PageSpec("02_MasterData", "06_PenilaianKompetensi.png", "security",
            "/com/mycompany/simasec/views/masterdata/PenilaianKompetensi.fxml", "Master Data", "Data Security", "Penilaian Kompetensi"),
        new PageSpec("02_MasterData", "07_DataClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/DataClient.fxml", "Master Data", null, "Data Client"),
        new PageSpec("02_MasterData", "08_TambahClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/TambahClient.fxml", "Master Data", "Data Client", "Tambah Client"),
        new PageSpec("02_MasterData", "09_DetailClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/DetailClient.fxml", "Master Data", "Data Client", "Detail Client"),
        new PageSpec("02_MasterData", "10_DataLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/DataLokasi.fxml", "Master Data", null, "Data Lokasi"),
        new PageSpec("02_MasterData", "11_TambahLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/TambahLokasi.fxml", "Master Data", "Data Lokasi", "Tambah Lokasi"),
        new PageSpec("02_MasterData", "12_DetailLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/DetailLokasi.fxml", "Master Data", "Data Lokasi", "Detail Lokasi"),
        new PageSpec("02_MasterData", "13_Jabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/Jabatan.fxml", "Master Data", null, "Jabatan"),
        new PageSpec("02_MasterData", "14_TambahJabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/TambahJabatan.fxml", "Master Data", "Jabatan", "Tambah Jabatan"),
        new PageSpec("02_MasterData", "15_DetailJabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/DetailJabatan.fxml", "Master Data", "Jabatan", "Detail Jabatan"),
        new PageSpec("02_MasterData", "16_Shift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/Shift.fxml", "Master Data", null, "Shift"),
        new PageSpec("02_MasterData", "17_TambahShift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/TambahShift.fxml", "Master Data", "Shift", "Tambah Shift"),
        new PageSpec("02_MasterData", "18_DetailShift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/DetailShift.fxml", "Master Data", "Shift", "Detail Shift"),
        new PageSpec("02_MasterData", "19_KriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/KriteriaSpk.fxml", "Master Data", null, "Kriteria SPK"),
        new PageSpec("02_MasterData", "20_TambahKriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/TambahKriteriaSpk.fxml", "Master Data", "Kriteria SPK", "Tambah Kriteria SPK"),
        new PageSpec("02_MasterData", "21_DetailKriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/DetailKriteriaSpk.fxml", "Master Data", "Kriteria SPK", "Detail Kriteria SPK"),

        // Operasional (13 pages)
        new PageSpec("03_Operasional", "22_Penempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/Penempatan.fxml", "Operasional", null, "Penempatan Security"),
        new PageSpec("03_Operasional", "23_TambahPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml", "Operasional", "Penempatan Security", "Tambah Penempatan"),
        new PageSpec("03_Operasional", "24_DetailPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/DetailPenempatan.fxml", "Operasional", "Penempatan Security", "Detail Penempatan"),
        new PageSpec("03_Operasional", "25_RekomendasiPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/RekomendasiPenempatan.fxml", "Operasional", "Penempatan Security", "Rekomendasi Penempatan"),
        new PageSpec("03_Operasional", "26_Jadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/Jadwal.fxml", "Operasional", null, "Jadwal Shift"),
        new PageSpec("03_Operasional", "27_TambahJadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/TambahJadwal.fxml", "Operasional", "Jadwal Shift", "Tambah Jadwal"),
        new PageSpec("03_Operasional", "28_DetailJadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/DetailJadwal.fxml", "Operasional", "Jadwal Shift", "Detail Jadwal"),
        new PageSpec("03_Operasional", "29_Absensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/Absensi.fxml", "Operasional", null, "Absensi Harian"),
        new PageSpec("03_Operasional", "30_TambahAbsensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/TambahAbsensi.fxml", "Operasional", "Absensi Harian", "Tambah Absensi"),
        new PageSpec("03_Operasional", "31_DetailAbsensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/DetailAbsensi.fxml", "Operasional", "Absensi Harian", "Detail Absensi"),
        new PageSpec("03_Operasional", "32_CutiDanIzin.png", "cuti",
            "/com/mycompany/simasec/views/operasional/CutiDanIzin.fxml", "Operasional", null, "Pengajuan Izin"),
        new PageSpec("03_Operasional", "33_TambahCutiDanIzin.png", "cuti",
            "/com/mycompany/simasec/views/operasional/TambahCutiDanIzin.fxml", "Operasional", "Pengajuan Izin", "Tambah Pengajuan Izin"),
        new PageSpec("03_Operasional", "34_DetailCutiDanIzin.png", "cuti",
            "/com/mycompany/simasec/views/operasional/DetailCutiDanIzin.fxml", "Operasional", "Pengajuan Izin", "Detail Pengajuan Izin"),

        // Dokumen (6 pages)
        new PageSpec("04_Dokumen", "35_Sertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml", "Dokumen", null, "Sertifikasi"),
        new PageSpec("04_Dokumen", "36_TambahSertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/TambahSertifikasi.fxml", "Dokumen", "Sertifikasi", "Tambah Sertifikasi"),
        new PageSpec("04_Dokumen", "37_DetailSertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/DetailSertifikasi.fxml", "Dokumen", "Sertifikasi", "Detail Sertifikasi"),
        new PageSpec("04_Dokumen", "38_Kontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/Kontrak.fxml", "Dokumen", null, "Kontrak"),
        new PageSpec("04_Dokumen", "39_TambahKontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/TambahKontrak.fxml", "Dokumen", "Kontrak", "Tambah Kontrak"),
        new PageSpec("04_Dokumen", "40_DetailKontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/DetailKontrak.fxml", "Dokumen", "Kontrak", "Detail Kontrak"),

        // Laporan (8 pages)
        new PageSpec("05_Laporan", "41_LaporanHub.png", "laporan",
            "/com/mycompany/simasec/views/laporan/Laporan.fxml", "Laporan", null, "Pusat Laporan"),
        new PageSpec("05_Laporan", "42_LaporanDataSecurity.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanDataSecurity.fxml", "Laporan", "Pusat Laporan", "Laporan Data Security"),
        new PageSpec("05_Laporan", "43_LaporanAbsensi.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanAbsensi.fxml", "Laporan", "Pusat Laporan", "Laporan Absensi"),
        new PageSpec("05_Laporan", "44_LaporanPenempatan.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanPenempatan.fxml", "Laporan", "Pusat Laporan", "Laporan Penempatan"),
        new PageSpec("05_Laporan", "45_LaporanJadwal.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanJadwal.fxml", "Laporan", "Pusat Laporan", "Laporan Jadwal"),
        new PageSpec("05_Laporan", "46_LaporanCutiDanIzin.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanCutiDanIzin.fxml", "Laporan", "Pusat Laporan", "Laporan Cuti & Izin"),
        new PageSpec("05_Laporan", "47_LaporanDokumen.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanDokumen.fxml", "Laporan", "Pusat Laporan", "Laporan Dokumen"),
        new PageSpec("05_Laporan", "48_LaporanKinerja.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanKinerja.fxml", "Laporan", "Pusat Laporan", "Laporan Kinerja"),

        // Sistem (1 page)
        new PageSpec("06_Sistem", "49_PengaturanSistem.png", "pengaturan",
            "/com/mycompany/simasec/views/core/PengaturanSistem.fxml", "Sistem", null, "Pengaturan Sistem")
    );

    @Override
    public void start(Stage stage) throws Exception {
        Files.createDirectories(OUTPUT_DIR);

        this.primaryStage = stage;
        NavigationManager.getInstance().init(stage);
        stage.setWidth(AppConfig.DEFAULT_WIDTH);
        stage.setHeight(AppConfig.DEFAULT_HEIGHT);
        stage.show();

        // 1. Capture Login Page
        NavigationManager.getInstance().showLogin();
        runAfter(RENDER_WAIT, () -> {
            capture("01_Auth_Dashboard", "01_Login.png");

            // 2. Authenticate as Super Admin & open Dashboard
            SessionManager.getInstance().login(1L, "superadmin@simasec.id", "Rahmat Hidayat", RoleCode.SUPERADMIN);
            NavigationManager.getInstance().showMainShellAndDashboard();

            runAfter(Duration.millis(1500), () -> {
                capture("01_Auth_Dashboard", "02_Dashboard.png");
                // 3. Capture all remaining pages sequentially
                captureNextPage(0);
            });
        });
    }

    private void captureNextPage(int index) {
        if (index >= PAGES.size()) {
            System.out.println("==========================================");
            System.out.println("Screenshot capture finished!");
            System.out.println("Success: " + successCount + " | Failed: " + failCount);
            System.out.println("Output : " + OUTPUT_DIR);
            System.out.println("==========================================");
            Platform.exit();
            return;
        }

        PageSpec spec = PAGES.get(index);
        try {
            NavigationManager.getInstance().navigate(
                spec.navKey, spec.fxmlPath, spec.group, spec.module, spec.page, null
            );
        } catch (Exception e) {
            System.err.println("[WARN] Error navigating to " + spec.fxmlPath + ": " + e.getMessage());
        }

        runAfter(RENDER_WAIT, () -> {
            capture(spec.folder, spec.fileName);
            captureNextPage(index + 1);
        });
    }

    private void capture(String subFolder, String fileName) {
        try {
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                failCount++;
                System.err.println("[FAIL] Scene is null for " + fileName);
                return;
            }
            WritableImage fxImage = scene.snapshot(null);
            BufferedImage bufferedImage = toBufferedImage(fxImage);

            Path targetDir = OUTPUT_DIR.resolve(subFolder);
            Files.createDirectories(targetDir);
            Path outputFile = targetDir.resolve(fileName);
            ImageIO.write(bufferedImage, "png", outputFile.toFile());

            successCount++;
            System.out.println("[OK] (" + (successCount + failCount) + "/" + (PAGES.size() + 2) + ") " + outputFile);
        } catch (IOException e) {
            failCount++;
            System.err.println("[FAIL] Could not save " + fileName + ": " + e.getMessage());
        }
    }

    private static BufferedImage toBufferedImage(WritableImage fxImage) {
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage bImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        int[] buffer = new int[width * height];
        reader.getPixels(0, 0, width, height, javafx.scene.image.PixelFormat.getIntArgbInstance(), buffer, 0, width);
        bImg.setRGB(0, 0, width, height, buffer, 0, width);
        return bImg;
    }
    }

    private static void runAfter(Duration delay, Runnable action) {
        PauseTransition pause = new PauseTransition(delay);
        pause.setOnFinished(event -> action.run());
        pause.play();
    }
}
