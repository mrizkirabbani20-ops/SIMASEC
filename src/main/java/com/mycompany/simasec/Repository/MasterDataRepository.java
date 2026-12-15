package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.*;
import com.mycompany.simasec.Service.AuthorizationService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repository terpusat untuk seluruh modul Master Data dan Penilaian Kompetensi SPK.
 */
public class MasterDataRepository {

    public static final List<String> TIPE_AREA_STANDAR = List.of(
            "Perbankan",
            "Perkantoran / Mall",
            "Kawasan Industri",
            "Gudang",
            "Perumahan"
    );

    // ======================== SECURITY ========================

    public List<SecurityModel> findAllSecurity() throws SQLException {
        List<SecurityModel> list = new ArrayList<>();
        String sql = "SELECT s.*, j.nama_jabatan, "
                + "(SELECT l.nama_lokasi FROM penempatan p "
                + " JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                + " WHERE p.nik = s.nik AND p.status = 'Aktif' "
                + " ORDER BY p.created_at DESC LIMIT 1) AS lokasi_aktif, "
                + "((SELECT COUNT(*) FROM kriteria_spk) > 0 AND "
                + " (SELECT COUNT(DISTINCT ps.kode_kriteria) FROM penilaian_security ps WHERE ps.nik = s.nik) "
                + " >= (SELECT COUNT(*) FROM kriteria_spk)) AS kompetensi_lengkap "
                + "FROM security s "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                + "ORDER BY s.nama_lengkap ASC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            OperasionalRepository.syncSecurityCutiStatuses(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SecurityModel m = new SecurityModel();
                    m.setNik(rs.getString("nik"));
                    m.setNamaLengkap(rs.getString("nama_lengkap"));
                    m.setTempatLahir(rs.getString("tempat_lahir"));
                    Date tglLahir = rs.getDate("tanggal_lahir");
                    m.setTanggalLahir(tglLahir != null ? tglLahir.toLocalDate() : null);
                    m.setJenisKelamin(rs.getString("jenis_kelamin"));
                    m.setNoTelepon(rs.getString("no_telepon"));
                    m.setAlamat(rs.getString("alamat"));
                    m.setFotoProfil(rs.getString("foto_profil"));
                    m.setStatus(rs.getString("status"));
                    m.setKodeJabatan(rs.getString("kode_jabatan"));
                    m.setNamaJabatan(rs.getString("nama_jabatan"));
                    m.setLokasiPenempatan(rs.getString("lokasi_aktif"));
                    Date tglGabung = rs.getDate("tanggal_bergabung");
                    m.setTanggalBergabung(tglGabung != null ? tglGabung.toLocalDate() : null);
                    m.setKompetensiLengkap(rs.getBoolean("kompetensi_lengkap"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    public void saveSecurity(SecurityModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.SECURITY_UPDATE : Permission.SECURITY_CREATE);
        String sql = isUpdate
                ? "UPDATE security SET nama_lengkap=?, tempat_lahir=?, tanggal_lahir=?, jenis_kelamin=?, "
                + "no_telepon=?, alamat=?, foto_profil=?, status=?, kode_jabatan=?, tanggal_bergabung=? WHERE nik=?"
                : "INSERT INTO security (nik, nama_lengkap, tempat_lahir, tanggal_lahir, jenis_kelamin, "
                + "no_telepon, alamat, foto_profil, status, kode_jabatan, tanggal_bergabung) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNamaLengkap());
                ps.setString(2, m.getTempatLahir());
                ps.setDate(3, m.getTanggalLahir() != null ? Date.valueOf(m.getTanggalLahir()) : null);
                ps.setString(4, m.getJenisKelamin());
                ps.setString(5, m.getNoTelepon());
                ps.setString(6, m.getAlamat());
                ps.setString(7, m.getFotoProfil());
                ps.setString(8, m.getStatus());
                ps.setString(9, m.getKodeJabatan());
                ps.setDate(10, m.getTanggalBergabung() != null ? Date.valueOf(m.getTanggalBergabung()) : null);
                ps.setString(11, m.getNik());
            } else {
                ps.setString(1, m.getNik());
                ps.setString(2, m.getNamaLengkap());
                ps.setString(3, m.getTempatLahir());
                ps.setDate(4, m.getTanggalLahir() != null ? Date.valueOf(m.getTanggalLahir()) : null);
                ps.setString(5, m.getJenisKelamin());
                ps.setString(6, m.getNoTelepon());
                ps.setString(7, m.getAlamat());
                ps.setString(8, m.getFotoProfil());
                ps.setString(9, m.getStatus());
                ps.setString(10, m.getKodeJabatan());
                ps.setDate(11, m.getTanggalBergabung() != null ? Date.valueOf(m.getTanggalBergabung()) : null);
            }
            ps.executeUpdate();
        }
    }

