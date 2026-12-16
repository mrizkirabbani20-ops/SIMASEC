package com.mycompany.simasec.Model;

import java.time.LocalDate;

public class PengajuanIzinModel {
    private String nomorPengajuan;
    private String nik;
    private String namaSecurity;
    private String namaJabatan;
    private String namaLokasi;
    private String jenisPengajuan;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private int lamaIzin;
    private String alasan;
    private String filePengajuan;
    private String statusPengajuan; // Pending (displayed as Diproses), Disetujui, Ditolak

    public PengajuanIzinModel() {
    }

    public String getNomorPengajuan() { return nomorPengajuan; }
    public void setNomorPengajuan(String nomorPengajuan) { this.nomorPengajuan = nomorPengajuan; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getNamaLokasi() { return namaLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }

    public String getJenisPengajuan() { return jenisPengajuan; }
    public void setJenisPengajuan(String jenisPengajuan) { this.jenisPengajuan = jenisPengajuan; }

    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDate tanggalMulai) { this.tanggalMulai = tanggalMulai; }

    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDate tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }

    public int getLamaIzin() { return lamaIzin; }
    public void setLamaIzin(int lamaIzin) { this.lamaIzin = lamaIzin; }

    public String getAlasan() { return alasan; }
    public void setAlasan(String alasan) { this.alasan = alasan; }

    public String getFilePengajuan() { return filePengajuan; }
    public void setFilePengajuan(String filePengajuan) { this.filePengajuan = filePengajuan; }

    public String getStatusPengajuan() { return statusPengajuan; }
    public void setStatusPengajuan(String statusPengajuan) { this.statusPengajuan = statusPengajuan; }

    public String getDisplayStatus() {
        if ("Pending".equalsIgnoreCase(statusPengajuan)) {
            return "Diproses";
        }
        return statusPengajuan != null ? statusPengajuan : "-";
    }
}
