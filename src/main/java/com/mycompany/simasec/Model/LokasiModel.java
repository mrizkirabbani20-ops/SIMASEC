package com.mycompany.simasec.Model;

public class LokasiModel {
    private String kodeLokasi;
    private String namaLokasi;
    private String kodeClient;
    private String namaClient;
    private String namaPicSite;
    private String alamatLengkap;
    private String provinsi;
    private String kotaKabupaten;
    private String kodePos;
    private String noTeleponSite;
    private String status;
    private String tipeArea;

    public LokasiModel() {
    }

    public String getKodeLokasi() { return kodeLokasi; }
    public void setKodeLokasi(String kodeLokasi) { this.kodeLokasi = kodeLokasi; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getKodeClient() { return kodeClient; }
    public void setKodeClient(String kodeClient) { this.kodeClient = kodeClient; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public String getNamaPicSite() { return namaPicSite; }
    public void setNamaPicSite(String namaPicSite) { this.namaPicSite = namaPicSite; }

    public String getAlamatLengkap() { return alamatLengkap; }
    public void setAlamatLengkap(String alamatLengkap) { this.alamatLengkap = alamatLengkap; }

    public String getProvinsi() { return provinsi; }
    public void setProvinsi(String provinsi) { this.provinsi = provinsi; }

    public String getKotaKabupaten() { return kotaKabupaten; }
    public void setKotaKabupaten(String kotaKabupaten) { this.kotaKabupaten = kotaKabupaten; }

    public String getKodePos() { return kodePos; }
    public void setKodePos(String kodePos) { this.kodePos = kodePos; }

    public String getNoTeleponSite() { return noTeleponSite; }
    public void setNoTeleponSite(String noTeleponSite) { this.noTeleponSite = noTeleponSite; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTipeArea() { return tipeArea; }
    public void setTipeArea(String tipeArea) { this.tipeArea = tipeArea; }

    @Override
    public String toString() {
        return namaLokasi != null ? namaLokasi : kodeLokasi;
    }
}
