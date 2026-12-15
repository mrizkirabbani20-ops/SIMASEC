package com.mycompany.simasec.config;

/**
 * Konstanta konfigurasi aplikasi SIMASEC.
 */
public final class AppConfig {

    public static final String APP_NAME = "SIMASEC";
    public static final String APP_SUBTITLE = "Security Management";
    public static final String APP_TITLE = "SIMASEC - Sistem Informasi Manajemen Security";
    public static final String APP_VERSION = "2.0.0";

    public static final double DEFAULT_WIDTH = 1440.0;
    public static final double DEFAULT_HEIGHT = 900.0;
    public static final double MIN_WIDTH = 1024.0;
    public static final double MIN_HEIGHT = 680.0;

    public static final int KONTRAK_EXPIRING_DAYS = 60;
    public static final int SERTIFIKASI_EXPIRING_DAYS = 90;
    public static final int DOKUMEN_REPORT_EXPIRING_DAYS = 30;

    public static final String DIR_FOTO_PROFIL = "foto_profil";
    public static final String DIR_DOKUMEN_CUTI = "dokumen_cuti";
    public static final String DIR_DOKUMEN_KONTRAK = "dokumen_kontrak";
    public static final String DIR_DOKUMEN_SERTIFIKAT = "dokumen_sertifikat";

    private AppConfig() {
    }
}
