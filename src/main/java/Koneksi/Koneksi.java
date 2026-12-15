package Koneksi;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Wrapper kompatibilitas koneksi database `simasec`.
 * Delegasi ke {@link DatabaseConnection}.
 */
public class Koneksi {

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
}
