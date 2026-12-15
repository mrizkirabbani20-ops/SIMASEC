package com.mycompany.simasec.Model;

import com.mycompany.simasec.config.AppConfig;
import java.time.LocalDate;

public class KontrakModel {
    private int idKontrak;
    private String nik;
    private String namaSecurity;
    private String kodeClient;
    private String namaClient;
    private String nomorKontrak;
    private String jenisKontrak;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private int durasiBulan;
    private String status;
    private String keterangan;
    private String fileKontrak;
    private String namaJabatan;
    private String namaLokasi;

    public KontrakModel() {
    }

    public int getIdKontrak() { return idKontrak; }
    public void setIdKontrak(int idKontrak) { this.idKontrak = idKontrak; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getKodeClient() { return kodeClient; }
    public void setKodeClient(String kodeClient) { this.kodeClient = kodeClient; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public String getNomorKontrak() { return nomorKontrak; }
    public void setNomorKontrak(String nomorKontrak) { this.nomorKontrak = nomorKontrak; }

    public String getJenisKontrak() { return jenisKontrak; }
    public void setJenisKontrak(String jenisKontrak) { this.jenisKontrak = jenisKontrak; }

    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDate tanggalMulai) { this.tanggalMulai = tanggalMulai; }

    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDate tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }

    public int getDurasiBulan() { return durasiBulan; }
    public void setDurasiBulan(int durasiBulan) { this.durasiBulan = durasiBulan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getFileKontrak() { return fileKontrak; }
    public void setFileKontrak(String fileKontrak) { this.fileKontrak = fileKontrak; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getComputedStatus() {
        if ("Berakhir".equalsIgnoreCase(status)) {
            return "Berakhir";
        }
        if (tanggalSelesai == null) {
            return "Aktif";
        }
        LocalDate today = LocalDate.now();
        if (tanggalSelesai.isBefore(today)) {
            return "Berakhir";
        }
        if (!tanggalSelesai.isAfter(today.plusDays(AppConfig.KONTRAK_EXPIRING_DAYS))) {
            return "Segera Berakhir";
        }
        return "Aktif";
    }
}
