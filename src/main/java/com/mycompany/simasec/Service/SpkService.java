package com.mycompany.simasec.Service;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Model.RekomendasiSpkModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Service SPK Metode Simple Additive Weighting (SAW).
 * Mempertahankan bobot kriteria, profil standar tipe area, normalisasi Benefit/Cost, dan ranking.
 */
public class SpkService {

    private final MasterDataRepository masterRepo = new MasterDataRepository();

    private static final Map<String, Map<String, Integer>> STANDAR_AREA = Map.of(
            "Perbankan", Map.of("C1", 4, "C2", 4, "C3", 4, "C4", 5, "C5", 4, "C6", 5, "C7", 4, "C8", 4, "C9", 4, "C10", 4),
            "Perkantoran / Mall", Map.of("C1", 4, "C2", 4, "C3", 4, "C4", 4, "C5", 4, "C6", 4, "C7", 4, "C8", 4, "C9", 3, "C10", 3),
            "Kawasan Industri", Map.of("C1", 5, "C2", 4, "C3", 4, "C4", 4, "C5", 5, "C6", 4, "C7", 4, "C8", 5, "C9", 4, "C10", 4),
            "Gudang", Map.of("C1", 4, "C2", 4, "C3", 3, "C4", 4, "C5", 5, "C6", 4, "C7", 3, "C8", 4, "C9", 3, "C10", 3),
            "Perumahan", Map.of("C1", 4, "C2", 3, "C3", 4, "C4", 4, "C5", 4, "C6", 4, "C7", 3, "C8", 4, "C9", 3, "C10", 3)
    );

    public List<RekomendasiSpkModel> hitungRekomendasiLokasi(String kodeLokasi, String tipeArea) throws SQLException {
        List<KriteriaSpkModel> kriteriaList = masterRepo.findAllKriteria();
        if (kriteriaList.isEmpty()) {
            return List.of();
        }

        String canonicalArea = resolveCanonicalArea(tipeArea);
        Map<String, Integer> profilArea = STANDAR_AREA.get(canonicalArea);

        // Ambil kandidat security aktif beserta jabatan & status bertugas
        Map<String, CandidateData> candidates = new LinkedHashMap<>();
        Set<String> bertugasSet = new HashSet<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlBertugas = "SELECT DISTINCT nik FROM penempatan WHERE status = 'Aktif'";
            try (PreparedStatement ps = conn.prepareStatement(sqlBertugas);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bertugasSet.add(rs.getString("nik"));
                }
            }

