package com.mycompany.simasec.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data referensi Provinsi dan Kota/Kabupaten di Indonesia untuk ComboBox searchable.
 */
public final class IndonesiaRegionData {

    private static final Map<String, List<String>> REGIONS = new LinkedHashMap<>();

    static {
        REGIONS.put("Aceh", List.of("Banda Aceh", "Sabang", "Langsa", "Lhokseumawe", "Subulussalam", "Kab. Aceh Besar", "Kab. Aceh Utara", "Kab. Pidie"));
        REGIONS.put("Sumatera Utara", List.of("Medan", "Binjai", "Pematangsiantar", "Tebing Tinggi", "Tanjungbalai", "Sibolga", "Padangsidimpuan", "Gunungsitoli", "Kab. Deli Serdang", "Kab. Langkat", "Kab. Karo"));
        REGIONS.put("Sumatera Barat", List.of("Padang", "Bukittinggi", "Payakumbuh", "Pariaman", "Padang Panjang", "Solok", "Sawahlunto", "Kab. Agam", "Kab. Padang Pariaman"));
        REGIONS.put("Riau", List.of("Pekanbaru", "Dumai", "Kab. Kampar", "Kab. Siak", "Kab. Bengkalis", "Kab. Pelalawan", "Kab. Indragiri Hilir"));
        REGIONS.put("Kepulauan Riau", List.of("Batam", "Tanjungpinang", "Kab. Bintan", "Kab. Karimun", "Kab. Natuna"));
        REGIONS.put("Jambi", List.of("Jambi", "Sungai Penuh", "Kab. Muaro Jambi", "Kab. Bungo", "Kab. Tanjung Jabung Barat"));
        REGIONS.put("Sumatera Selatan", List.of("Palembang", "Prabumulih", "Lubuklinggau", "Pagar Alam", "Kab. Banyuasin", "Kab. Ogan Ilir", "Kab. Muara Enim"));
        REGIONS.put("Kepulauan Bangka Belitung", List.of("Pangkalpinang", "Kab. Bangka", "Kab. Belitung"));
        REGIONS.put("Bengkulu", List.of("Bengkulu", "Kab. Rejang Lebong", "Kab. Bengkulu Utara"));
        REGIONS.put("Lampung", List.of("Bandar Lampung", "Metro", "Kab. Lampung Selatan", "Kab. Lampung Tengah", "Kab. Lampung Utara", "Kab. Pesawaran"));
        REGIONS.put("DKI Jakarta", List.of("Jakarta Pusat", "Jakarta Utara", "Jakarta Barat", "Jakarta Selatan", "Jakarta Timur", "Kepulauan Seribu"));
        REGIONS.put("Jawa Barat", List.of("Bandung", "Bekasi", "Bogor", "Depok", "Cimahi", "Cirebon", "Sukabumi", "Tasikmalaya", "Banjar", "Kab. Bandung", "Kab. Bandung Barat", "Kab. Bekasi", "Kab. Bogor", "Kab. Karawang", "Kab. Purwakarta", "Kab. Subang", "Kab. Cikarang", "Kab. Garut", "Kab. Cianjur", "Kab. Indramayu", "Kab. Sumedang"));
        REGIONS.put("Banten", List.of("Tangerang", "Tangerang Selatan", "Serang", "Cilegon", "Kab. Tangerang", "Kab. Serang", "Kab. Lebak", "Kab. Pandeglang"));
        REGIONS.put("Jawa Tengah", List.of("Semarang", "Surakarta", "Magelang", "Pekalongan", "Salatiga", "Tegal", "Kab. Semarang", "Kab. Banyumas", "Kab. Cilacap", "Kab. Kudus", "Kab. Jepara", "Kab. Kendal", "Kab. Klaten", "Kab. Sragen", "Kab. Sukoharjo", "Kab. Boyolali", "Kab. Demak", "Kab. Pati", "Kab. Brebes"));
        REGIONS.put("DI Yogyakarta", List.of("Yogyakarta", "Kab. Sleman", "Kab. Bantul", "Kab. Kulon Progo", "Kab. Gunungkidul"));
        REGIONS.put("Jawa Timur", List.of("Surabaya", "Malang", "Sidoarjo", "Gresik", "Kediri", "Madiun", "Mojokerto", "Pasuruan", "Probolinggo", "Batu", "Blitar", "Kab. Malang", "Kab. Banyuwangi", "Kab. Jember", "Kab. Lamongan", "Kab. Tuban", "Kab. Bojonegoro", "Kab. Kediri", "Kab. Tulungagung"));
        REGIONS.put("Bali", List.of("Denpasar", "Kab. Badung", "Kab. Gianyar", "Kab. Tabanan", "Kab. Buleleng", "Kab. Klungkung", "Kab. Karangasem"));
        REGIONS.put("Nusa Tenggara Barat", List.of("Mataram", "Bima", "Kab. Lombok Barat", "Kab. Lombok Tengah", "Kab. Lombok Timur", "Kab. Sumbawa"));
        REGIONS.put("Nusa Tenggara Timur", List.of("Kupang", "Kab. Kupang", "Kab. Manggarai Barat", "Kab. Ende", "Kab. Sikka"));
        REGIONS.put("Kalimantan Barat", List.of("Pontianak", "Singkawang", "Kab. Kubu Raya", "Kab. Ketapang", "Kab. Sintang"));
        REGIONS.put("Kalimantan Tengah", List.of("Palangka Raya", "Kab. Kotawaringin Barat", "Kab. Kotawaringin Timur", "Kab. Kapuas"));
        REGIONS.put("Kalimantan Selatan", List.of("Banjarmasin", "Banjarbaru", "Kab. Banjar", "Kab. Tanah Bumbu", "Kab. Kotabaru"));
        REGIONS.put("Kalimantan Timur", List.of("Samarinda", "Balikpapan", "Bontang", "Kab. Kutai Kartanegara", "Kab. Kutai Timur", "Kab. Berau", "Kab. Penajam Paser Utara"));
        REGIONS.put("Kalimantan Utara", List.of("Tarakan", "Kab. Bulungan", "Kab. Nunukan", "Kab. Malinau"));
        REGIONS.put("Sulawesi Utara", List.of("Manado", "Bitung", "Tomohon", "Kotamobagu", "Kab. Minahasa", "Kab. Minahasa Utara"));
        REGIONS.put("Gorontalo", List.of("Gorontalo", "Kab. Gorontalo", "Kab. Bone Bolango"));
        REGIONS.put("Sulawesi Tengah", List.of("Palu", "Kab. Donggala", "Kab. Morowali", "Kab. Banggai"));
        REGIONS.put("Sulawesi Barat", List.of("Kab. Mamuju", "Kab. Polewali Mandar", "Kab. Majene"));
        REGIONS.put("Sulawesi Selatan", List.of("Makassar", "Parepare", "Palopo", "Kab. Gowa", "Kab. Maros", "Kab. Bone", "Kab. Luwu Timur"));
        REGIONS.put("Sulawesi Tenggara", List.of("Kendari", "Baubau", "Kab. Konawe", "Kab. Kolaka"));
        REGIONS.put("Maluku", List.of("Ambon", "Tual", "Kab. Maluku Tengah"));
        REGIONS.put("Maluku Utara", List.of("Ternate", "Tidore Kepulauan", "Kab. Halmahera Tengah"));
        REGIONS.put("Papua", List.of("Jayapura", "Kab. Jayapura", "Kab. Biak Numfor"));
        REGIONS.put("Papua Barat", List.of("Kab. Manokwari", "Kab. Fakfak", "Kab. Teluk Bintuni"));
        REGIONS.put("Papua Barat Daya", List.of("Sorong", "Kab. Sorong", "Kab. Raja Ampat"));
        REGIONS.put("Papua Tengah", List.of("Kab. Mimika", "Kab. Nabire"));
        REGIONS.put("Papua Pegunungan", List.of("Kab. Jayawijaya"));
        REGIONS.put("Papua Selatan", List.of("Kab. Merauke"));
    }

    private IndonesiaRegionData() {
    }

    public static List<String> getProvinces() {
        return new ArrayList<>(REGIONS.keySet());
    }

    public static List<String> getCitiesForProvince(String province) {
        if (province == null || province.isBlank()) {
            return getAllCities();
        }
        for (Map.Entry<String, List<String>> e : REGIONS.entrySet()) {
            if (e.getKey().equalsIgnoreCase(province.trim())) {
                return new ArrayList<>(e.getValue());
            }
        }
        return getAllCities();
    }

    public static List<String> getAllCities() {
        Set<String> all = new LinkedHashSet<>();
        for (List<String> cities : REGIONS.values()) {
            all.addAll(cities);
        }
        List<String> sorted = new ArrayList<>(all);
        Collections.sort(sorted);
        return sorted;
    }
}
