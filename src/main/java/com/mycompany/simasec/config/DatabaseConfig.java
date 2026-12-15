package com.mycompany.simasec.config;

/**
 * Konfigurasi koneksi database MySQL untuk SIMASEC.
 * Mendukung override melalui system property atau environment variable.
 */
public final class DatabaseConfig {

    public static final String URL = System.getProperty(
            "simasec.db.url",
            System.getenv().getOrDefault("SIMASEC_DB_URL", "jdbc:mysql://localhost:3306/simasec?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true")
    );

    public static final String USER = System.getProperty(
            "simasec.db.user",
            System.getenv().getOrDefault("SIMASEC_DB_USER", "root")
    );

    public static final String PASSWORD = System.getProperty(
            "simasec.db.password",
            System.getenv().getOrDefault("SIMASEC_DB_PASSWORD", "")
    );

    private DatabaseConfig() {
    }
}
