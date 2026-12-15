package com.mycompany.simasec.Utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/**
 * Utilitas cetak (JavaFX PrinterJob) dan ekspor CSV/Excel-compatible untuk modul Laporan.
 */
public final class ReportPrintUtil {

    private ReportPrintUtil() {
    }

    public static boolean printNode(Node node, Window owner) {
        if (node == null) {
            return false;
        }
        Printer printer = Printer.getDefaultPrinter();
        if (printer == null) {
            return false;
        }
        PrinterJob job = PrinterJob.createPrinterJob(printer);
        if (job == null) {
            return false;
        }
        if (!job.showPrintDialog(owner)) {
            return false;
        }
        PageLayout pageLayout = printer.createPageLayout(
                Paper.A4,
                PageOrientation.LANDSCAPE,
                Printer.MarginType.DEFAULT
        );
        double scaleX = pageLayout.getPrintableWidth() / Math.max(1.0, node.getBoundsInParent().getWidth());
        double scaleY = pageLayout.getPrintableHeight() / Math.max(1.0, node.getBoundsInParent().getHeight());
        double scale = Math.min(1.0, Math.min(scaleX, scaleY));
        Scale scaleTransform = new Scale(scale, scale);
        node.getTransforms().add(scaleTransform);
        try {
            boolean printed = job.printPage(pageLayout, node);
            if (printed) {
                job.endJob();
            }
            return printed;
        } finally {
            node.getTransforms().remove(scaleTransform);
        }
    }

    public static <T> File exportTableToCsv(TableView<T> table, String defaultFileName, Window owner) throws IOException {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan sebagai CSV / Excel");
        chooser.setInitialFileName(defaultFileName.endsWith(".csv") ? defaultFileName : defaultFileName + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (Excel)", "*.csv"));
        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return null;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // UTF-8 BOM agar Excel langsung membaca karakter UTF-8 dengan benar
            writer.write('\uFEFF');

            List<TableColumn<T, ?>> cols = table.getColumns();
            for (int i = 0; i < cols.size(); i++) {
                if (i > 0) {
                    writer.write(',');
                }
                writer.write(escapeCsv(cols.get(i).getText()));
            }
            writer.newLine();

            List<T> items = table.getItems();
            for (int r = 0; r < items.size(); r++) {
                for (int c = 0; c < cols.size(); c++) {
                    if (c > 0) {
                        writer.write(',');
                    }
                    Object cellData = cols.get(c).getCellData(r);
                    writer.write(escapeCsv(cellData == null ? "" : String.valueOf(cellData)));
                }
                writer.newLine();
            }
        }
        return file;
    }

    private static String escapeCsv(String val) {
        String s = val == null ? "" : val;
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
