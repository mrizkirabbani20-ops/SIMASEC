package com.mycompany.simasec.Utils;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SystemSettingModel;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Service.SystemSettingService;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaPrintableArea;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.OrientationRequested;
import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.print.JRPrinterAWT;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Utilitas ekspor PDF dan pratinjau cetak laporan menggunakan JasperReports (iReport / Jaspersoft Studio).
 */
public final class JasperReportUtil {

    private static final Map<String, JasperReport> REPORT_CACHE = new ConcurrentHashMap<>();
    private static final Locale ID_LOCALE = new Locale("id", "ID");
    private static final DateTimeFormatter PRINT_DATE_FMT =
            DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm 'WIB'", ID_LOCALE);
    private static final DateTimeFormatter SIGN_DATE_FMT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", ID_LOCALE);

    private JasperReportUtil() {
    }

    public static <T> void previewReport(TableView<T> table, List<T> allItems, String jrxmlResource,
                                         String title, String subtitle, Window owner) {
        if (!AuthorizationService.hasPermission(Permission.REPORT_PRINT)) {
            ConfirmDialog.error(owner, "Akses Ditolak", "Role Anda tidak memiliki izin mencetak laporan.");
            return;
        }
        if (table == null) return;
        List<Map<String, ?>> rows = extractRows(table, allItems);
        AsyncUtil.runAsync(() -> fillReport(jrxmlResource, title, subtitle, rows),
                print -> SwingUtilities.invokeLater(() -> {
                    String safeTitle = (title != null && !title.isBlank()) ? title : "Laporan SIMASEC";
                    print.setName(safeTitle);
                    JasperViewer viewer = new JasperViewer(print, false);
                    viewer.setTitle("SimasecReports - " + safeTitle);
                    overridePrintButtonJobName(viewer.getContentPane(), print, "SimasecReports - " + safeTitle);
                    viewer.setVisible(true);
                }),
                err -> ConfirmDialog.error(owner, "Gagal Membuka Pratinjau", err.getMessage()));
    }

    public static <T> void exportToPdf(TableView<T> table, List<T> allItems, String jrxmlResource,
                                       String title, String subtitle,
                                       String defaultFileName, Window owner) {
        if (!AuthorizationService.hasPermission(Permission.REPORT_EXPORT)) {
            ConfirmDialog.error(owner, "Akses Ditolak", "Role Anda tidak memiliki izin mengekspor laporan.");
            return;
        }
        if (table == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan sebagai PDF (SimasecReports)");
        chooser.setInitialFileName(defaultFileName.endsWith(".pdf") ? defaultFileName : defaultFileName + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document (*.pdf)", "*.pdf"));
        File file = chooser.showSaveDialog(owner);
        if (file == null) return;

        List<Map<String, ?>> rows = extractRows(table, allItems);
        AsyncUtil.runAsync(() -> {
            JasperPrint print = fillReport(jrxmlResource, title, subtitle, rows);
            String safeTitle = (title != null && !title.isBlank()) ? title : "Laporan SIMASEC";
            print.setName(safeTitle);

            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(print));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(file));
            SimplePdfExporterConfiguration config = new SimplePdfExporterConfiguration();
            config.setMetadataTitle("SimasecReports - " + safeTitle);
            config.setMetadataCreator("SimasecReports");
            config.setMetadataAuthor(SystemSettingService.getEffectiveSettings().getCompanyName());
            exporter.setConfiguration(config);
            exporter.exportReport();
            return file;
        }, saved -> ConfirmDialog.info(owner, "Ekspor PDF Berhasil",
                "Laporan berhasil diekspor ke:\n" + saved.getAbsolutePath()),
                err -> ConfirmDialog.error(owner, "Gagal Ekspor PDF", err.getMessage()));
    }

