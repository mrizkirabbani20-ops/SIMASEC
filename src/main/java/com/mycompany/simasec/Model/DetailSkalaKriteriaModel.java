package com.mycompany.simasec.Model;

public class DetailSkalaKriteriaModel {
    private int idSkala;
    private String kodeKriteria;
    private int skor;
    private String deskripsiSkor;

    public DetailSkalaKriteriaModel() {
    }

    public DetailSkalaKriteriaModel(String kodeKriteria, int skor, String deskripsiSkor) {
        this.kodeKriteria = kodeKriteria;
        this.skor = skor;
        this.deskripsiSkor = deskripsiSkor;
    }

    public int getIdSkala() { return idSkala; }
    public void setIdSkala(int idSkala) { this.idSkala = idSkala; }

    public String getKodeKriteria() { return kodeKriteria; }
    public void setKodeKriteria(String kodeKriteria) { this.kodeKriteria = kodeKriteria; }

    public int getSkor() { return skor; }
    public void setSkor(int skor) { this.skor = skor; }

    public String getDeskripsiSkor() { return deskripsiSkor; }
    public void setDeskripsiSkor(String deskripsiSkor) { this.deskripsiSkor = deskripsiSkor; }
}
