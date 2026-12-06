Kamus Mini (Inggris → Indonesia)

Tugas Kelompok Mata Kuliah **Struktur Data** – Pertemuan 12 (*HashMap*)
Program Studi Informatika, Universitas Muhammadiyah Malang

Anggota Kelompok

| No | Nama                  |       NIM       |
| 1  | Ghazi Alghifari Azizi | 202510370110053 |
| 2  | Rasya Adtya Putra     | 202510370110286 |

Deskripsi

Kamus Mini adalah aplikasi desktop berbasis **Java Swing (GUI)** untuk menerjemahkan kata
dari bahasa Inggris ke bahasa Indonesia. Seluruh kosakata disimpan dalam
`java.util.HashMap<String, String>` dengan **key** = kata Inggris dan **value** = arti Indonesia,
sehingga pencarian arti kata berjalan dengan kompleksitas rata-rata **O(1)**.

Fitur

**Fitur wajib**

1. **Menggunakan `java.util.HashMap`** – data kosakata disimpan sebagai pasangan key–value.
2. **131 kosakata** (lebih dari syarat minimal 100) meliputi benda sehari-hari, alam, hewan,
   makanan, kata sifat, kata kerja, warna, angka, dan istilah informatika.
3. **Pencarian lewat GUI** – ketik kata pada kolom *Kata*, lalu klik **Terjemahkan**
   (atau tekan **Enter**). Arti muncul pada kolom *Terjemahan*.
4. **Penanganan Exception** – jika `get(k)` bernilai `null`, program melempar
   `WordNotFoundException` dan menampilkan dialog peringatan **"Kata tidak ada di kamus"**.

**Fitur tambahan (kreatif)**

5. **Tema Universitas Muhammadiyah Malang** – palet merah, biru navy, dan aksen emas khas UMM,
   header bergradasi dengan ornamen bintang segi-8, serta badge UMM. Kartu, tombol, dan kolom input
   membulat digambar sendiri dengan Java2D.
6. **Saran kata otomatis** – saat mengetik, muncul chip kata yang diawali huruf yang sama;
   klik chip untuk langsung menerjemahkan. Saat kolom kosong, ditampilkan 4 kata acak sebagai ajakan "Coba:".
7. **Efek mengetik** – arti kata muncul huruf demi huruf.
8. **Efek jendela bergetar** saat kata tidak ditemukan atau input kosong, disusul dialog peringatan.
9. **Riwayat pencarian** – 4 pencarian terakhir tersimpan; klik untuk mengulang pencarian.
10. **Tombol "Kata Acak"** – menampilkan terjemahan dari kata yang dipilih acak, cocok untuk belajar kosakata.
11. **Tidak case-sensitive & abaikan spasi pinggir** – `Book`, `BOOK`, dan `" book "` menghasilkan hasil yang sama.

Screenshot

Tampilan awal


<img width="400" height="500" alt="Screenshot 2026-12-07 015318" src="https://github.com/user-attachments/assets/97fd9e07-0b04-4b41-8b56-190b3a8b6fa6" />
















Kata ditemukan


<img width="400" height="450" alt="Screenshot 2026-12-07 015349" src="https://github.com/user-attachments/assets/6dbe3470-c4fe-43f7-b895-9fdd043cb95f" />




















Kata tidak ditemukan (Exception)


<img width="400" height="450" alt="Screenshot 2026-12-07 015451" src="https://github.com/user-attachments/assets/8df651e2-cc32-4352-80f6-c6132b02f60d" />

























Input kosong


<img width="400" height="450" alt="Screenshot 2026-12-07 015521" src="https://github.com/user-attachments/assets/088029e9-2f59-46eb-bd45-4b785c4d51b0" />

























Saran kata & riwayat


<img width="400" height="450" alt="Screenshot 2026-12-07 015729" src="https://github.com/user-attachments/assets/73d6f053-b2a8-411b-81e6-bbec64c7383e" />




Struktur Proyek

```
kamus-mini/
├── src/
│   ├── KamusMiniGUI.java          # Tampilan GUI (Swing + Java2D) + event handler
│   ├── Kamus.java                 # Penyimpan data (HashMap) + logika pencarian
│   └── WordNotFoundException.java # Exception kustom
├── screenshots/
├── .gitignore
└── README.md
```

Cara Kerja Singkat

```java
HashMap<String, String> data = new HashMap<>();
data.put("book", "buku");          // put(k, v)

String hasil = data.get("book");   // get(k)  -> "buku"
if (hasil == null) {               // key tidak ada
    throw new WordNotFoundException("Kata tidak ada di kamus");
}
```

Cara Menjalankan

Prasyarat: **JDK 11 atau lebih baru**.

```bash
# 1. Clone repository
git clone https://github.com/<username>/<nama-repo>.git
cd <nama-repo>

# 2. Compile
javac -d out src/*.java

# 3. Jalankan
java -cp out KamusMiniGUI
```

Atau buka folder proyek di IntelliJ IDEA / NetBeans / VS Code, lalu jalankan `KamusMiniGUI.java`.
