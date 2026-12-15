package com.mycompany.simasec.Model;

public class RekomendasiSpkModel {
    private int peringkat;
    private String nik;
    private String namaSecurity;
    private String jabatan;
    private String statusPenempatan; // Bertugas / Bebas Tugas
    private double skorAkhir;
    private int kriteriaMemenuhi;
    private int totalKriteria;
    private String ringkasanKriteria;

    public RekomendasiSpkModel() {
    }

    public int getPeringkat() { return peringkat; }
    public void setPeringkat(int peringkat) { this.peringkat = peringkat; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaSecurity() { return namaSecurity; }
    public void setNamaSecurity(String namaSecurity) { this.namaSecurity = namaSecurity; }

    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }

    public String getStatusPenempatan() { return statusPenempatan; }
    public void setStatusPenempatan(String statusPenempatan) { this.statusPenempatan = statusPenempatan; }

    public double getSkorAkhir() { return skorAkhir; }
    public void setSkorAkhir(double skorAkhir) { this.skorAkhir = skorAkhir; }

    public int getKriteriaMemenuhi() { return kriteriaMemenuhi; }
    public void setKriteriaMemenuhi(int kriteriaMemenuhi) { this.kriteriaMemenuhi = kriteriaMemenuhi; }

    public int getTotalKriteria() { return totalKriteria; }
    public void setTotalKriteria(int totalKriteria) { this.totalKriteria = totalKriteria; }

    public String getRingkasanKriteria() { return ringkasanKriteria; }
    public void setRingkasanKriteria(String ringkasanKriteria) { this.ringkasanKriteria = ringkasanKriteria; }
}