    private static void overridePrintButtonJobName(Container root, JasperPrint print, String jobName) {
        if (root == null) return;
        for (Component comp : root.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                String tip = btn.getToolTipText();
                if (tip != null && (tip.toLowerCase().contains("print") || tip.toLowerCase().contains("cetak"))) {
                    for (var l : btn.getActionListeners()) {
                        btn.removeActionListener(l);
                    }
                    btn.addActionListener(ev -> {
                        try {
                            PrinterJob job = PrinterJob.getPrinterJob();
                            job.setJobName(jobName);
                            JRPrinterAWT jrPrinter = new JRPrinterAWT(print) {};
                            Printable responsivePrintable = (graphics, pageFormat, pageIndex) -> {
                                double pw = Math.max(1.0, print.getPageWidth());
                                double ph = Math.max(1.0, print.getPageHeight());
                                double availX = pageFormat.getImageableX();
                                double availY = pageFormat.getImageableY();
                                double availW = Math.max(1.0, pageFormat.getImageableWidth());
                                double availH = Math.max(1.0, pageFormat.getImageableHeight());
                                double scale = Math.min(availW / pw, availH / ph);
                                double offsetX = availX + (availW - pw * scale) / 2.0;
                                double offsetY = availY + (availH - ph * scale) / 2.0;

                                PageFormat unclippedPf = new PageFormat();
                                Paper paper = new Paper();
                                paper.setSize(pw, ph);
                                paper.setImageableArea(0, 0, pw, ph);
                                unclippedPf.setPaper(paper);
                                unclippedPf.setOrientation(PageFormat.PORTRAIT);

                                Graphics2D g2 = (Graphics2D) graphics.create();
                                g2.translate(offsetX, offsetY);
                                g2.scale(scale, scale);
                                try {
                                    return jrPrinter.print(g2, unclippedPf, pageIndex);
                                } finally {
                                    g2.dispose();
                                }
                            };
                            job.setPrintable(responsivePrintable);

                            PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
                            attrs.add(MediaSizeName.ISO_A4);
                            attrs.add(new MediaPrintableArea(0f, 0f, 210f, 297f, MediaPrintableArea.MM));
                            attrs.add(print.getPageWidth() >= print.getPageHeight()
                                    ? OrientationRequested.LANDSCAPE
                                    : OrientationRequested.PORTRAIT);

                            if (job.printDialog(attrs)) {
                                job.print(attrs);
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(root, "Gagal mencetak laporan: " + ex.getMessage(),
                                    "SimasecReports", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    return;
                }
            }
            if (comp instanceof Container) {
                overridePrintButtonJobName((Container) comp, print, jobName);
            }
        }
    }

    public static JasperPrint fillReport(String jrxmlResource, String title, String subtitle,
                                         List<Map<String, ?>> rows) throws JRException {
        JasperReport report = getCompiledReport(jrxmlResource);
        SystemSettingModel settings = SystemSettingService.getEffectiveSettings();
        LocalDateTime now = LocalDateTime.now();

        Map<String, Object> params = new HashMap<>();
        params.put("REPORT_TITLE", title != null ? title : "Laporan SIMASEC");
        params.put("REPORT_SUBTITLE", subtitle != null ? subtitle : "");
        params.put("PRINT_DATE", "Dicetak: " + now.format(PRINT_DATE_FMT));

        String companyName = settings.getCompanyName() != null && !settings.getCompanyName().isBlank()
                ? settings.getCompanyName().toUpperCase()
                : "PT. SIMASEC GUARD NUSANTARA";
        params.put("COMPANY_NAME", companyName);
        params.put("COMPANY_ADDRESS", settings.getCompanyAddress() != null ? settings.getCompanyAddress() : "");

        StringBuilder contact = new StringBuilder();
        if (settings.getCompanyPhone() != null && !settings.getCompanyPhone().isBlank()) {
            contact.append("Telp: ").append(settings.getCompanyPhone().trim());
        }
        if (settings.getCompanyEmail() != null && !settings.getCompanyEmail().isBlank()) {
            if (contact.length() > 0) contact.append("  |  ");
            contact.append("Email: ").append(settings.getCompanyEmail().trim());
        }
        params.put("COMPANY_CONTACT", contact.toString());

        BufferedImage logoImage = null;
        if (settings.getCompanyLogoPath() != null && !settings.getCompanyLogoPath().isBlank()) {
            try {
                File logoFile = new File(settings.getCompanyLogoPath());
                if (logoFile.exists() && logoFile.isFile()) {
                    logoImage = ImageIO.read(logoFile);
                }
            } catch (Exception ignored) {
            }
        }
        params.put("COMPANY_LOGO", logoImage);

        String city = settings.getReportCity() != null && !settings.getReportCity().isBlank()
                ? settings.getReportCity().trim()
                : "Jakarta Selatan";
        params.put("SIGN_DATE", city + ", " + now.format(SIGN_DATE_FMT));
        params.put("SIGNER_NAME", settings.getSignerName() != null ? settings.getSignerName() : "");
        params.put("SIGNER_TITLE", settings.getSignerTitle() != null ? settings.getSignerTitle() : "");

        JRMapCollectionDataSource ds = new JRMapCollectionDataSource(rows);
        return JasperFillManager.fillReport(report, params, ds);
    }

    private static JasperReport getCompiledReport(String jrxmlResource) throws JRException {
        JasperReport cached = REPORT_CACHE.get(jrxmlResource);
        if (cached != null) {
            return cached;
        }
        InputStream in = JasperReportUtil.class.getResourceAsStream(jrxmlResource);
        if (in == null) {
            throw new JRException("Template JRXML tidak ditemukan: " + jrxmlResource);
        }
        JasperReport compiled = JasperCompileManager.compileReport(in);
        REPORT_CACHE.put(jrxmlResource, compiled);
        return compiled;
    }

    private static <T> List<Map<String, ?>> extractRows(TableView<T> table, List<T> allItems) {
        List<Map<String, ?>> rows = new ArrayList<>();
        List<TableColumn<T, ?>> cols = table.getColumns();
        List<T> source = (allItems != null && !allItems.isEmpty()) ? allItems : table.getItems();
        if (source == null) return rows;

        for (int r = 0; r < source.size(); r++) {
            T item = source.get(r);
            Map<String, Object> row = new HashMap<>();
            for (int c = 0; c < cols.size(); c++) {
                TableColumn<T, ?> col = cols.get(c);
                Object val;
                if ("No".equalsIgnoreCase(col.getText())) {
                    val = String.valueOf(r + 1);
                } else {
                    ObservableValue<?> obs = col.getCellObservableValue(item);
                    val = obs != null ? obs.getValue() : null;
                }
                row.put("f" + c, val == null ? "-" : String.valueOf(val));
            }
            rows.add(row);
        }
        return rows;
    }
}
