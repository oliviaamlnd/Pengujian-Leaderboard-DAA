# Pengujian Leaderboard DAA

Komparasi Algoritma Quick Sort (3-Way Partitioning) dan Merge Sort pada Pembaruan Leaderboard Turnamen dengan Redundansi Skor

---

## Latar Belakang & Fokus Masalah

Pembaruan papan peringkat (leaderboard) turnamen daring berskala besar menuntut pengurutan ratusan ribu pemain menggunakan kunci majemuk, yaitu total poin tertinggi, waktu tercepat, serta urutan masuk awal sebagai penentu seri yang adil. Karena perolehan poin turnamen bersifat diskret, pemilihan algoritma pengurutan menjadi sangat krusial untuk menjaga kecepatan pemrosesan sekaligus keakuratan urutan peringkat.

Tingginya konsentrasi pemain pada nilai poin yang sama memicu klaster nilai kembar (duplicate keys) dalam jumlah besar. Kondisi ini membuat Quick Sort konvensional mengalami ketidakseimbangan partisi sehingga performanya menurun drastis mendekati O(n²). Sebaliknya, penggunaan Merge Sort yang stabil justru membebani server dengan alokasi memori tambahan sebesar O(n) saat memproses ratusan ribu data.

---

## Kriteria Pengurutan & Karakteristik Dataset

## Aturan Pengurutan (Multi-Key Comparator)
Setiap objek `Pemain` diurutkan berdasarkan dua kunci prioritas:
1. Total Poin (`totalPoin`) — Descending: Pemain dengan poin lebih tinggi berada di peringkat lebih atas.
2. Waktu Penyelesaian (`waktuDetik`) — Ascending: Jika poin sama, pemain dengan catatan waktu lebih singkat unggul.

## Pembangkit Dataset Sintetis
Fungsi `bangkitkanDataTurnamen(250, 42)` menghasilkan 250 entri pemain menggunakan seed tetap (`42`) agar pengujian bersifat deterministik dan dapat direproduksi:
* Duplikasi Poin Tinggi: Skor dikuantisasi dalam kelipatan 50 (`100` hingga `1000`, hanya 19 variasi skor unik).
* Ikatan Ganda Terkontrol: Setiap entri pada indeks kelipatan 8 (`i % 8 == 0`) menyalin `totalPoin` dan `waktuDetik` dari entri sebelumnya untuk menguji apakah algoritma mempertahankan `urutanMasuk` secara stabil.

## Struktur Modul dalam `PengujianLeaderboard.java`

1. Model Data & Generator Dataset: Kelas `Pemain`, `MetrikPengujian`, `HasilMetrik`, metode `bandingkanPemain`, serta `bangkitkanDataTurnamen`.
2. Validator & Analisis Duplikasi: Metode `cekValiditasUrutan`, `cekStabilitas`, dan `analisisDuplikasi` untuk menghitung jumlah variasi skor unik dan entri ikatan ganda.
3. 3-Way Quick Sort: Implementasi `quickSort3way` dengan pemilihan pivot acak (`seed = 101`) beserta runner `jalankanQuickSort3way`.
4. Merge Sort & Program Utama: Implementasi rekursif `mergeSort`, `gabungkan`, runner `jalankanMergeSort`, serta metode `main` yang menampilkan statistik dataset, tabel komparasi metrik, dan pratinjau Top-10 Leaderboard.

## Tim Pengembang

| No | Nama | NIM | 
| :- | :--- | :--- | 
| 1 | Muhammad Azzam Al Farizi | L0125023 | 
| 2 | Olivia Amelinda Deaputri | L0125027 |
| 3 | Michael Ezra Aryanto | L0125083| 
| 4 | Achmad Syabil Bisyari | L0125140 | 
