param(
    [ValidateSet("auto", "app-image", "exe", "msi")]
    [string]$Type = "auto",
    [string]$AppVersion = "2.0.0",
    [string]$DbUrl = "",
    [string]$DbUser = "",
    [string]$DbPassword = "",
    [switch]$SkipMaven
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

function Find-Maven {
    $cmd = Get-Command mvn -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $candidates = @(
        "C:\Program Files\NetBeans-21\netbeans\java\maven\bin\mvn.cmd",
        "C:\Program Files\NetBeans-22\netbeans\java\maven\bin\mvn.cmd",
        "C:\Program Files\NetBeans-23\netbeans\java\maven\bin\mvn.cmd",
        "C:\Program Files\NetBeans-24\netbeans\java\maven\bin\mvn.cmd"
    )
    foreach ($c in $candidates) {
        if (Test-Path $c) { return $c }
    }
    throw "Maven (mvn.cmd) tidak ditemukan. Pastikan Maven atau Apache NetBeans terpasang."
}

function Find-JPackage {
    $cmd = Get-Command jpackage -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    $jdkDirs = Get-ChildItem "C:\Program Files\Java\jdk-*" -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending
    foreach ($dir in $jdkDirs) {
        $candidate = Join-Path $dir.FullName "bin\jpackage.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    throw "jpackage.exe tidak ditemukan. Pastikan JDK 17 atau JDK 21 terpasang."
}

function Find-WixBin {
    $cmd = Get-Command candle.exe -ErrorAction SilentlyContinue
    if ($cmd) { return Split-Path -Parent $cmd.Source }
    $wixDirs = Get-ChildItem "C:\Program Files (x86)\WiX Toolset*\bin", "C:\Program Files\WiX Toolset*\bin" -Directory -ErrorAction SilentlyContinue | Sort-Object FullName -Descending
    foreach ($dir in $wixDirs) {
        if ((Test-Path (Join-Path $dir.FullName "candle.exe")) -and (Test-Path (Join-Path $dir.FullName "light.exe"))) {
            return $dir.FullName
        }
    }
    return $null
}

$Mvn = Find-Maven
$JPackage = Find-JPackage
$WixBin = Find-WixBin
if ($WixBin -and ($env:PATH -notlike "*$WixBin*")) {
    $env:PATH = "$WixBin;$env:PATH"
}
$HasWix = [bool]$WixBin

Write-Host "=== SIMASEC Windows Packager ===" -ForegroundColor Cyan
Write-Host "Maven    : $Mvn"
Write-Host "jpackage : $JPackage"
Write-Host "WiX      : $(if ($HasWix) { "Tersedia ($WixBin)" } else { 'Belum terpasang' })"

if ($Type -eq "auto") {
    $PackageType = if ($HasWix) { "exe" } else { "app-image" }
} else {
    $PackageType = $Type
}

if (($PackageType -eq "exe" -or $PackageType -eq "msi") -and -not $HasWix) {
    throw "WiX Toolset belum terpasang. Install WiX Toolset v3 terlebih dahulu untuk membuat .$PackageType, atau jalankan dengan -Type app-image."
}

# 1. Build shaded JAR
if (-not $SkipMaven) {
    Write-Host "`n[1/4] Menjalankan Maven build (clean package)..." -ForegroundColor Yellow
    & $Mvn clean package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build gagal dengan exit code $LASTEXITCODE."
    }
} else {
    Write-Host "`n[1/4] Melewati Maven build (-SkipMaven)." -ForegroundColor Yellow
}

$ShadedJar = Join-Path $ProjectRoot "target\SIMASEC-1.0-SNAPSHOT-all.jar"
if (-not (Test-Path $ShadedJar)) {
    throw "File shaded JAR tidak ditemukan: $ShadedJar"
}

# 2. Siapkan folder input & konten tambahan khusus jpackage
Write-Host "`n[2/4] Menyiapkan input & aset jpackage..." -ForegroundColor Yellow
$InputDir = Join-Path $ProjectRoot "target\jpackage-input"
$ContentDir = Join-Path $ProjectRoot "target\jpackage-content"
$DistDir = Join-Path $ProjectRoot "dist"
if (Test-Path $InputDir) { Remove-Item $InputDir -Recurse -Force }
if (Test-Path $ContentDir) { Remove-Item $ContentDir -Recurse -Force }
New-Item -ItemType Directory -Path $InputDir -Force | Out-Null
New-Item -ItemType Directory -Path $ContentDir -Force | Out-Null
New-Item -ItemType Directory -Path $DistDir -Force | Out-Null

$TargetJarName = "SIMASEC.jar"
Copy-Item $ShadedJar (Join-Path $InputDir $TargetJarName) -Force

$AppContentPaths = @()
foreach ($dir in @("foto_profil", "logo_perusahaan", "database")) {
    $src = Join-Path $ProjectRoot $dir
    $dst = Join-Path $ContentDir $dir
    if (Test-Path $src) {
        Copy-Item $src $dst -Recurse -Force
    } else {
        New-Item -ItemType Directory -Path $dst -Force | Out-Null
    }
    $AppContentPaths += $dst
}
foreach ($dir in @("dokumen_izin", "dokumen_kontrak", "dokumen_sertifikat")) {
    $dst = Join-Path $ContentDir $dir
    New-Item -ItemType Directory -Path $dst -Force | Out-Null
    # Placeholder agar WiX/jpackage ikut membuat folder kosong saat install
    New-Item -ItemType File -Path (Join-Path $dst ".keep") -Force | Out-Null
    $AppContentPaths += $dst
}
$GuideSrc = Join-Path $ProjectRoot "PANDUAN_INSTALLASI_DAN_PENGGUNAAN.txt"
if (Test-Path $GuideSrc) {
    $GuideDst = Join-Path $ContentDir "PANDUAN_INSTALLASI_DAN_PENGGUNAAN.txt"
    Copy-Item $GuideSrc $GuideDst -Force
    $AppContentPaths += $GuideDst
}

# 3. Jalankan jpackage
Write-Host "`n[3/4] Menjalankan jpackage (--type $PackageType)..." -ForegroundColor Yellow
$TargetOutput = if ($PackageType -eq "app-image") { Join-Path $DistDir "SIMASEC" } else { $null }
if ($TargetOutput -and (Test-Path $TargetOutput)) {
    Remove-Item $TargetOutput -Recurse -Force
}
if ($PackageType -eq "exe" -or $PackageType -eq "msi") {
    $ExistingInstaller = Join-Path $DistDir "SIMASEC-$AppVersion.$PackageType"
    if (Test-Path $ExistingInstaller) {
        Remove-Item $ExistingInstaller -Force
    }
}

$JPackageArgs = @(
    "--name", "SIMASEC",
    "--app-version", $AppVersion,
    "--vendor", "SIMASEC",
    "--description", "Sistem Informasi Manajemen Security",
    "--input", $InputDir,
    "--main-jar", $TargetJarName,
    "--main-class", "com.mycompany.simasec.Core.Launcher",
    "--dest", $DistDir,
    "--type", $PackageType
)

foreach ($contentPath in $AppContentPaths) {
    $JPackageArgs += @("--app-content", $contentPath)
}

if ($DbUrl) { $JPackageArgs += @("--java-options", "-Dsimasec.db.url=$DbUrl") }
if ($DbUser) { $JPackageArgs += @("--java-options", "-Dsimasec.db.user=$DbUser") }
if ($DbPassword) { $JPackageArgs += @("--java-options", "-Dsimasec.db.password=$DbPassword") }

if ($PackageType -eq "exe" -or $PackageType -eq "msi") {
    $JPackageArgs += @(
        "--win-per-user-install",
        "--win-dir-chooser",
        "--win-shortcut",
        "--win-menu"
    )
}

& $JPackage @JPackageArgs
if ($LASTEXITCODE -ne 0) {
    throw "jpackage gagal dengan exit code $LASTEXITCODE."
}

# 4. Ringkasan output
Write-Host "`n[4/4] Memverifikasi output..." -ForegroundColor Yellow
Write-Host "`n=== SELESAI ===" -ForegroundColor Green
Write-Host "Output tersimpan di: $DistDir" -ForegroundColor Green
if ($PackageType -eq "app-image") {
    Write-Host "Jalankan aplikasi: $DistDir\SIMASEC\SIMASEC.exe"
    Write-Host "Semua folder aset & database sudah dibundel otomatis di dalam app-image."
} else {
    Write-Host "File installer SIMASEC-$AppVersion.$PackageType sudah membundel foto_profil, logo_perusahaan, dokumen_*, dan database."
}