            String sqlSec = "SELECT s.nik, s.nama_lengkap, j.nama_jabatan "
                    + "FROM security s LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                    + "WHERE s.status = 'Aktif' ORDER BY s.nama_lengkap ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlSec);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CandidateData c = new CandidateData();
                    c.nik = rs.getString("nik");
                    c.nama = rs.getString("nama_lengkap");
                    c.jabatan = rs.getString("nama_jabatan");
                    c.bertugas = bertugasSet.contains(c.nik);
                    candidates.put(c.nik, c);
                }
            }

            String sqlScores = "SELECT nik, kode_kriteria, skor_nilai FROM penilaian_security";
            try (PreparedStatement ps = conn.prepareStatement(sqlScores);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CandidateData c = candidates.get(rs.getString("nik"));
                    if (c != null) {
                        c.scores.put(rs.getString("kode_kriteria"), rs.getInt("skor_nilai"));
                    }
                }
            }
        }

        // Filter kandidat yang memiliki nilai lengkap untuk semua kriteria
        List<CandidateData> validCandidates = new ArrayList<>();
        for (CandidateData c : candidates.values()) {
            boolean complete = true;
            for (KriteriaSpkModel k : kriteriaList) {
                if (!c.scores.containsKey(k.getKodeKriteria())) {
                    complete = false;
                    break;
                }
            }
            if (complete) {
                validCandidates.add(c);
            }
        }

        if (validCandidates.isEmpty()) {
            return List.of();
        }

        // Hitung max/min tiap kriteria & bobot efektif (bobot_persen * standarArea)
        Map<String, Double> maxMap = new HashMap<>();
        Map<String, Double> minMap = new HashMap<>();
        Map<String, Double> effectiveWeights = new HashMap<>();
        double totalEffectiveWeight = 0.0;

        for (KriteriaSpkModel k : kriteriaList) {
            String kode = k.getKodeKriteria();
            double maxVal = Double.NEGATIVE_INFINITY;
            double minVal = Double.POSITIVE_INFINITY;
            for (CandidateData c : validCandidates) {
                double val = c.scores.get(kode);
                if (val > maxVal) maxVal = val;
                if (val < minVal) minVal = val;
            }
            maxMap.put(kode, maxVal);
            minMap.put(kode, minVal);

            int standar = resolveStandarKriteria(k, canonicalArea, profilArea);
            double ew = k.getBobotPersen() * standar;
            effectiveWeights.put(kode, ew);
            totalEffectiveWeight += ew;
        }

        List<RekomendasiSpkModel> results = new ArrayList<>();
        for (CandidateData c : validCandidates) {
            double totalV = 0.0;
            int memenuhi = 0;
            for (KriteriaSpkModel k : kriteriaList) {
                String kode = k.getKodeKriteria();
                double x = c.scores.get(kode);
                double r;
                if ("Cost".equalsIgnoreCase(k.getJenisKriteria())) {
                    double min = minMap.get(kode);
                    r = (x > 0) ? (min / x) : 0.0;
                } else {
                    double max = maxMap.get(kode);
                    r = (max > 0) ? (x / max) : 0.0;
                }
                double w = totalEffectiveWeight > 0 ? (effectiveWeights.get(kode) / totalEffectiveWeight) : 0.0;
                totalV += w * r;

                int standar = resolveStandarKriteria(k, canonicalArea, profilArea);
                if (x >= standar) {
                    memenuhi++;
                }
            }

            RekomendasiSpkModel row = new RekomendasiSpkModel();
            row.setNik(c.nik);
            row.setNamaSecurity(c.nama);
            row.setJabatan(c.jabatan != null ? c.jabatan : "-");
            row.setStatusPenempatan(c.bertugas ? "Bertugas" : "Bebas Tugas");
            row.setSkorAkhir(totalV);
            row.setKriteriaMemenuhi(memenuhi);
            row.setTotalKriteria(kriteriaList.size());
            row.setRingkasanKriteria(memenuhi + " / " + kriteriaList.size() + " Kriteria");
            results.add(row);
        }

        results.sort(Comparator.comparingDouble(RekomendasiSpkModel::getSkorAkhir).reversed());
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setPeringkat(i + 1);
        }
        return results;
    }

    public double hitungSkorGlobalNik(String nik) throws SQLException {
        List<RekomendasiSpkModel> list = hitungRekomendasiLokasi(null, "Perkantoran / Mall");
        for (RekomendasiSpkModel r : list) {
            if (nik.equals(r.getNik())) {
                return r.getSkorAkhir();
            }
        }
        return 0.0;
    }

    private String normalizeStandarKode(String kode) {
        if (kode != null && kode.matches("^C0[1-9]$")) {
            return "C" + kode.substring(2);
        }
        return kode;
    }

    private int resolveStandarKriteria(KriteriaSpkModel k, String canonicalArea, Map<String, Integer> fallbackProfil) {
        if (k.getStandarArea() != null && k.getStandarArea().containsKey(canonicalArea)) {
            return k.getStandarArea().get(canonicalArea);
        }
        return fallbackProfil.getOrDefault(normalizeStandarKode(k.getKodeKriteria()), 4);
    }

    private String resolveCanonicalArea(String tipeArea) {
        if (tipeArea == null) {
            return "Perkantoran / Mall";
        }
        String trimmed = tipeArea.trim();
        for (String key : STANDAR_AREA.keySet()) {
            if (key.equalsIgnoreCase(trimmed)) {
                return key;
            }
        }
        String lower = trimmed.toLowerCase();
        if (lower.contains("bank")) return "Perbankan";
        if (lower.contains("industri")) return "Kawasan Industri";
        if (lower.contains("gudang") || lower.contains("logistik")) return "Gudang";
        if (lower.contains("rumah") || lower.contains("residen")) return "Perumahan";
        return "Perkantoran / Mall";
    }

    private static class CandidateData {
        String nik;
        String nama;
        String jabatan;
        boolean bertugas;
        Map<String, Integer> scores = new HashMap<>();
    }
}
