package com.mycompany.simasec.Model;

public class SystemSettingModel {
    private String companyName = "PT. SIMASEC GUARD NUSANTARA";
    private String companyAddress = "Jl. Jend. Sudirman Kav. 52, Kebayoran Baru, Jakarta Selatan 12190";
    private String companyPhone = "(021) 555-1234";
    private String companyEmail = "operasional@simasec.id";
    private String companyLogoPath;
    private String reportCity = "Jakarta Selatan";
    private String signerName = "Rahmat Hidayat";
    private String signerTitle = "Direktur Operasional";
    private int toleransiTerlambatMenit = 15;
    private int peringatanKontrakHari = 30;
    private int peringatanSertifikasiHari = 30;
    private int ambangSkorSpk = 75;
    private int durasiDefaultKontrakBulan = 12;
    private int maxLamaIzinHari = 7;
    private int minPasswordLength = 8;
    private boolean requirePasswordAlphanumeric = true;
    private int maxLoginAttempts = 5;
    private int lockoutMinutes = 15;
    private boolean recoveryKeyConfigured = false;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyAddress() { return companyAddress; }
    public void setCompanyAddress(String companyAddress) { this.companyAddress = companyAddress; }

    public String getCompanyPhone() { return companyPhone; }
    public void setCompanyPhone(String companyPhone) { this.companyPhone = companyPhone; }

    public String getCompanyEmail() { return companyEmail; }
    public void setCompanyEmail(String companyEmail) { this.companyEmail = companyEmail; }

    public String getCompanyLogoPath() { return companyLogoPath; }
    public void setCompanyLogoPath(String companyLogoPath) { this.companyLogoPath = companyLogoPath; }

    public String getReportCity() { return reportCity; }
    public void setReportCity(String reportCity) { this.reportCity = reportCity; }

    public String getSignerName() { return signerName; }
    public void setSignerName(String signerName) { this.signerName = signerName; }

    public String getSignerTitle() { return signerTitle; }
    public void setSignerTitle(String signerTitle) { this.signerTitle = signerTitle; }

    public int getToleransiTerlambatMenit() { return toleransiTerlambatMenit; }
    public void setToleransiTerlambatMenit(int toleransiTerlambatMenit) { this.toleransiTerlambatMenit = toleransiTerlambatMenit; }

    public int getPeringatanKontrakHari() { return peringatanKontrakHari; }
    public void setPeringatanKontrakHari(int peringatanKontrakHari) { this.peringatanKontrakHari = peringatanKontrakHari; }

    public int getPeringatanSertifikasiHari() { return peringatanSertifikasiHari; }
    public void setPeringatanSertifikasiHari(int peringatanSertifikasiHari) { this.peringatanSertifikasiHari = peringatanSertifikasiHari; }

    public int getMinPasswordLength() { return minPasswordLength; }
    public void setMinPasswordLength(int minPasswordLength) { this.minPasswordLength = minPasswordLength; }

    public int getAmbangSkorSpk() { return ambangSkorSpk; }
    public void setAmbangSkorSpk(int ambangSkorSpk) { this.ambangSkorSpk = ambangSkorSpk; }

    public int getDurasiDefaultKontrakBulan() { return durasiDefaultKontrakBulan; }
    public void setDurasiDefaultKontrakBulan(int durasiDefaultKontrakBulan) { this.durasiDefaultKontrakBulan = durasiDefaultKontrakBulan; }

    public int getMaxLamaIzinHari() { return maxLamaIzinHari; }
    public void setMaxLamaIzinHari(int maxLamaIzinHari) { this.maxLamaIzinHari = maxLamaIzinHari; }

    public boolean isRequirePasswordAlphanumeric() { return requirePasswordAlphanumeric; }
    public void setRequirePasswordAlphanumeric(boolean requirePasswordAlphanumeric) { this.requirePasswordAlphanumeric = requirePasswordAlphanumeric; }

    public int getMaxLoginAttempts() { return maxLoginAttempts; }
    public void setMaxLoginAttempts(int maxLoginAttempts) { this.maxLoginAttempts = maxLoginAttempts; }

    public int getLockoutMinutes() { return lockoutMinutes; }
    public void setLockoutMinutes(int lockoutMinutes) { this.lockoutMinutes = lockoutMinutes; }

    public boolean isRecoveryKeyConfigured() { return recoveryKeyConfigured; }
    public void setRecoveryKeyConfigured(boolean recoveryKeyConfigured) { this.recoveryKeyConfigured = recoveryKeyConfigured; }
}
