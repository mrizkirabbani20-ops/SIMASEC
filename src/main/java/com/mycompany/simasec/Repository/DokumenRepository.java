package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Service.AuthorizationService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository untuk modul Dokumen: Sertifikasi dan Kontrak.
 */
public class DokumenRepository {

    // ======================== SERTIFIKASI ========================

    public List<SertifikasiModel> findAllSertifikasi() throws SQLException {
        List<SertifikasiModel> list = new ArrayList<>();
        String sql = "SELECT sr.*, s.nama_lengkap, j.nama_jabatan, "
                + "(SELECT l.nama_lokasi FROM penempatan p JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                + " WHERE p.nik = sr.nik AND p.status = 'Aktif' ORDER BY p.tanggal_mulai DESC LIMIT 1) AS nama_lokasi "
                + "FROM sertifikasi sr "
                + "LEFT JOIN security s ON s.nik = sr.nik "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                + "ORDER BY sr.tanggal_berlaku ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SertifikasiModel m = new SertifikasiModel();
                m.setIdSertifikasi(rs.getInt("id_sertifikasi"));
                m.setNik(rs.getString("nik"));
                m.setNamaSecurity(rs.getString("nama_lengkap"));
                m.setNamaJabatan(rs.getString("nama_jabatan"));
                m.setNamaLokasi(rs.getString("nama_lokasi"));
                m.setJenisSertifikasi(rs.getString("jenis_sertifikasi"));
                m.setNomorSertifikat(rs.getString("nomor_sertifikat"));
                Date tt = rs.getDate("tanggal_terbit");
                Date tb = rs.getDate("tanggal_berlaku");
                m.setTanggalTerbit(tt != null ? tt.toLocalDate() : null);
                m.setTanggalBerlaku(tb != null ? tb.toLocalDate() : null);
                m.setInstansiPenerbit(rs.getString("instansi_penerbit"));
                m.setFileSertifikat(rs.getString("file_sertifikat"));
                m.setKeterangan(rs.getString("keterangan"));
                list.add(m);
            }
        }
        return list;
    }

    public boolean existsDuplicateSertifikasi(String nik, String jenis, String nomor, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM sertifikasi WHERE nik = ? AND jenis_sertifikasi = ? AND nomor_sertifikat = ? AND id_sertifikasi <> ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setString(2, jenis);
            ps.setString(3, nomor);
            ps.setInt(4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void saveSertifikasi(SertifikasiModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.SERTIFIKASI_UPDATE : Permission.SERTIFIKASI_CREATE);
        String sql = isUpdate
                ? "UPDATE sertifikasi SET nik=?, jenis_sertifikasi=?, nomor_sertifikat=?, tanggal_terbit=?, tanggal_berlaku=?, instansi_penerbit=?, file_sertifikat=?, keterangan=? WHERE id_sertifikasi=?"
                : "INSERT INTO sertifikasi (nik, jenis_sertifikasi, nomor_sertifikat, tanggal_terbit, tanggal_berlaku, instansi_penerbit, file_sertifikat, keterangan) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNik());
            ps.setString(2, m.getJenisSertifikasi());
            ps.setString(3, m.getNomorSertifikat());
            ps.setDate(4, m.getTanggalTerbit() != null ? Date.valueOf(m.getTanggalTerbit()) : null);
            ps.setDate(5, m.getTanggalBerlaku() != null ? Date.valueOf(m.getTanggalBerlaku()) : null);
            ps.setString(6, m.getInstansiPenerbit());
            ps.setString(7, m.getFileSertifikat());
            ps.setString(8, m.getKeterangan());
            if (isUpdate) {
                ps.setInt(9, m.getIdSertifikasi());
            }
            ps.executeUpdate();
        }
    }

    public void deleteSertifikasi(int idSertifikasi) throws SQLException {
        AuthorizationService.requirePermission(Permission.SERTIFIKASI_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM sertifikasi WHERE id_sertifikasi = ?")) {
            ps.setInt(1, idSertifikasi);
            ps.executeUpdate();
        }
    }

    // ======================== KONTRAK ========================

    public List<KontrakModel> findAllKontrak() throws SQLException {
        List<KontrakModel> list = new ArrayList<>();
        String sql = "SELECT k.*, s.nama_lengkap, j.nama_jabatan, c.nama_client, "
                + "(SELECT l.nama_lokasi FROM penempatan p JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                + " WHERE p.nik = k.nik AND p.status = 'Aktif' ORDER BY p.tanggal_mulai DESC LIMIT 1) AS nama_lokasi "
                + "FROM kontrak k "
                + "LEFT JOIN security s ON s.nik = k.nik "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                + "LEFT JOIN client c ON c.kode_client = k.kode_client "
                + "ORDER BY k.tanggal_mulai DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KontrakModel m = new KontrakModel();
                m.setIdKontrak(rs.getInt("id_kontrak"));
                m.setNik(rs.getString("nik"));
                m.setNamaSecurity(rs.getString("nama_lengkap"));
                m.setNamaJabatan(rs.getString("nama_jabatan"));
                m.setNamaLokasi(rs.getString("nama_lokasi"));
                m.setKodeClient(rs.getString("kode_client"));
                m.setNamaClient(rs.getString("nama_client"));
                m.setNomorKontrak(rs.getString("nomor_kontrak"));
                m.setJenisKontrak(rs.getString("jenis_kontrak"));
                Date tm = rs.getDate("tanggal_mulai");
                Date ts = rs.getDate("tanggal_selesai");
                m.setTanggalMulai(tm != null ? tm.toLocalDate() : null);
                m.setTanggalSelesai(ts != null ? ts.toLocalDate() : null);
                m.setDurasiBulan(rs.getInt("durasi_bulan"));
                m.setStatus(rs.getString("status"));
                m.setKeterangan(rs.getString("keterangan"));
                m.setFileKontrak(rs.getString("file_kontrak"));
                list.add(m);
            }
        }
        return list;
    }

    public boolean existsNomorKontrak(String nomorKontrak, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM kontrak WHERE nomor_kontrak = ? AND id_kontrak <> ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomorKontrak);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasOverlappingKontrak(String nik, LocalDate start, LocalDate end, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM kontrak WHERE nik = ? AND status <> 'Berakhir' AND id_kontrak <> ? "
                + "AND tanggal_mulai <= COALESCE(?, '9999-12-31') "
                + "AND COALESCE(tanggal_selesai, '9999-12-31') >= ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setInt(2, excludeId);
            ps.setDate(3, end != null ? Date.valueOf(end) : null);
            ps.setDate(4, Date.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void saveKontrak(KontrakModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.KONTRAK_UPDATE : Permission.KONTRAK_CREATE);
        String sql = isUpdate
                ? "UPDATE kontrak SET nik=?, kode_client=?, nomor_kontrak=?, jenis_kontrak=?, tanggal_mulai=?, tanggal_selesai=?, durasi_bulan=?, status=?, keterangan=?, file_kontrak=? WHERE id_kontrak=?"
                : "INSERT INTO kontrak (nik, kode_client, nomor_kontrak, jenis_kontrak, tanggal_mulai, tanggal_selesai, durasi_bulan, status, keterangan, file_kontrak) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNik());
            ps.setString(2, m.getKodeClient());
            ps.setString(3, m.getNomorKontrak());
            ps.setString(4, m.getJenisKontrak());
            ps.setDate(5, m.getTanggalMulai() != null ? Date.valueOf(m.getTanggalMulai()) : null);
            ps.setDate(6, m.getTanggalSelesai() != null ? Date.valueOf(m.getTanggalSelesai()) : null);
            ps.setInt(7, m.getDurasiBulan());
            ps.setString(8, m.getStatus());
            ps.setString(9, m.getKeterangan());
            ps.setString(10, m.getFileKontrak());
            if (isUpdate) {
                ps.setInt(11, m.getIdKontrak());
            }
            ps.executeUpdate();
        }
    }

    public void deleteKontrak(int idKontrak) throws SQLException {
        AuthorizationService.requirePermission(Permission.KONTRAK_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM kontrak WHERE id_kontrak = ?")) {
            ps.setInt(1, idKontrak);
            ps.executeUpdate();
        }
    }
}
