package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.DashboardSummary;
import com.mycompany.simasec.Model.SystemSettingModel;
import com.mycompany.simasec.Service.SystemSettingService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.LocalDate;

/**
 * Repository agregasi data untuk halaman Dashboard.
 */
public class DashboardRepository {

    public DashboardSummary loadSummary() throws SQLException {
        DashboardSummary summary = new DashboardSummary();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Security counts
            String sqlSec = "SELECT status, COUNT(*) AS jml FROM security GROUP BY status";
            try (PreparedStatement ps = conn.prepareStatement(sqlSec);
                 ResultSet rs = ps.executeQuery()) {
                int total = 0;
                while (rs.next()) {
                    String st = rs.getString("status");
                    int c = rs.getInt("jml");
                    total += c;
                    if ("Aktif".equalsIgnoreCase(st)) {
                        summary.setSecurityAktif(c);
                    } else if ("Izin".equalsIgnoreCase(st)) {
                        summary.setSecurityIzin(c);
                    } else {
                        summary.setSecurityNonAktif(summary.getSecurityNonAktif() + c);
                    }
                }
                summary.setTotalSecurity(total);
            }

            // 2. Bertugas vs Bebas Tugas
            String sqlPenempatan = "SELECT COUNT(DISTINCT nik) AS bertugas FROM penempatan WHERE status = 'Aktif'";
            try (PreparedStatement ps = conn.prepareStatement(sqlPenempatan);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int bertugas = rs.getInt("bertugas");
                    summary.setSecurityBertugas(bertugas);
                    summary.setSecurityBebasTugas(Math.max(0, summary.getSecurityAktif() - bertugas));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM penempatan WHERE status = 'Aktif'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) summary.setPenempatanAktif(rs.getInt(1));
            }

