package com.mycompany.simasec.Model;

import com.mycompany.simasec.config.AppConfig;
import java.time.LocalDate;

public class SertifikasiModel {
    private int idSertifikasi;
    private String nik;
    private String namaSecurity;
    private String jenisSertifikasi;
    private String nomorSertifikat;
    private LocalDate tanggalTerbit;
    private LocalDate tanggalBerlaku;
    private String instansiPenerbit;
    private String fileSertifikat;
    private String keterangan;
    private String namaJabatan;
    private String namaLokasi;

    public SertifikasiModel() {
    }

    public int getIdSertifikasi() { return idSertifikasi; }
    public void setIdSertifikasi(int idSertifikasi) { this.idSertifikasi = idSertifikasi; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getJenisSertifikasi() { return jenisSertifikasi; }
    public void setJenisSertifikasi(String jenisSertifikasi) { this.jenisSertifikasi = jenisSertifikasi; }

    public String getNomorSertifikat() { return nomorSertifikat; }
    public void setNomorSertifikat(String nomorSertifikat) { this.nomorSertifikat = nomorSertifikat; }

    public LocalDate getTanggalTerbit() { return tanggalTerbit; }
    public void setTanggalTerbit(LocalDate tanggalTerbit) { this.tanggalTerbit = tanggalTerbit; }

    public LocalDate getTanggalBerlaku() { return tanggalBerlaku; }
    public void setTanggalBerlaku(LocalDate tanggalBerlaku) { this.tanggalBerlaku = tanggalBerlaku; }

    public String getInstansiPenerbit() { return instansiPenerbit; }
    public void setInstansiPenerbit(String instansiPenerbit) { this.instansiPenerbit = instansiPenerbit; }

    public String getFileSertifikat() { return fileSertifikat; }
    public void setFileSertifikat(String fileSertifikat) { this.fileSertifikat = fileSertifikat; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getComputedStatus() {
        if (tanggalBerlaku == null) {
            return "Aktif";
        }
        LocalDate today = LocalDate.now();
        if (tanggalBerlaku.isBefore(today)) {
            return "Berakhir";
        }
        if (!tanggalBerlaku.isAfter(today.plusDays(AppConfig.SERTIFIKASI_EXPIRING_DAYS))) {
            return "Segera Berakhir";
        }
        return "Aktif";
    }
}
