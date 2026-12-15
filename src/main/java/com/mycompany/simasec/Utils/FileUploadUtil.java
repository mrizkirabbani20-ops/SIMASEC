package com.mycompany.simasec.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilitas upload dan buka file lampiran dokumen/foto secara aman.
 */
public final class FileUploadUtil {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private FileUploadUtil() {
    }

    public static String copyToDirectory(File source, String targetDirName, String prefix, long maxBytes) throws IOException {
        if (source == null || !source.exists()) {
            throw new IOException("File sumber tidak ditemukan.");
        }
        if (maxBytes > 0 && source.length() > maxBytes) {
            throw new IOException("Ukuran file melebihi batas maksimal (" + (maxBytes / (1024 * 1024)) + " MB).");
        }
        Path dir = Paths.get(targetDirName);
        Files.createDirectories(dir);

        String originalName = source.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String safePrefix = (prefix == null || prefix.isBlank()) ? "file" : prefix.replaceAll("[^a-zA-Z0-9_-]", "_");
        String destName = safePrefix + "_" + LocalDateTime.now().format(TS_FMT) + "_" + originalName;
        Path dest = dir.resolve(destName);
        Files.copy(source.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
        return dest.toString().replace('\\', '/');
    }

    public static void openExternalFile(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IOException("Path file kosong.");
        }
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("File tidak ditemukan: " + filePath);
        }
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            new ProcessBuilder("cmd", "/c", "start", "\"\"", file.getAbsolutePath()).start();
        } else if (os.contains("mac")) {
            new ProcessBuilder("open", file.getAbsolutePath()).start();
        } else {
            new ProcessBuilder("xdg-open", file.getAbsolutePath()).start();
        }
    }
}
