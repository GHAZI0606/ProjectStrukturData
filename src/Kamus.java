import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/**
 * Kelas Kamus menyimpan pasangan kosakata (Inggris -> Indonesia)
 * menggunakan java.util.HashMap.
 *
 * Key   : kata Inggris   (String)
 * Value : arti Indonesia (String)
 */
public class Kamus {

    private final HashMap<String, String> data = new HashMap<>();
    private final List<String> daftarKata;      // daftar key terurut (untuk saran & kata acak)
    private final Random acak = new Random();

    // Data kosakata: {kata Inggris, arti Indonesia}
    private static final String[][] KOSAKATA = {
            // --- Kata benda umum ---
            {"book", "buku"}, {"pen", "pulpen"}, {"table", "meja"}, {"chair", "kursi"},
            {"door", "pintu"}, {"window", "jendela"}, {"house", "rumah"}, {"school", "sekolah"},
            {"teacher", "guru"}, {"student", "siswa"}, {"friend", "teman"}, {"family", "keluarga"},
            {"mother", "ibu"}, {"father", "ayah"}, {"brother", "saudara laki-laki"}, {"sister", "saudara perempuan"},
            {"child", "anak"}, {"man", "laki-laki"}, {"woman", "perempuan"}, {"city", "kota"},
            {"village", "desa"}, {"road", "jalan"}, {"car", "mobil"}, {"bicycle", "sepeda"},
            {"train", "kereta api"}, {"airplane", "pesawat"}, {"ship", "kapal"}, {"market", "pasar"},
            {"money", "uang"}, {"time", "waktu"},

            // --- Alam & lingkungan ---
            {"water", "air"}, {"fire", "api"}, {"earth", "bumi"}, {"wind", "angin"},
            {"sun", "matahari"}, {"moon", "bulan"}, {"star", "bintang"}, {"sky", "langit"},
            {"cloud", "awan"}, {"rain", "hujan"}, {"mountain", "gunung"}, {"river", "sungai"},
            {"sea", "laut"}, {"lake", "danau"}, {"forest", "hutan"}, {"tree", "pohon"},
            {"flower", "bunga"}, {"grass", "rumput"}, {"stone", "batu"}, {"sand", "pasir"},

            // --- Hewan ---
            {"cat", "kucing"}, {"dog", "anjing"}, {"bird", "burung"}, {"fish", "ikan"},
            {"horse", "kuda"}, {"cow", "sapi"}, {"chicken", "ayam"}, {"duck", "bebek"},
            {"goat", "kambing"}, {"elephant", "gajah"}, {"tiger", "harimau"}, {"monkey", "monyet"},

            // --- Makanan & minuman ---
            {"food", "makanan"}, {"drink", "minuman"}, {"rice", "nasi"}, {"bread", "roti"},
            {"egg", "telur"}, {"meat", "daging"}, {"milk", "susu"}, {"coffee", "kopi"},
            {"tea", "teh"}, {"fruit", "buah"}, {"apple", "apel"}, {"banana", "pisang"},
            {"orange", "jeruk"}, {"sugar", "gula"}, {"salt", "garam"},

            // --- Kata sifat ---
            {"big", "besar"}, {"small", "kecil"}, {"long", "panjang"}, {"short", "pendek"},
            {"hot", "panas"}, {"cold", "dingin"}, {"new", "baru"}, {"old", "tua"},
            {"good", "baik"}, {"bad", "buruk"}, {"beautiful", "cantik"}, {"happy", "senang"},
            {"sad", "sedih"}, {"fast", "cepat"}, {"slow", "lambat"}, {"easy", "mudah"},
            {"difficult", "sulit"}, {"clean", "bersih"}, {"dirty", "kotor"}, {"strong", "kuat"},

            // --- Kata kerja ---
            {"eat", "makan"}, {"swim", "berenang"}, {"sleep", "tidur"}, {"walk", "berjalan"},
            {"run", "berlari"}, {"read", "membaca"}, {"write", "menulis"}, {"speak", "berbicara"},
            {"listen", "mendengarkan"}, {"see", "melihat"}, {"buy", "membeli"}, {"sell", "menjual"},
            {"learn", "belajar"}, {"teach", "mengajar"}, {"work", "bekerja"}, {"play", "bermain"},
            {"open", "membuka"}, {"close", "menutup"},

            // --- Warna & angka ---
            {"red", "merah"}, {"blue", "biru"}, {"green", "hijau"}, {"yellow", "kuning"},
            {"black", "hitam"}, {"white", "putih"}, {"one", "satu"}, {"two", "dua"},
            {"three", "tiga"}, {"ten", "sepuluh"},

            // --- Informatika ---
            {"computer", "komputer"}, {"keyboard", "papan ketik"}, {"mouse", "tetikus"},
            {"program", "program"}, {"data", "data"}, {"network", "jaringan"}
    };

    public Kamus() {
        for (String[] pasangan : KOSAKATA) {
            // put(k, v): jika key sudah ada, value lama akan diganti
            data.put(pasangan[0].toLowerCase(), pasangan[1]);
        }
        daftarKata = new ArrayList<>(data.keySet());
        Collections.sort(daftarKata);
    }

    /**
     * Mencari arti sebuah kata.
     *
     * @param kata kata bahasa Inggris
     * @return arti dalam bahasa Indonesia
     * @throws WordNotFoundException jika get(k) bernilai null
     */
    public String terjemahkan(String kata) throws WordNotFoundException {
        String hasil = data.get(kata.trim().toLowerCase());
        if (hasil == null) {
            throw new WordNotFoundException("Kata tidak ada di kamus");
        }
        return hasil;
    }

    /** Saran kata: semua key yang diawali prefix (maksimal 'batas' kata). */
    public List<String> cariAwalan(String prefix, int batas) {
        String p = prefix.trim().toLowerCase();
        List<String> hasil = new ArrayList<>();
        for (String kata : daftarKata) {
            if (kata.startsWith(p)) {
                hasil.add(kata);
                if (hasil.size() == batas) break;
            }
        }
        return hasil;
    }

    /** Mengambil n kata acak yang berbeda-beda. */
    public List<String> kataAcak(int n) {
        List<String> salinan = new ArrayList<>(daftarKata);
        Collections.shuffle(salinan, acak);
        return new ArrayList<>(salinan.subList(0, Math.min(n, salinan.size())));
    }

    /** Jumlah kosakata yang tersimpan. */
    public int jumlahKata() {
        return data.size();
    }
}