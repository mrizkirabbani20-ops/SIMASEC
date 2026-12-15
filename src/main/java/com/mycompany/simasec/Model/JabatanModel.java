package com.mycompany.simasec.Model;

public class JabatanModel {
    private String kodeJabatan;
    private String namaJabatan;
    private String levelJabatan;
    private String status;
    private String keterangan;
    private String deskripsiTugas;
    private int jumlahSecurity;

    public JabatanModel() {
    }

    public String getKodeJabatan() { return kodeJabatan; }
    public void setKodeJabatan(String kodeJabatan) { this.kodeJabatan = kodeJabatan; }

    public String getNamaJabatan() { return namaJabatan; }
    public void setNamaJabatan(String namaJabatan) { this.namaJabatan = namaJabatan; }

    public String getLevelJabatan() { return levelJabatan; }
    public void setLevelJabatan(String levelJabatan) { this.levelJabatan = levelJabatan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getDeskripsiTugas() { return deskripsiTugas; }
    public void setDeskripsiTugas(String deskripsiTugas) { this.deskripsiTugas = deskripsiTugas; }

    public int getJumlahSecurity() { return jumlahSecurity; }
    public void setJumlahSecurity(int jumlahSecurity) { this.jumlahSecurity = jumlahSecurity; }

    @Override
    public String toString() {
        return namaJabatan != null ? namaJabatan : kodeJabatan;
    }
}
