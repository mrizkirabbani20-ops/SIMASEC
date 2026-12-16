package com.mycompany.simasec;

import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Model.AbsensiModel;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Model.JabatanModel;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Model.PengajuanIzinModel;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Model.ShiftModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.config.AppConfig;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Region;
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

    private static final MasterDataRepository MASTER_REPO = new MasterDataRepository();
    private static final OperasionalRepository OPS_REPO = new OperasionalRepository();
    private static final DokumenRepository DOK_REPO = new DokumenRepository();

    private static final class PageSpec {
        final String folder;
        final String fileName;
        final String navKey;
        final String fxmlPath;
        final String group;
        final String module;
        final String page;
        final Consumer<Object> controllerInit;

        PageSpec(String folder, String fileName, String navKey, String fxmlPath,
                 String group, String module, String page) {
            this(folder, fileName, navKey, fxmlPath, group, module, page, null);
        }

        PageSpec(String folder, String fileName, String navKey, String fxmlPath,
                 String group, String module, String page, Consumer<Object> controllerInit) {
            this.folder = folder;
            this.fileName = fileName;
            this.navKey = navKey;
            this.fxmlPath = fxmlPath;
            this.group = group;
            this.module = module;
            this.page = page;
            this.controllerInit = controllerInit;
        }
    }

    private static final List<PageSpec> PAGES = List.of(
        // Master Data (19 pages)
        new PageSpec("02_MasterData", "03_DataSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml", "Master Data", null, "Data Security"),
        new PageSpec("02_MasterData", "04_TambahSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/TambahSecurity.fxml", "Master Data", "Data Security", "Tambah Security"),
        new PageSpec("02_MasterData", "05_DetailSecurity.png", "security",
            "/com/mycompany/simasec/views/masterdata/DetailSecurity.fxml", "Master Data", "Data Security", "Detail Security",
            initWith("isiDetail", SecurityModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllSecurity()))),
        new PageSpec("02_MasterData", "06_PenilaianKompetensi.png", "security",
            "/com/mycompany/simasec/views/masterdata/PenilaianKompetensi.fxml", "Master Data", "Data Security", "Penilaian Kompetensi",
            initWith("isiSecurity", SecurityModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllSecurity()))),
        new PageSpec("02_MasterData", "07_DataClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/DataClient.fxml", "Master Data", null, "Data Client"),
        new PageSpec("02_MasterData", "08_TambahClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/TambahClient.fxml", "Master Data", "Data Client", "Tambah Client"),
        new PageSpec("02_MasterData", "09_DetailClient.png", "client",
            "/com/mycompany/simasec/views/masterdata/DetailClient.fxml", "Master Data", "Data Client", "Detail Client",
            initWith("isiDetail", ClientModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllClient()))),
        new PageSpec("02_MasterData", "10_DataLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/DataLokasi.fxml", "Master Data", null, "Data Lokasi"),
        new PageSpec("02_MasterData", "11_TambahLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/TambahLokasi.fxml", "Master Data", "Data Lokasi", "Tambah Lokasi"),
        new PageSpec("02_MasterData", "12_DetailLokasi.png", "lokasi",
            "/com/mycompany/simasec/views/masterdata/DetailLokasi.fxml", "Master Data", "Data Lokasi", "Detail Lokasi",
            initWith("isiDetail", LokasiModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllLokasi()))),
        new PageSpec("02_MasterData", "13_Jabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/Jabatan.fxml", "Master Data", null, "Jabatan"),
        new PageSpec("02_MasterData", "14_TambahJabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/TambahJabatan.fxml", "Master Data", "Jabatan", "Tambah Jabatan"),
        new PageSpec("02_MasterData", "15_DetailJabatan.png", "jabatan",
            "/com/mycompany/simasec/views/masterdata/DetailJabatan.fxml", "Master Data", "Jabatan", "Detail Jabatan",
            initWith("isiDetail", JabatanModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllJabatan()))),
        new PageSpec("02_MasterData", "16_Shift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/Shift.fxml", "Master Data", null, "Shift"),
        new PageSpec("02_MasterData", "17_TambahShift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/TambahShift.fxml", "Master Data", "Shift", "Tambah Shift"),
        new PageSpec("02_MasterData", "18_DetailShift.png", "shift",
            "/com/mycompany/simasec/views/masterdata/DetailShift.fxml", "Master Data", "Shift", "Detail Shift",
            initWith("isiDetail", ShiftModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllShift()))),
        new PageSpec("02_MasterData", "19_KriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/KriteriaSpk.fxml", "Master Data", null, "Kriteria SPK"),
        new PageSpec("02_MasterData", "20_TambahKriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/TambahKriteriaSpk.fxml", "Master Data", "Kriteria SPK", "Tambah Kriteria SPK"),
        new PageSpec("02_MasterData", "21_DetailKriteriaSpk.png", "kriteria",
            "/com/mycompany/simasec/views/masterdata/DetailKriteriaSpk.fxml", "Master Data", "Kriteria SPK", "Detail Kriteria SPK",
            initWith("isiDetail", KriteriaSpkModel.class, () -> firstOrNull(() -> MASTER_REPO.findAllKriteria()))),

        // Operasional (13 pages)
        new PageSpec("03_Operasional", "22_Penempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/Penempatan.fxml", "Operasional", null, "Penempatan Security"),
        new PageSpec("03_Operasional", "23_TambahPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml", "Operasional", "Penempatan Security", "Tambah Penempatan"),
        new PageSpec("03_Operasional", "24_DetailPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/DetailPenempatan.fxml", "Operasional", "Penempatan Security", "Detail Penempatan",
            initWith("isiDetail", PenempatanModel.class, () -> firstOrNull(() -> OPS_REPO.findAllPenempatan()))),
        new PageSpec("03_Operasional", "25_RekomendasiPenempatan.png", "penempatan",
            "/com/mycompany/simasec/views/operasional/RekomendasiPenempatan.fxml", "Operasional", "Penempatan Security", "Rekomendasi Penempatan"),
        new PageSpec("03_Operasional", "26_Jadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/Jadwal.fxml", "Operasional", null, "Jadwal Shift"),
        new PageSpec("03_Operasional", "27_TambahJadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/TambahJadwal.fxml", "Operasional", "Jadwal Shift", "Tambah Jadwal"),
        new PageSpec("03_Operasional", "28_DetailJadwal.png", "jadwal",
            "/com/mycompany/simasec/views/operasional/DetailJadwal.fxml", "Operasional", "Jadwal Shift", "Detail Jadwal",
            initWith("isiDetail", JadwalModel.class, () -> firstOrNull(() -> OPS_REPO.findJadwalByRange(LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2))))),
        new PageSpec("03_Operasional", "29_Absensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/Absensi.fxml", "Operasional", null, "Absensi Harian"),
        new PageSpec("03_Operasional", "30_TambahAbsensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/TambahAbsensi.fxml", "Operasional", "Absensi Harian", "Tambah Absensi"),
        new PageSpec("03_Operasional", "31_DetailAbsensi.png", "absensi",
            "/com/mycompany/simasec/views/operasional/DetailAbsensi.fxml", "Operasional", "Absensi Harian", "Detail Absensi",
            initWith("isiDetail", AbsensiModel.class, () -> firstOrNull(() -> OPS_REPO.findAbsensiByRange(LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(1))))),
        new PageSpec("03_Operasional", "32_PengajuanIzin.png", "pengajuan-izin",
            "/com/mycompany/simasec/views/operasional/PengajuanIzin.fxml", "Operasional", null, "Pengajuan Izin"),
        new PageSpec("03_Operasional", "33_TambahPengajuanIzin.png", "pengajuan-izin",
            "/com/mycompany/simasec/views/operasional/TambahPengajuanIzin.fxml", "Operasional", "Pengajuan Izin", "Tambah Pengajuan Izin"),
        new PageSpec("03_Operasional", "34_DetailPengajuanIzin.png", "pengajuan-izin",
            "/com/mycompany/simasec/views/operasional/DetailPengajuanIzin.fxml", "Operasional", "Pengajuan Izin", "Detail Pengajuan Izin",
            initWith("isiDetail", PengajuanIzinModel.class, () -> firstOrNull(() -> OPS_REPO.findAllPengajuanIzin()))),

        // Dokumen (6 pages)
        new PageSpec("04_Dokumen", "35_Sertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml", "Dokumen", null, "Sertifikasi"),
        new PageSpec("04_Dokumen", "36_TambahSertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/TambahSertifikasi.fxml", "Dokumen", "Sertifikasi", "Tambah Sertifikasi"),
        new PageSpec("04_Dokumen", "37_DetailSertifikasi.png", "sertifikasi",
            "/com/mycompany/simasec/views/dokumen/DetailSertifikasi.fxml", "Dokumen", "Sertifikasi", "Detail Sertifikasi",
            initWith("isiDetail", SertifikasiModel.class, () -> firstOrNull(() -> DOK_REPO.findAllSertifikasi()))),
        new PageSpec("04_Dokumen", "38_Kontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/Kontrak.fxml", "Dokumen", null, "Kontrak"),
        new PageSpec("04_Dokumen", "39_TambahKontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/TambahKontrak.fxml", "Dokumen", "Kontrak", "Tambah Kontrak"),
        new PageSpec("04_Dokumen", "40_DetailKontrak.png", "kontrak",
            "/com/mycompany/simasec/views/dokumen/DetailKontrak.fxml", "Dokumen", "Kontrak", "Detail Kontrak",
            initWith("isiDetail", KontrakModel.class, () -> firstOrNull(() -> DOK_REPO.findAllKontrak()))),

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
        new PageSpec("05_Laporan", "46_LaporanPengajuanIzin.png", "laporan",
            "/com/mycompany/simasec/views/laporan/LaporanPengajuanIzin.fxml", "Laporan", "Pusat Laporan", "Laporan Cuti & Izin"),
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
                spec.navKey, spec.fxmlPath, spec.group, spec.module, spec.page, spec.controllerInit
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
            if (scene == null || scene.getRoot() == null) {
                failCount++;
                System.err.println("[FAIL] Scene is null for " + fileName);
                return;
            }

            Parent root = scene.getRoot();
            WritableImage fxImage = captureFullPage(root);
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

    private static WritableImage captureFullPage(Parent root) {
        double width = AppConfig.DEFAULT_WIDTH;
        double fullHeight = AppConfig.DEFAULT_HEIGHT;

        Node contentHost = root.lookup("#contentHost");
        ScrollPane contentScroll = null;
        ScrollPane.ScrollBarPolicy prevVbarPolicy = null;
        boolean prevFitToHeight = false;

        if (contentHost instanceof Parent) {
            contentScroll = findFirstScrollPane((Parent) contentHost);
            if (contentScroll != null && contentScroll.getContent() != null) {
                prevVbarPolicy = contentScroll.getVbarPolicy();
                prevFitToHeight = contentScroll.isFitToHeight();

                Node content = contentScroll.getContent();
                double viewportW = contentScroll.getViewportBounds().getWidth();
                if (viewportW <= 0) {
                    viewportW = width - 250.0;
                }
                content.applyCss();
                double contentPrefH = content.prefHeight(viewportW);
                double topbarHeight = 72.0;
                fullHeight = Math.max(AppConfig.DEFAULT_HEIGHT, Math.ceil(contentPrefH + topbarHeight + 24.0));

                contentScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                contentScroll.setFitToHeight(true);
            }
        }

        Region rootRegion = root instanceof Region ? (Region) root : null;
        double prevMinH = rootRegion != null ? rootRegion.getMinHeight() : Region.USE_COMPUTED_SIZE;
        double prevPrefH = rootRegion != null ? rootRegion.getPrefHeight() : Region.USE_COMPUTED_SIZE;

        if (rootRegion != null && fullHeight > AppConfig.DEFAULT_HEIGHT) {
            rootRegion.setMinHeight(fullHeight);
            rootRegion.setPrefHeight(fullHeight);
            rootRegion.resize(width, fullHeight);
        }
        root.applyCss();
        root.layout();

        WritableImage image = root.snapshot(new SnapshotParameters(), null);

        if (rootRegion != null && fullHeight > AppConfig.DEFAULT_HEIGHT) {
            rootRegion.setMinHeight(prevMinH);
            rootRegion.setPrefHeight(prevPrefH);
            rootRegion.resize(width, AppConfig.DEFAULT_HEIGHT);
        }
        if (contentScroll != null) {
            contentScroll.setVbarPolicy(prevVbarPolicy);
            contentScroll.setFitToHeight(prevFitToHeight);
        }
        root.applyCss();
        root.layout();

        return image;
    }

    private static ScrollPane findFirstScrollPane(Parent parent) {
        if (parent instanceof ScrollPane) {
            return (ScrollPane) parent;
        }
        for (Node child : parent.getChildrenUnmodifiable()) {
            if (child instanceof ScrollPane) {
                return (ScrollPane) child;
            }
            if (child instanceof Parent) {
                ScrollPane found = findFirstScrollPane((Parent) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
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

    private static <T> Consumer<Object> initWith(String methodName, Class<T> paramType, Supplier<T> dataSupplier) {
        return controller -> {
            try {
                T item = dataSupplier.get();
                if (item != null) {
                    Method m = controller.getClass().getMethod(methodName, paramType);
                    m.invoke(controller, item);
                }
            } catch (Exception e) {
                System.err.println("[WARN] Could not populate " + controller.getClass().getSimpleName() + ": " + e.getMessage());
            }
        };
    }

    @FunctionalInterface
    private interface SqlListSupplier<T> {
        List<T> get() throws Exception;
    }

    private static <T> T firstOrNull(SqlListSupplier<T> supplier) {
        try {
            List<T> list = supplier.get();
            return (list != null && !list.isEmpty()) ? list.get(0) : null;
        } catch (Exception e) {
            System.err.println("[WARN] Failed to load sample record: " + e.getMessage());
            return null;
        }
    }

    private static void runAfter(Duration delay, Runnable action) {
        PauseTransition pause = new PauseTransition(delay);
        pause.setOnFinished(event -> action.run());
        pause.play();
    }
}
