package com.mycompany.simasec.Model;

import java.time.LocalTime;

public class ShiftModel {
    private String kodeShift;
    private String namaShift;
    private LocalTime jamMasuk;
    private LocalTime jamPulang;
    private boolean melewatiHariBerikutnya;
    private String keterangan;
    private String status;

    public ShiftModel() {
    }

    public String getKodeShift() { return kodeShift; }
    public void setKodeShift(String kodeShift) { this.kodeShift = kodeShift; }

    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }

    public LocalTime getJamMasuk() { return jamMasuk; }
    public void setJamMasuk(LocalTime jamMasuk) { this.jamMasuk = jamMasuk; }

    public LocalTime getJamPulang() { return jamPulang; }
    public void setJamPulang(LocalTime jamPulang) { this.jamPulang = jamPulang; }

    public boolean isMelewatiHariBerikutnya() { return melewatiHariBerikutnya; }
    public void setMelewatiHariBerikutnya(boolean melewatiHariBerikutnya) { this.melewatiHariBerikutnya = melewatiHariBerikutnya; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJamKerjaFormatted() {
        if (jamMasuk == null || jamPulang == null) {
            return "-";
        }
        return String.format("%02d:%02d - %02d:%02d",
                jamMasuk.getHour(), jamMasuk.getMinute(),
                jamPulang.getHour(), jamPulang.getMinute());
    }

    @Override
    public String toString() {
        return namaShift != null ? namaShift : kodeShift;
    }
}
