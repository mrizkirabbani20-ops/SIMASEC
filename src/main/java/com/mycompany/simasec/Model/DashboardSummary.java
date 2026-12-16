package com.mycompany.simasec.Model;

import java.util.ArrayList;
import java.util.List;

/**
 * Agregasi metrik dan aktivitas untuk halaman Dashboard SIMASEC.
 */
public class DashboardSummary {

    private int totalSecurity;
    private int securityAktif;
    private int securityBertugas;
    private int securityBebasTugas;
    private int securityIzin;
    private int securityNonAktif;

    private int totalClientAktif;
    private int totalLokasiAktif;
    private int penempatanAktif;

    private int hadirHariIni;
    private int terlambatHariIni;
    private int izinHariIni;
    private int alpaHariIni;

    private int rekapHadirBulan;
    private int rekapTerlambatBulan;
    private int rekapIzinBulan;
    private int rekapAlpaBulan;

    private int kontrakSegeraBerakhir;
    private int sertifikasiSegeraExpired;
    private int izinPending;

    private final List<ShiftJadwalCount> jadwalHariIni = new ArrayList<>();
    private final List<AktivitasRow> aktivitasTerbaru = new ArrayList<>();

    public int getTotalSecurity() { return totalSecurity; }
    public void setTotalSecurity(int totalSecurity) { this.totalSecurity = totalSecurity; }

    public int getSecurityAktif() { return securityAktif; }
    public void setSecurityAktif(int securityAktif) { this.securityAktif = securityAktif; }

    public int getSecurityBertugas() { return securityBertugas; }
    public void setSecurityBertugas(int securityBertugas) { this.securityBertugas = securityBertugas; }

    public int getSecurityBebasTugas() { return securityBebasTugas; }
    public void setSecurityBebasTugas(int securityBebasTugas) { this.securityBebasTugas = securityBebasTugas; }

    public int getSecurityIzin() { return securityIzin; }
    public void setSecurityIzin(int securityIzin) { this.securityIzin = securityIzin; }

    public int getSecurityNonAktif() { return securityNonAktif; }
    public void setSecurityNonAktif(int securityNonAktif) { this.securityNonAktif = securityNonAktif; }

    public int getTotalClientAktif() { return totalClientAktif; }
    public void setTotalClientAktif(int totalClientAktif) { this.totalClientAktif = totalClientAktif; }

    public int getTotalLokasiAktif() { return totalLokasiAktif; }
    public void setTotalLokasiAktif(int totalLokasiAktif) { this.totalLokasiAktif = totalLokasiAktif; }

    public int getPenempatanAktif() { return penempatanAktif; }
    public void setPenempatanAktif(int penempatanAktif) { this.penempatanAktif = penempatanAktif; }

    public int getHadirHariIni() { return hadirHariIni; }
    public void setHadirHariIni(int hadirHariIni) { this.hadirHariIni = hadirHariIni; }

    public int getTerlambatHariIni() { return terlambatHariIni; }
    public void setTerlambatHariIni(int terlambatHariIni) { this.terlambatHariIni = terlambatHariIni; }

    public int getIzinHariIni() { return izinHariIni; }
    public void setIzinHariIni(int izinHariIni) { this.izinHariIni = izinHariIni; }

    public int getAlpaHariIni() { return alpaHariIni; }
    public void setAlpaHariIni(int alpaHariIni) { this.alpaHariIni = alpaHariIni; }

    public int getTotalAbsensiHariIni() {
        return hadirHariIni + terlambatHariIni + izinHariIni + alpaHariIni;
    }

    public int getRekapHadirBulan() { return rekapHadirBulan; }
    public void setRekapHadirBulan(int rekapHadirBulan) { this.rekapHadirBulan = rekapHadirBulan; }

    public int getRekapTerlambatBulan() { return rekapTerlambatBulan; }
    public void setRekapTerlambatBulan(int rekapTerlambatBulan) { this.rekapTerlambatBulan = rekapTerlambatBulan; }

    public int getRekapIzinBulan() { return rekapIzinBulan; }
    public void setRekapIzinBulan(int rekapIzinBulan) { this.rekapIzinBulan = rekapIzinBulan; }

    public int getRekapAlpaBulan() { return rekapAlpaBulan; }
    public void setRekapAlpaBulan(int rekapAlpaBulan) { this.rekapAlpaBulan = rekapAlpaBulan; }

    public int getTotalRekapBulan() {
        return rekapHadirBulan + rekapTerlambatBulan + rekapIzinBulan + rekapAlpaBulan;
    }

    public int getKontrakSegeraBerakhir() { return kontrakSegeraBerakhir; }
    public void setKontrakSegeraBerakhir(int kontrakSegeraBerakhir) { this.kontrakSegeraBerakhir = kontrakSegeraBerakhir; }

    public int getSertifikasiSegeraExpired() { return sertifikasiSegeraExpired; }
    public void setSertifikasiSegeraExpired(int sertifikasiSegeraExpired) { this.sertifikasiSegeraExpired = sertifikasiSegeraExpired; }

    public int getIzinPending() { return izinPending; }
    public void setIzinPending(int izinPending) { this.izinPending = izinPending; }

    public List<ShiftJadwalCount> getJadwalHariIni() { return jadwalHariIni; }
    public List<AktivitasRow> getAktivitasTerbaru() { return aktivitasTerbaru; }

    public static class ShiftJadwalCount {
        private final String namaShift;
        private final String jamKerja;
        private final int jumlahPersonel;

        public ShiftJadwalCount(String namaShift, String jamKerja, int jumlahPersonel) {
            this.namaShift = namaShift;
            this.jamKerja = jamKerja;
            this.jumlahPersonel = jumlahPersonel;
        }

        public String getNamaShift() { return namaShift; }
        public String getJamKerja() { return jamKerja; }
        public int getJumlahPersonel() { return jumlahPersonel; }
    }

    public static class AktivitasRow {
        private final String waktu;
        private final String modul;
        private final String keterangan;
        private final String status;

        public AktivitasRow(String waktu, String modul, String keterangan, String status) {
            this.waktu = waktu;
            this.modul = modul;
            this.keterangan = keterangan;
            this.status = status;
        }

        public String getWaktu() { return waktu; }
        public String getModul() { return modul; }
        public String getKeterangan() { return keterangan; }
        public String getStatus() { return status; }
    }
}