    public void deleteSecurity(String nik) throws SQLException {
        AuthorizationService.requirePermission(Permission.SECURITY_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM security WHERE nik = ?")) {
            ps.setString(1, nik);
            ps.executeUpdate();
        }
    }

    // ======================== CLIENT ========================

    public List<ClientModel> findAllClient() throws SQLException {
        List<ClientModel> list = new ArrayList<>();
        String sql = "SELECT c.*, "
                + "(SELECT COUNT(*) FROM lokasi l WHERE l.kode_client = c.kode_client) AS jml_lokasi, "
                + "(SELECT COUNT(*) FROM penempatan p WHERE p.kode_client = c.kode_client AND p.status = 'Aktif') AS jml_security "
                + "FROM client c ORDER BY c.nama_client ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ClientModel m = new ClientModel();
                m.setKodeClient(rs.getString("kode_client"));
                m.setNamaClient(rs.getString("nama_client"));
                m.setAlamat(rs.getString("alamat"));
                m.setNamaPic(rs.getString("nama_pic"));
                m.setNoTelepon(rs.getString("no_telepon"));
                m.setEmail(rs.getString("email"));
                m.setStatus(rs.getString("status"));
                m.setJumlahLokasi(rs.getInt("jml_lokasi"));
                m.setJumlahSecurity(rs.getInt("jml_security"));
                list.add(m);
            }
        }
        return list;
    }

    public void saveClient(ClientModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.CLIENT_UPDATE : Permission.CLIENT_CREATE);
        String sql = isUpdate
                ? "UPDATE client SET nama_client=?, alamat=?, nama_pic=?, no_telepon=?, email=?, status=? WHERE kode_client=?"
                : "INSERT INTO client (kode_client, nama_client, alamat, nama_pic, no_telepon, email, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNamaClient());
                ps.setString(2, m.getAlamat());
                ps.setString(3, m.getNamaPic());
                ps.setString(4, m.getNoTelepon());
                ps.setString(5, m.getEmail());
                ps.setString(6, m.getStatus());
                ps.setString(7, m.getKodeClient());
            } else {
                ps.setString(1, m.getKodeClient());
                ps.setString(2, m.getNamaClient());
                ps.setString(3, m.getAlamat());
                ps.setString(4, m.getNamaPic());
                ps.setString(5, m.getNoTelepon());
                ps.setString(6, m.getEmail());
                ps.setString(7, m.getStatus());
            }
            ps.executeUpdate();
        }
    }

    public void deleteClient(String kodeClient) throws SQLException {
        AuthorizationService.requirePermission(Permission.CLIENT_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM client WHERE kode_client = ?")) {
            ps.setString(1, kodeClient);
            ps.executeUpdate();
        }
    }

    // ======================== LOKASI ========================

    public List<LokasiModel> findAllLokasi() throws SQLException {
        List<LokasiModel> list = new ArrayList<>();
        String sql = "SELECT l.*, c.nama_client FROM lokasi l "
                + "LEFT JOIN client c ON c.kode_client = l.kode_client "
                + "ORDER BY l.nama_lokasi ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LokasiModel m = new LokasiModel();
                m.setKodeLokasi(rs.getString("kode_lokasi"));
                m.setNamaLokasi(rs.getString("nama_lokasi"));
                m.setKodeClient(rs.getString("kode_client"));
                m.setNamaClient(rs.getString("nama_client"));
                m.setNamaPicSite(rs.getString("nama_pic_site"));
                m.setAlamatLengkap(rs.getString("alamat_lengkap"));
                m.setProvinsi(rs.getString("provinsi"));
                m.setKotaKabupaten(rs.getString("kota_kabupaten"));
                m.setKodePos(rs.getString("kode_pos"));
                m.setNoTeleponSite(rs.getString("no_telepon_site"));
                m.setStatus(rs.getString("status"));
                m.setTipeArea(rs.getString("tipe_area"));
                list.add(m);
            }
        }
        return list;
    }

    public void saveLokasi(LokasiModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.LOKASI_UPDATE : Permission.LOKASI_CREATE);
        String sql = isUpdate
                ? "UPDATE lokasi SET nama_lokasi=?, kode_client=?, nama_pic_site=?, alamat_lengkap=?, provinsi=?, "
                + "kota_kabupaten=?, kode_pos=?, no_telepon_site=?, status=?, tipe_area=? WHERE kode_lokasi=?"
                : "INSERT INTO lokasi (kode_lokasi, nama_lokasi, kode_client, nama_pic_site, alamat_lengkap, provinsi, "
                + "kota_kabupaten, kode_pos, no_telepon_site, status, tipe_area) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNamaLokasi());
                ps.setString(2, m.getKodeClient());
                ps.setString(3, m.getNamaPicSite());
                ps.setString(4, m.getAlamatLengkap());
                ps.setString(5, m.getProvinsi());
                ps.setString(6, m.getKotaKabupaten());
                ps.setString(7, m.getKodePos());
                ps.setString(8, m.getNoTeleponSite());
                ps.setString(9, m.getStatus());
                ps.setString(10, m.getTipeArea());
                ps.setString(11, m.getKodeLokasi());
            } else {
                ps.setString(1, m.getKodeLokasi());
                ps.setString(2, m.getNamaLokasi());
                ps.setString(3, m.getKodeClient());
                ps.setString(4, m.getNamaPicSite());
                ps.setString(5, m.getAlamatLengkap());
                ps.setString(6, m.getProvinsi());
                ps.setString(7, m.getKotaKabupaten());
                ps.setString(8, m.getKodePos());
                ps.setString(9, m.getNoTeleponSite());
                ps.setString(10, m.getStatus());
                ps.setString(11, m.getTipeArea());
            }
            ps.executeUpdate();
        }
    }

    public void deleteLokasi(String kodeLokasi) throws SQLException {
        AuthorizationService.requirePermission(Permission.LOKASI_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM lokasi WHERE kode_lokasi = ?")) {
            ps.setString(1, kodeLokasi);
            ps.executeUpdate();
        }
    }

    // ======================== JABATAN ========================

    public List<JabatanModel> findAllJabatan() throws SQLException {
        List<JabatanModel> list = new ArrayList<>();
        String sql = "SELECT j.*, (SELECT COUNT(*) FROM security s WHERE s.kode_jabatan = j.kode_jabatan) AS jml "
                + "FROM jabatan j ORDER BY j.nama_jabatan ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JabatanModel m = new JabatanModel();
                m.setKodeJabatan(rs.getString("kode_jabatan"));
                m.setNamaJabatan(rs.getString("nama_jabatan"));
                m.setLevelJabatan(rs.getString("level_jabatan"));
                m.setStatus(rs.getString("status"));
                m.setKeterangan(rs.getString("keterangan"));
                m.setDeskripsiTugas(rs.getString("deskripsi_tugas"));
                m.setJumlahSecurity(rs.getInt("jml"));
                list.add(m);
            }
        }
        return list;
    }

    public void saveJabatan(JabatanModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.JABATAN_UPDATE : Permission.JABATAN_CREATE);
        String sql = isUpdate
                ? "UPDATE jabatan SET nama_jabatan=?, level_jabatan=?, status=?, keterangan=?, deskripsi_tugas=? WHERE kode_jabatan=?"
                : "INSERT INTO jabatan (kode_jabatan, nama_jabatan, level_jabatan, status, keterangan, deskripsi_tugas) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNamaJabatan());
                ps.setString(2, m.getLevelJabatan());
                ps.setString(3, m.getStatus());
                ps.setString(4, m.getKeterangan());
                ps.setString(5, m.getDeskripsiTugas());
                ps.setString(6, m.getKodeJabatan());
            } else {
                ps.setString(1, m.getKodeJabatan());
                ps.setString(2, m.getNamaJabatan());
                ps.setString(3, m.getLevelJabatan());
                ps.setString(4, m.getStatus());
                ps.setString(5, m.getKeterangan());
                ps.setString(6, m.getDeskripsiTugas());
            }
            ps.executeUpdate();
        }
    }

    public void deleteJabatan(String kodeJabatan) throws SQLException {
        AuthorizationService.requirePermission(Permission.JABATAN_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM jabatan WHERE kode_jabatan = ?")) {
            ps.setString(1, kodeJabatan);
            ps.executeUpdate();
        }
    }

    // ======================== SHIFT ========================

    public List<ShiftModel> findAllShift() throws SQLException {
        List<ShiftModel> list = new ArrayList<>();
        String sql = "SELECT * FROM shift ORDER BY jam_masuk ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ShiftModel m = new ShiftModel();
                m.setKodeShift(rs.getString("kode_shift"));
                m.setNamaShift(rs.getString("nama_shift"));
                Time jm = rs.getTime("jam_masuk");
                Time jp = rs.getTime("jam_pulang");
                m.setJamMasuk(jm != null ? jm.toLocalTime() : null);
                m.setJamPulang(jp != null ? jp.toLocalTime() : null);
                String lintas = rs.getString("melewati_hari_berikutnya");
                m.setMelewatiHariBerikutnya("Ya".equalsIgnoreCase(lintas) || "1".equals(lintas) || "true".equalsIgnoreCase(lintas));
                m.setKeterangan(rs.getString("keterangan"));
                m.setStatus(rs.getString("status"));
                list.add(m);
            }
        }
        return list;
    }

    public void saveShift(ShiftModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.SHIFT_UPDATE : Permission.SHIFT_CREATE);
        String sql = isUpdate
                ? "UPDATE shift SET nama_shift=?, jam_masuk=?, jam_pulang=?, melewati_hari_berikutnya=?, keterangan=?, status=? WHERE kode_shift=?"
                : "INSERT INTO shift (kode_shift, nama_shift, jam_masuk, jam_pulang, melewati_hari_berikutnya, keterangan, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNamaShift());
                ps.setTime(2, Time.valueOf(m.getJamMasuk()));
                ps.setTime(3, Time.valueOf(m.getJamPulang()));
                ps.setString(4, m.isMelewatiHariBerikutnya() ? "Ya" : "Tidak");
                ps.setString(5, m.getKeterangan());
                ps.setString(6, m.getStatus());
                ps.setString(7, m.getKodeShift());
            } else {
                ps.setString(1, m.getKodeShift());
                ps.setString(2, m.getNamaShift());
                ps.setTime(3, Time.valueOf(m.getJamMasuk()));
                ps.setTime(4, Time.valueOf(m.getJamPulang()));
                ps.setString(5, m.isMelewatiHariBerikutnya() ? "Ya" : "Tidak");
                ps.setString(6, m.getKeterangan());
                ps.setString(7, m.getStatus());
            }
            ps.executeUpdate();
        }
    }

    public void deleteShift(String kodeShift) throws SQLException {
        AuthorizationService.requirePermission(Permission.SHIFT_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM shift WHERE kode_shift = ?")) {
            ps.setString(1, kodeShift);
            ps.executeUpdate();
        }
    }

    // ======================== KRITERIA SPK & PENILAIAN ========================

    private volatile boolean kriteriaNormalized = false;

    public void normalizeKriteriaCodesIfNeeded() {
        if (kriteriaNormalized) {
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean hasUnpadded = false;
            try (PreparedStatement ps = conn.prepareStatement("SELECT kode_kriteria FROM kriteria_spk WHERE kode_kriteria REGEXP '^C[1-9]$' LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                hasUnpadded = rs.next();
            }
            if (hasUnpadded) {
                conn.setAutoCommit(false);
                try (java.sql.Statement st = conn.createStatement()) {
                    st.execute("SET FOREIGN_KEY_CHECKS = 0");
                    for (int i = 1; i <= 9; i++) {
                        String oldCode = "C" + i;
                        String newCode = "C0" + i;
                        try (PreparedStatement u1 = conn.prepareStatement("UPDATE penilaian_security SET kode_kriteria = ? WHERE kode_kriteria = ?")) {
                            u1.setString(1, newCode);
                            u1.setString(2, oldCode);
                            u1.executeUpdate();
                        }
                        try (PreparedStatement u2 = conn.prepareStatement("UPDATE kriteria_spk SET kode_kriteria = ? WHERE kode_kriteria = ?")) {
                            u2.setString(1, newCode);
                            u2.setString(2, oldCode);
                            u2.executeUpdate();
                        }
                    }
                    st.execute("SET FOREIGN_KEY_CHECKS = 1");
                    conn.commit();
                } catch (SQLException e) {
                    conn.rollback();
                } finally {
                    conn.setAutoCommit(true);
                }
            }
            kriteriaNormalized = true;
        } catch (SQLException ignored) {
        }
    }

    public List<KriteriaSpkModel> findAllKriteria() throws SQLException {
        normalizeKriteriaCodesIfNeeded();
        List<KriteriaSpkModel> list = new ArrayList<>();
        Map<String, KriteriaSpkModel> byKode = new LinkedHashMap<>();
        String sql = "SELECT kode_kriteria, nama_kriteria, jenis_kriteria, bobot_persen, keterangan "
                + "FROM kriteria_spk ORDER BY kode_kriteria ASC";
        String sqlSkala = "SELECT id_skala, kode_kriteria, skor, deskripsi_skor "
                + "FROM detail_skala_kriteria ORDER BY kode_kriteria ASC, skor ASC";
        String sqlStandar = "SELECT kode_kriteria, tipe_area, nilai_standar "
                + "FROM standar_area_kriteria ORDER BY kode_kriteria ASC, id_standar ASC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KriteriaSpkModel m = new KriteriaSpkModel();
                    m.setKodeKriteria(rs.getString("kode_kriteria"));
                    m.setNamaKriteria(rs.getString("nama_kriteria"));
                    m.setJenisKriteria(rs.getString("jenis_kriteria"));
                    m.setBobotPersen(rs.getDouble("bobot_persen"));
                    m.setKeterangan(rs.getString("keterangan"));
                    list.add(m);
                    byKode.put(m.getKodeKriteria(), m);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlSkala);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString("kode_kriteria");
                    KriteriaSpkModel parent = byKode.get(kode);
                    if (parent != null) {
                        DetailSkalaKriteriaModel d = new DetailSkalaKriteriaModel();
                        d.setIdSkala(rs.getInt("id_skala"));
                        d.setKodeKriteria(kode);
                        d.setSkor(rs.getInt("skor"));
                        d.setDeskripsiSkor(rs.getString("deskripsi_skor"));
                        parent.getDetailSkala().add(d);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlStandar);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KriteriaSpkModel parent = byKode.get(rs.getString("kode_kriteria"));
                    if (parent != null) {
                        parent.getStandarArea().put(rs.getString("tipe_area"), rs.getInt("nilai_standar"));
                    }
                }
            }
        }
        return list;
    }

    public Map<String, Integer> findStandarAreaByKodeKriteria(String kodeKriteria) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT tipe_area, nilai_standar FROM standar_area_kriteria WHERE kode_kriteria = ? ORDER BY id_standar ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeKriteria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("tipe_area"), rs.getInt("nilai_standar"));
                }
            }
        }
        return map;
    }

    public List<DetailSkalaKriteriaModel> findSkalaByKodeKriteria(String kodeKriteria) throws SQLException {
        List<DetailSkalaKriteriaModel> list = new ArrayList<>();
        String sql = "SELECT id_skala, kode_kriteria, skor, deskripsi_skor "
                + "FROM detail_skala_kriteria WHERE kode_kriteria = ? ORDER BY skor ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeKriteria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailSkalaKriteriaModel d = new DetailSkalaKriteriaModel();
                    d.setIdSkala(rs.getInt("id_skala"));
                    d.setKodeKriteria(rs.getString("kode_kriteria"));
                    d.setSkor(rs.getInt("skor"));
                    d.setDeskripsiSkor(rs.getString("deskripsi_skor"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public Map<String, Map<Integer, String>> findAllSkalaKriteriaMap() throws SQLException {
        Map<String, Map<Integer, String>> map = new HashMap<>();
        String sql = "SELECT kode_kriteria, skor, deskripsi_skor "
                + "FROM detail_skala_kriteria ORDER BY kode_kriteria ASC, skor ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kode = rs.getString("kode_kriteria");
                int skor = rs.getInt("skor");
                String desc = rs.getString("deskripsi_skor");
                map.computeIfAbsent(kode, k -> new LinkedHashMap<>()).put(skor, desc);
            }
        }
        return map;
    }

    public void saveKriteria(KriteriaSpkModel m, List<DetailSkalaKriteriaModel> skalaList, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.KRITERIA_UPDATE : Permission.KRITERIA_CREATE);
        if (m == null || m.getKodeKriteria() == null || m.getKodeKriteria().isBlank()) {
            throw new SQLException("Kode kriteria wajib diisi.");
        }
        if (m.getNamaKriteria() == null || m.getNamaKriteria().isBlank()) {
            throw new SQLException("Nama kriteria wajib diisi.");
        }
        if (!"Benefit".equalsIgnoreCase(m.getJenisKriteria()) && !"Cost".equalsIgnoreCase(m.getJenisKriteria())) {
            throw new SQLException("Jenis kriteria harus Benefit atau Cost.");
        }
        if (skalaList == null || skalaList.size() != 5) {
            throw new SQLException("Konfigurasi skala penilaian harus mencakup tepat 5 skor (1 sampai 5).");
        }
        Set<Integer> seenScores = new HashSet<>();
        for (DetailSkalaKriteriaModel d : skalaList) {
            if (d.getSkor() < 1 || d.getSkor() > 5) {
                throw new SQLException("Nilai skor tidak valid: " + d.getSkor() + ". Skor harus antara 1 sampai 5.");
            }
            if (!seenScores.add(d.getSkor())) {
                throw new SQLException("Skor " + d.getSkor() + " terduplikasi untuk kriteria " + m.getKodeKriteria() + ".");
            }
            if (d.getDeskripsiSkor() == null || d.getDeskripsiSkor().isBlank()) {
                throw new SQLException("Deskripsi untuk Skor " + d.getSkor() + " wajib diisi.");
            }
        }

        Map<String, Integer> standarAreaToSave = new LinkedHashMap<>();
        for (String area : TIPE_AREA_STANDAR) {
            Integer val = m.getStandarArea() != null ? m.getStandarArea().get(area) : null;
            int skorStandar = val != null ? val : 4;
            if (skorStandar < 1 || skorStandar > 5) {
                throw new SQLException("Standar area untuk " + area + " harus antara 1 sampai 5.");
            }
            standarAreaToSave.put(area, skorStandar);
        }

        String sqlKriteria = isUpdate
                ? "UPDATE kriteria_spk SET nama_kriteria=?, jenis_kriteria=?, bobot_persen=?, keterangan=? WHERE kode_kriteria=?"
                : "INSERT INTO kriteria_spk (kode_kriteria, nama_kriteria, jenis_kriteria, bobot_persen, keterangan) VALUES (?, ?, ?, ?, ?)";
        String sqlCheckDuplicate = "SELECT COUNT(*) FROM kriteria_spk WHERE kode_kriteria = ?";
        String sqlDeleteSkala = "DELETE FROM detail_skala_kriteria WHERE kode_kriteria = ?";
        String sqlInsertSkala = "INSERT INTO detail_skala_kriteria (kode_kriteria, skor, deskripsi_skor) VALUES (?, ?, ?)";
        String sqlUpsertStandar = "INSERT INTO standar_area_kriteria (kode_kriteria, tipe_area, nilai_standar) "
                + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE nilai_standar = VALUES(nilai_standar)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!isUpdate) {
                    try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckDuplicate)) {
                        psCheck.setString(1, m.getKodeKriteria());
                        try (ResultSet rs = psCheck.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                throw new SQLException("Kode kriteria " + m.getKodeKriteria() + " sudah terdaftar.");
                            }
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlKriteria)) {
                    if (isUpdate) {
                        ps.setString(1, m.getNamaKriteria());
                        ps.setString(2, m.getJenisKriteria());
                        ps.setDouble(3, m.getBobotPersen());
                        ps.setString(4, m.getKeterangan());
                        ps.setString(5, m.getKodeKriteria());
                    } else {
                        ps.setString(1, m.getKodeKriteria());
                        ps.setString(2, m.getNamaKriteria());
                        ps.setString(3, m.getJenisKriteria());
                        ps.setDouble(4, m.getBobotPersen());
                        ps.setString(5, m.getKeterangan());
                    }
                    int affected = ps.executeUpdate();
                    if (affected == 0) {
                        throw new SQLException("Gagal menyimpan kriteria SPK " + m.getKodeKriteria() + ".");
                    }
                }

                if (isUpdate) {
                    try (PreparedStatement psDel = conn.prepareStatement(sqlDeleteSkala)) {
                        psDel.setString(1, m.getKodeKriteria());
                        psDel.executeUpdate();
                    }
                }

                try (PreparedStatement psSkala = conn.prepareStatement(sqlInsertSkala)) {
                    for (DetailSkalaKriteriaModel d : skalaList) {
                        psSkala.setString(1, m.getKodeKriteria());
                        psSkala.setInt(2, d.getSkor());
                        psSkala.setString(3, d.getDeskripsiSkor().trim());
                        psSkala.addBatch();
                    }
                    int[] batchRes = psSkala.executeBatch();
                    for (int r : batchRes) {
                        if (r == java.sql.Statement.EXECUTE_FAILED) {
                            throw new SQLException("Gagal menyimpan salah satu detail skala penilaian.");
                        }
                    }
                }

                try (PreparedStatement psStandar = conn.prepareStatement(sqlUpsertStandar)) {
                    for (Map.Entry<String, Integer> entry : standarAreaToSave.entrySet()) {
                        psStandar.setString(1, m.getKodeKriteria());
                        psStandar.setString(2, entry.getKey());
                        psStandar.setInt(3, entry.getValue());
                        psStandar.addBatch();
                    }
                    int[] batchStandar = psStandar.executeBatch();
                    for (int r : batchStandar) {
                        if (r == java.sql.Statement.EXECUTE_FAILED) {
                            throw new SQLException("Gagal menyimpan standar tipe area kriteria.");
                        }
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteKriteria(String kodeKriteria) throws SQLException {
        AuthorizationService.requirePermission(Permission.KRITERIA_DELETE);
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT COUNT(*) FROM penilaian_security WHERE kode_kriteria = ?")) {
                psCheck.setString(1, kodeKriteria);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Kriteria " + kodeKriteria + " tidak dapat dihapus karena masih digunakan pada "
                                + rs.getInt(1) + " data penilaian kompetensi.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kriteria_spk WHERE kode_kriteria = ?")) {
                ps.setString(1, kodeKriteria);
                ps.executeUpdate();
            }
        }
    }

    public Map<String, Integer> findPenilaianByNik(String nik) throws SQLException {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String sql = "SELECT kode_kriteria, skor_nilai FROM penilaian_security WHERE nik = ? ORDER BY id_penilaian ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    scores.put(rs.getString("kode_kriteria"), rs.getInt("skor_nilai"));
                }
            }
        }
        return scores;
    }

    /**
     * Mengambil data sertifikasi terbaru dan persentase kehadiran bulan ini untuk Detail Security.
     * Return: [jenisSertifikat, tanggalBerlaku (LocalDate), hadirCount (Integer), totalAbsensi (Integer)]
     */
    public Object[] findSecurityDetailExtras(String nik) throws SQLException {
        String jenisSert = null;
        java.time.LocalDate tglBerlaku = null;
        int hadir = 0;
        int totalAbs = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlSert = "SELECT jenis_sertifikasi, tanggal_berlaku FROM sertifikasi WHERE nik = ? ORDER BY tanggal_berlaku DESC LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sqlSert)) {
                ps.setString(1, nik);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        jenisSert = rs.getString("jenis_sertifikasi");
                        Date tb = rs.getDate("tanggal_berlaku");
                        tglBerlaku = tb != null ? tb.toLocalDate() : null;
                    }
                }
            }

            String sqlAbs = "SELECT COUNT(*) AS total, SUM(CASE WHEN status_kehadiran = 'Hadir' THEN 1 ELSE 0 END) AS hadir "
                    + "FROM absensi WHERE nik = ? AND MONTH(tanggal) = MONTH(CURDATE()) AND YEAR(tanggal) = YEAR(CURDATE())";
            try (PreparedStatement ps = conn.prepareStatement(sqlAbs)) {
                ps.setString(1, nik);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalAbs = rs.getInt("total");
                        hadir = rs.getInt("hadir");
                    }
                }
            }
        }
        return new Object[]{jenisSert, tglBerlaku, hadir, totalAbs};
    }

    /**
     * Mengambil jumlah kontrak aktif dan daftar lokasi & kontrak terkait untuk Detail Client.
     * Return: [kontrakAktifCount (Integer), List<String[]> rows (namaLokasi, nomorKontrak, jumlahPersonel)]
     */
    public Object[] findClientDetailExtras(String kodeClient) throws SQLException {
        int kontrakAktif = 0;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlCnt = "SELECT COUNT(*) FROM kontrak WHERE kode_client = ? AND status = 'Aktif'";
            try (PreparedStatement ps = conn.prepareStatement(sqlCnt)) {
                ps.setString(1, kodeClient);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) kontrakAktif = rs.getInt(1);
                }
            }

            String sqlRows = "SELECT l.nama_lokasi, "
                    + "COALESCE((SELECT k.nomor_kontrak FROM kontrak k WHERE k.kode_client = l.kode_client AND k.status = 'Aktif' ORDER BY k.tanggal_mulai DESC LIMIT 1), '-') AS no_kontrak, "
                    + "(SELECT COUNT(*) FROM penempatan p WHERE p.kode_lokasi = l.kode_lokasi AND p.status = 'Aktif') AS jml_personel "
                    + "FROM lokasi l WHERE l.kode_client = ? ORDER BY l.nama_lokasi ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlRows)) {
                ps.setString(1, kodeClient);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new String[]{
                                rs.getString("nama_lokasi"),
                                rs.getString("no_kontrak"),
                                String.valueOf(rs.getInt("jml_personel"))
                        });
                    }
                }
            }
        }
        return new Object[]{kontrakAktif, rows};
    }

    public void savePenilaianBatch(String nik, Map<String, Integer> scores, java.time.LocalDate tanggal, String penilai) throws SQLException {
        AuthorizationService.requirePermission(Permission.SECURITY_UPDATE);
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM penilaian_security WHERE nik = ?")) {
                    del.setString(1, nik);
                    del.executeUpdate();
                }
                String insSql = "INSERT INTO penilaian_security (nik, kode_kriteria, skor_nilai, tanggal_penilaian, dinilai_oleh) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ins = conn.prepareStatement(insSql)) {
                    for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                        ins.setString(1, nik);
                        ins.setString(2, entry.getKey());
                        ins.setInt(3, entry.getValue());
                        ins.setDate(4, Date.valueOf(tanggal != null ? tanggal : java.time.LocalDate.now()));
                        ins.setString(5, penilai);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<String> getEnumValues(String tableName, String columnName) {
        List<String> values = new ArrayList<>();
        String sql = "SELECT COLUMN_TYPE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String colType = rs.getString(1);
                    if (colType != null && colType.startsWith("enum(")) {
                        String inner = colType.substring(5, colType.length() - 1);
                        for (String part : inner.split(",")) {
                            String cleaned = part.trim();
                            if (cleaned.startsWith("'") && cleaned.endsWith("'")) {
                                cleaned = cleaned.substring(1, cleaned.length() - 1);
                            }
                            if (!cleaned.isEmpty()) {
                                values.add(cleaned);
                            }
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return values;
    }

    private String generateNextPrefixedCode(String table, String column, String prefix, int digits) throws SQLException {
        int maxNum = 0;
        String sql = "SELECT `" + column + "` FROM `" + table + "` WHERE `" + column + "` REGEXP ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "^" + prefix + "[0-9]+$");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString(1);
                    if (kode != null && kode.length() > prefix.length()) {
                        try {
                            int n = Integer.parseInt(kode.substring(prefix.length()));
                            if (n > maxNum) maxNum = n;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }
        return prefix + String.format("%0" + digits + "d", maxNum + 1);
    }

    public String generateNextKodeClient() throws SQLException {
        return generateNextPrefixedCode("client", "kode_client", "CL-", 3);
    }

    public String generateNextKodeLokasi() throws SQLException {
        return generateNextPrefixedCode("lokasi", "kode_lokasi", "LOK-", 3);
    }

    public String generateNextKodeJabatan() throws SQLException {
        return generateNextPrefixedCode("jabatan", "kode_jabatan", "JBT-", 2);
    }

    public String generateNextKodeShift() throws SQLException {
        return generateNextPrefixedCode("shift", "kode_shift", "SHF-", 2);
    }

    public String generateNextKodeKriteria() throws SQLException {
        return generateNextPrefixedCode("kriteria_spk", "kode_kriteria", "C", 2);
    }
}
