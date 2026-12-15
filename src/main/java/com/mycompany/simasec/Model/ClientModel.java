package com.mycompany.simasec.Model;

public class ClientModel {
    private String kodeClient;
    private String namaClient;
    private String alamat;
    private String namaPic;
    private String noTelepon;
    private String email;
    private String status;
    private int jumlahLokasi;
    private int jumlahSecurity;

    public ClientModel() {
    }

    public String getKodeClient() { return kodeClient; }
    public void setKodeClient(String kodeClient) { this.kodeClient = kodeClient; }

    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getNamaPic() { return namaPic; }
    public void setNamaPic(String namaPic) { this.namaPic = namaPic; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getJumlahLokasi() { return jumlahLokasi; }
    public void setJumlahLokasi(int jumlahLokasi) { this.jumlahLokasi = jumlahLokasi; }

    public int getJumlahSecurity() { return jumlahSecurity; }
    public void setJumlahSecurity(int jumlahSecurity) { this.jumlahSecurity = jumlahSecurity; }

    @Override
    public String toString() {
        return namaClient != null ? namaClient : kodeClient;
    }
}
