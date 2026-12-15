package com.mycompany.simasec.Model;

import java.time.LocalDate;

public class JadwalModel {
    private int idJadwal;
    private String nik;
    private String namaSecurity;
    private String kodeLokasi;
    private String namaLokasi;
    private String namaClient;
    private LocalDate tanggal;
    private String kodeShift;
    private String namaShift;
    private String jamKerja;
    private String status;
    private String catatan;

    public JadwalModel() {
    }

    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getKodeLokasi() { return kodeLokasi; }
    public void setKodeLokasi(String kodeLokasi) { this.kodeLokasi = kodeLokasi; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getKodeShift() { return kodeShift; }
    public void setKodeShift(String kodeShift) { this.kodeShift = kodeShift; }

    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }

    public String getJamKerja() { return jamKerja; }
    public void setJamKerja(String jamKerja) { this.jamKerja = jamKerja; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}