            // 3. Client & Lokasi aktif
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM client WHERE status = 'Aktif'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) summary.setTotalClientAktif(rs.getInt(1));
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM lokasi WHERE status = 'Aktif'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) summary.setTotalLokasiAktif(rs.getInt(1));
            }

            // 4. Absensi hari ini
            String sqlAbs = "SELECT status_kehadiran, COUNT(*) AS jml FROM absensi WHERE tanggal = CURDATE() GROUP BY status_kehadiran";
            try (PreparedStatement ps = conn.prepareStatement(sqlAbs);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status_kehadiran");
                    int c = rs.getInt("jml");
                    if ("Hadir".equalsIgnoreCase(st)) {
                        summary.setHadirHariIni(c);
                    } else if ("Terlambat".equalsIgnoreCase(st)) {
                        summary.setTerlambatHariIni(c);
                    } else if ("Izin".equalsIgnoreCase(st) || "Sakit".equalsIgnoreCase(st)) {
                        summary.setIzinHariIni(summary.getIzinHariIni() + c);
                    } else {
                        summary.setAlpaHariIni(summary.getAlpaHariIni() + c);
                    }
                }
            }

            // 4b. Rekap kehadiran bulanan (bulan berjalan)
            int[] rekap = loadRekapBulan(conn, YearMonth.now());
            summary.setRekapHadirBulan(rekap[0]);
            summary.setRekapTerlambatBulan(rekap[1]);
            summary.setRekapIzinBulan(rekap[2]);
            summary.setRekapAlpaBulan(rekap[3]);

            // 5. Peringatan Operasional
            SystemSettingModel settings = SystemSettingService.getEffectiveSettings();
            String sqlKontrakExp = "SELECT COUNT(*) FROM kontrak WHERE status <> 'Berakhir' "
                    + "AND tanggal_selesai IS NOT NULL AND tanggal_selesai BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)";
            try (PreparedStatement ps = conn.prepareStatement(sqlKontrakExp)) {
                ps.setInt(1, settings.getPeringatanKontrakHari());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) summary.setKontrakSegeraBerakhir(rs.getInt(1));
                }
            }

            String sqlSertExp = "SELECT COUNT(*) FROM sertifikasi "
                    + "WHERE tanggal_berlaku IS NOT NULL AND tanggal_berlaku BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)";
            try (PreparedStatement ps = conn.prepareStatement(sqlSertExp)) {
                ps.setInt(1, settings.getPeringatanSertifikasiHari());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) summary.setSertifikasiSegeraExpired(rs.getInt(1));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM pengajuan_izin WHERE status_pengajuan = 'Pending'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) summary.setIzinPending(rs.getInt(1));
            }

            // 6. Jadwal hari ini per shift
            String sqlJadwal = "SELECT sh.nama_shift, TIME_FORMAT(sh.jam_masuk, '%H:%i') AS jm, "
                    + "TIME_FORMAT(sh.jam_pulang, '%H:%i') AS jp, COUNT(j.id_jadwal) AS jml "
                    + "FROM shift sh LEFT JOIN jadwal j ON j.kode_shift = sh.kode_shift AND j.tanggal = CURDATE() "
                    + "WHERE sh.status = 'Aktif' "
                    + "GROUP BY sh.kode_shift, sh.nama_shift, sh.jam_masuk, sh.jam_pulang "
                    + "ORDER BY sh.jam_masuk";
            try (PreparedStatement ps = conn.prepareStatement(sqlJadwal);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String jam = rs.getString("jm") + " - " + rs.getString("jp");
                    summary.getJadwalHariIni().add(new DashboardSummary.ShiftJadwalCount(
                            rs.getString("nama_shift"),
                            jam,
                            rs.getInt("jml")
                    ));
                }
            }

            // 7. Aktivitas terbaru (gabungan penempatan & cuti & absensi terbaru)
            String sqlAktivitas = "(SELECT DATE_FORMAT(p.tanggal_mulai, '%d/%m/%Y') AS waktu, 'Penempatan' AS modul, "
                    + "CONCAT(s.nama_lengkap, ' ditempatkan di ', l.nama_lokasi) AS ket, p.status AS st, p.tanggal_mulai AS tgl "
                    + "FROM penempatan p "
                    + "JOIN security s ON s.nik = p.nik "
                    + "JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                    + "ORDER BY p.tanggal_mulai DESC LIMIT 4) "
                    + "UNION ALL "
                    + "(SELECT DATE_FORMAT(c.tanggal_mulai, '%d/%m/%Y') AS waktu, 'Pengajuan Izin' AS modul, "
                    + "CONCAT(s.nama_lengkap, ' - ', c.jenis_pengajuan, ' (', c.lama_izin, ' hari)') AS ket, "
                    + "IF(c.status_pengajuan = 'Pending', 'Diproses', c.status_pengajuan) AS st, c.tanggal_mulai AS tgl "
                    + "FROM pengajuan_izin c "
                    + "JOIN security s ON s.nik = c.nik "
                    + "ORDER BY c.tanggal_mulai DESC LIMIT 4) "
                    + "ORDER BY tgl DESC LIMIT 6";
            try (PreparedStatement ps = conn.prepareStatement(sqlAktivitas);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    summary.getAktivitasTerbaru().add(new DashboardSummary.AktivitasRow(
                            rs.getString("waktu"),
                            rs.getString("modul"),
                            rs.getString("ket"),
                            rs.getString("st")
                    ));
                }
            }
        }
        return summary;
    }

    public int[] loadRekapBulan(YearMonth ym) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return loadRekapBulan(conn, ym);
        }
    }

    private int[] loadRekapBulan(Connection conn, YearMonth ym) throws SQLException {
        int[] counts = new int[4]; // 0: Hadir, 1: Terlambat, 2: Izin/Sakit, 3: Alpa
        String sql = "SELECT status_kehadiran, COUNT(*) AS jml FROM absensi WHERE tanggal BETWEEN ? AND ? GROUP BY status_kehadiran";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ym.atDay(1)));
            ps.setDate(2, Date.valueOf(ym.atEndOfMonth()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status_kehadiran");
                    int c = rs.getInt("jml");
                    if ("Hadir".equalsIgnoreCase(st)) {
                        counts[0] += c;
                    } else if ("Terlambat".equalsIgnoreCase(st)) {
                        counts[1] += c;
                    } else if ("Izin".equalsIgnoreCase(st) || "Sakit".equalsIgnoreCase(st)) {
                        counts[2] += c;
                    } else {
                        counts[3] += c;
                    }
                }
            }
        }
        return counts;
    }

    public String getPeriodeLabel() {
        LocalDate now = LocalDate.now();
        return now.getMonth().name();
    }
}
