package com.mycompany.simasec.Model;

import java.time.LocalDate;

public class PenempatanModel {
    private String kodePenempatan;
    private String kodeClient;
    private String namaClient;
    private String nik;
    private String namaSecurity;
    private String kodeJabatan;
    private String namaJabatan;
    private String kodeLokasi;
    private String namaLokasi;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private String status;
    private String keterangan;

    public PenempatanModel() {
    }

    public String getKodePenempatan() { return kodePenempatan; }
    public void setKodePenempatan(String kodePenempatan) { this.kodePenempatan = kodePenempatan; }

    public String getKodeClient() { return kodeClient; }
    public void setKodeClient(String kodeClient) { this.kodeClient = kodeClient; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getKodeJabatan() { return kodeJabatan; }
    public void setKodeJabatan(String kodeJabatan) { this.kodeJabatan = kodeJabatan; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getKodeLokasi() { return kodeLokasi; }
    public void setKodeLokasi(String kodeLokasi) { this.kodeLokasi = kodeLokasi; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDate tanggalMulai) { this.tanggalMulai = tanggalMulai; }

    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDate tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
