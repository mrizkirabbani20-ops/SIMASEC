package com.mycompany.simasec.Model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KriteriaSpkModel {
    private String kodeKriteria;
    private String namaKriteria;
    private String jenisKriteria;
    private double bobotPersen;
    private String keterangan;
    private List<DetailSkalaKriteriaModel> detailSkala = new ArrayList<>();
    private Map<String, Integer> standarArea = new LinkedHashMap<>();

    public KriteriaSpkModel() {
    }

    public String getKodeKriteria() { return kodeKriteria; }
    public void setKodeKriteria(String kodeKriteria) { this.kodeKriteria = kodeKriteria; }

    public String getNamaKriteria() { return namaKriteria; }
    public void setNamaKriteria(String namaKriteria) { this.namaKriteria = namaKriteria; }

    public String getJenisKriteria() { return jenisKriteria; }
    public void setJenisKriteria(String jenisKriteria) { this.jenisKriteria = jenisKriteria; }

    public double getBobotPersen() { return bobotPersen; }
    public void setBobotPersen(double bobotPersen) { this.bobotPersen = bobotPersen; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public List<DetailSkalaKriteriaModel> getDetailSkala() { return detailSkala; }
    public void setDetailSkala(List<DetailSkalaKriteriaModel> detailSkala) {
        this.detailSkala = detailSkala != null ? detailSkala : new ArrayList<>();
    }

    public String getDeskripsiSkor(int skor) {
        for (DetailSkalaKriteriaModel d : detailSkala) {
            if (d.getSkor() == skor) {
                return d.getDeskripsiSkor();
            }
        }
        return null;
    }

    public Map<String, Integer> getStandarArea() { return standarArea; }
    public void setStandarArea(Map<String, Integer> standarArea) {
        this.standarArea = standarArea != null ? standarArea : new LinkedHashMap<>();
    }

    public int getStandarForArea(String tipeArea) {
        Integer val = standarArea.get(tipeArea);
        return val != null ? val : 4;
    }

    @Override
    public String toString() {
        return kodeKriteria + " - " + namaKriteria;
    }
}
