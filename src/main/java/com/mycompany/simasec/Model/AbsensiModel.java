package com.mycompany.simasec.Model;

import java.time.LocalDate;
import java.time.LocalTime;

public class AbsensiModel {
    private int idAbsensi;
    private LocalDate tanggal;
    private String nik;
    private String namaSecurity;
    private String kodeLokasi;
    private String namaLokasi;
    private String kodeClient;
    private String namaClient;
    private String namaJabatan;
    private String kodeShift;
    private String namaShift;
    private LocalTime jamMasuk;
    private LocalTime jamPulang;
    private String statusKehadiran;
    private String keterangan;

    public AbsensiModel() {
    }

    public int getIdAbsensi() { return idAbsensi; }
    public void setIdAbsensi(int idAbsensi) { this.idAbsensi = idAbsensi; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getKodeLokasi() { return kodeLokasi; }
    public void setKodeLokasi(String kodeLokasi) { this.kodeLokasi = kodeLokasi; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getKodeClient() { return kodeClient; }
    public void setKodeClient(String kodeClient) { this.kodeClient = kodeClient; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getKodeShift() { return kodeShift; }
    public void setKodeShift(String kodeShift) { this.kodeShift = kodeShift; }

    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }

    public LocalTime getJamMasuk() { return jamMasuk; }
    public void setJamMasuk(LocalTime jamMasuk) { this.jamMasuk = jamMasuk; }

    public LocalTime getJamPulang() { return jamPulang; }
    public void setJamPulang(LocalTime jamPulang) { this.jamPulang = jamPulang; }

    public String getStatusKehadiran() { return statusKehadiran; }
    public void setStatusKehadiran(String statusKehadiran) { this.statusKehadiran = statusKehadiran; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
