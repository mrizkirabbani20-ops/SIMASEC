package com.mycompany.simasec.Model;

import java.time.LocalDate;

public class SecurityModel {
    private String nik;
    private String namaLengkap;
    private String tempatLahir;
    private LocalDate tanggalLahir;
    private String jenisKelamin;
    private String noTelepon;
    private String alamat;
    private String fotoProfil;
    private String status;
    private String kodeJabatan;
    private String namaJabatan;
    private String lokasiPenempatan;
    private LocalDate tanggalBergabung;
    private boolean kompetensiLengkap;

    public SecurityModel() {
    }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getTempatLahir() { return tempatLahir; }
    public void setTempatLahir(String tempatLahir) { this.tempatLahir = tempatLahir; }

    public LocalDate getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(LocalDate tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String fotoProfil) { this.fotoProfil = fotoProfil; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKodeJabatan() { return kodeJabatan; }
    public void setKodeJabatan(String kodeJabatan) { this.kodeJabatan = kodeJabatan; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getLokasiPenempatan() { return lokasiPenempatan; }
    public void setLokasiPenempatan(String lokasiPenempatan) { this.lokasiPenempatan = lokasiPenempatan; }

    public LocalDate getTanggalBergabung() { return tanggalBergabung; }
    public void setTanggalBergabung(LocalDate tanggalBergabung) { this.tanggalBergabung = tanggalBergabung; }

    public boolean isKompetensiLengkap() { return kompetensiLengkap; }
    public void setKompetensiLengkap(boolean kompetensiLengkap) { this.kompetensiLengkap = kompetensiLengkap; }

    @Override
    public String toString() {
        return (nik != null ? nik : "") + " - " + (namaLengkap != null ? namaLengkap : "");
    }
}
