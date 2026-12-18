# GearLog

**GearLog: Aplikasi Pengelolaan Penyewaan Perlengkapan untuk UMKM Rental**

Aplikasi Android untuk mencatat katalog, stok, penyewaan, dan pengembalian perlengkapan (kamera, alat camping, tripod, audio, lighting, dan lainnya). Seluruh data tersimpan lokal sehingga aplikasi dapat dipakai tanpa internet.

- Mata kuliah: Mobile Programming — UAS Proyek Kelompok Inovasi Aplikasi
- Subtema: Pemberdayaan Masyarakat (UMKM)
- Kelompok: 3

## Anggota

| No | Nama | NIM | Peran |
|----|------|-----|-------|
| 1 | Askary Muhammad | 240201052 | Ketua, data lokal (Room) dan Repository |
| 2 | Dzakwan Fadil Arrosif | 240201058 | ViewModel, LiveData, logika penyewaan, dan status layar |
| 3 | Sandy Febriansyah | 240201047 | Desain UI/UX, layout XML, navigasi, RecyclerView |
| 4 | Ahmad Rifaldo | 240201075 | WorkManager, notifikasi, pengujian, dokumentasi |

## Masalah dan Solusi

- **Siapa penggunanya:** pemilik atau pengelola usaha rental perlengkapan skala kecil.
- **Masalah hari ini:** pencatatan lewat buku tulis, obrolan WhatsApp, atau ingatan menimbulkan stok yang tidak akurat (satu barang bisa dijanjikan kepada dua penyewa), tanggal pengembalian terlewat, kondisi barang sebelum dan sesudah disewa tidak tercatat (memicu perselisihan soal kerusakan dan deposit), serta riwayat transaksi yang tercecer.
- **Setelah memakai GearLog:** pemilik rental mengetahui barang yang tersedia, siapa yang menyewa, dan kapan barang harus kembali tanpa memeriksa banyak catatan.

| Masalah | Cara GearLog menyelesaikannya |
|---------|-------------------------------|
| Stok tidak akurat | Stok berkurang otomatis saat penyewaan barang katalog disimpan dan bertambah kembali saat barang dikembalikan. Barang berstok habis tidak dapat dipilih dari katalog. |
| Pengembalian terlewat | Pemeriksaan berkala di background mengirim notifikasi berisi jumlah transaksi yang terlambat. |
| Kondisi barang diperdebatkan | Kondisi awal, kondisi kembali, dan catatan disimpan pada transaksi. |
| Riwayat tercecer | Daftar transaksi tersimpan di HP dan dapat disaring: Semua, Aktif, atau Selesai. |

## Kaitan dengan Subtema

GearLog termasuk subtema Pemberdayaan Masyarakat (UMKM) karena membantu usaha rental kecil beralih dari pencatatan manual ke pencatatan digital. Data stok, penyewa, biaya, dan deposit yang rapi membantu pemilik usaha melayani pelanggan lebih tertib, mengurangi risiko kerugian, dan mengambil keputusan berdasarkan riwayat transaksi.

## Fitur

### Fitur inti

- Katalog barang: nama, kategori, harga sewa per hari, stok, deskripsi, dan foto dari galeri.
- Filter katalog berdasarkan kategori (Kamera, Camping, Tripod, Audio, Lighting, Lainnya).
- Pencatatan penyewaan: penyewa, barang, tanggal, biaya, deposit, dan kondisi awal.
- Pengurangan dan pemulihan stok otomatis (stok dipulihkan hanya sekali per transaksi).
- Daftar, filter (Semua / Aktif / Selesai), dan detail transaksi.
- Pengembalian barang beserta kondisi dan catatan.
- Pengingat keterlambatan dengan WorkManager dan notifikasi.
- Status loading, error, dan data kosong pada layar yang menampilkan data.
- Data isian dan pilihan tetap ada saat layar diputar.

### Fitur tambahan (rencana pengembangan)

- Ubah dan hapus data barang serta transaksi.
- Perhitungan otomatis total biaya sewa berdasarkan lama sewa.
- Pencarian transaksi dan rekap pendapatan.
- Unit test untuk ViewModel (instrumented test DAO dan Repository sudah tersedia).

### Nilai tambah yang sudah ada

- Instrumented test untuk DAO dan Repository (`RentalDaoTest`, 4 test).
- Memakai layanan perangkat: notifikasi (izin runtime Android 13+) dan pemilihan foto dari galeri.

## Arsitektur

```
Fragment (XML + ViewBinding)  →  RentalViewModel (LiveData)  →  RentalRepository  →  DAO  →  Room (gearlog_database)

OverdueReminderWorker (WorkManager)  →  RentalRepository  →  Notifikasi
```

`RentalRepository` menjadi pintu data bagi ViewModel dan Worker. Daftar ditampilkan dengan RecyclerView dan ListAdapter (DiffUtil), sehingga hanya item yang berubah yang diperbarui.

### Ketentuan teknis, lokasi kode, dan penanggung jawab

| No | Ketentuan | Implementasi | Cara membuktikan saat demo | Penanggung jawab |
|----|-----------|--------------|----------------------------|------------------|
| 1 | Repository Pattern | `data/RentalRepository.kt` | Fragment hanya memakai `RentalViewModel`; ViewModel hanya memakai `RentalRepository` | Askary |
| 2 | WorkManager | `worker/OverdueReminderWorker.kt`, `worker/WorkScheduler.kt` | Tekan **Uji Pengingat Background**, tutup aplikasi, notifikasi muncul sekitar 10 detik kemudian | Ahmad |
| 3 | Data lokal (Room) | `data/local/` — tabel `gear_items` dan `rentals` | Data tetap ada setelah aplikasi ditutup | Askary |
| 4 | Desain UI/UX (loading, error, kosong) | `res/layout/` (tampilan, Sandy); state di `RentalViewModel` dan Fragment (logika, Dzakwan) | Status loading, error, dan data kosong pada Katalog dan Daftar Penyewaan | Dzakwan (tampilan visual dibantu Sandy) |
| 5 | Kotlin, XML, Navigation Component (5 layar) | `res/navigation/nav_graph.xml` | Tampilkan navigation graph | Sandy |
| 6 | ViewModel dan LiveData | `viewmodel/RentalViewModel.kt` (termasuk state filter) | Putar layar, filter dan data tidak hilang | Dzakwan |
| 7 | RecyclerView dengan ListAdapter | `ui/home/GearAdapter.kt`, `ui/home/RentalAdapter.kt` | Tambah atau kembalikan barang, daftar diperbarui tanpa memuat ulang semuanya | Sandy |
| + | Nilai tambah: test DAO dan Repository | `androidTest/.../data/RentalDaoTest.kt` | `./gradlew connectedAndroidTest` | Ahmad |
| + | Nilai tambah: notifikasi | `OverdueReminderWorker.kt`, `MainActivity.kt` (izin Android 13+) | Notifikasi pengingat muncul | Ahmad |
| + | Nilai tambah: foto dari galeri | `ui/form/GearFormFragment.kt` | Pilih foto saat tambah barang; foto tampil di katalog | Sandy |

### Daftar layar

| Layar (Fragment) | Fungsi |
|------------------|--------|
| `HomeFragment` | Katalog barang, filter kategori, jumlah barang (layar awal) |
| `GearFormFragment` | Menambah barang dan memilih foto |
| `RentalFormFragment` | Membuat penyewaan baru, dari katalog atau isian manual |
| `RentalListFragment` | Daftar dan filter transaksi, tombol uji pengingat |
| `RentalDetailFragment` | Rincian transaksi dan proses pengembalian |

Alur navigasi: Home → Tambah Barang; Home → Form Penyewaan; Home → Daftar Penyewaan → Form Penyewaan atau Detail.

### Tabel Room (database versi 3, dengan migrasi)

| Tabel | Kolom |
|-------|-------|
| `gear_items` | id (PK), name, category, dailyRate, stock, description, imageUri, createdAt |
| `rentals` | id (PK), namaPenyewa, namaBarang, tanggalPinjam, tanggalKembaliRencana, biayaSewa, deposit, status (BERJALAN/DIKEMBALIKAN), kondisiAwal, kondisiKembali, catatanKembali, gearItemId (ID barang, boleh kosong), imageUri |

Aplikasi tidak memakai API; seluruh data disimpan lokal sehingga tetap tersedia saat offline dan setelah aplikasi ditutup.

### Pekerjaan WorkManager

- `gearlog_daily_overdue_check`: pekerjaan periodik setiap 24 jam (kebijakan KEEP) yang menghitung transaksi aktif melewati tanggal kembali, lalu menampilkan notifikasi bila ada. Waktu eksekusi dapat digeser oleh sistem Android.
- `gearlog_test_overdue_check`: pekerjaan sekali jalan dengan jeda 10 detik untuk demonstrasi. Notifikasi muncul jika ada transaksi terlambat dan izin notifikasi diberikan.

## Teknologi

Kotlin, layout XML, View Binding, Navigation Component 2.4.2, ViewModel dan LiveData 2.4.1, Coroutines 1.6.1, Room 2.4.3, WorkManager 2.7.1, Material Components 1.6.1 (minSdk 23, targetSdk 32).

## Cara Menjalankan

1. Buka folder proyek dengan Android Studio (Gradle 7.3.3, JDK 11).
2. Tunggu Gradle sync selesai.
3. Jalankan modul `app` di emulator atau HP Android 6.0+ (API 23+).
4. Di Android 13+, izinkan notifikasi saat diminta.
5. Untuk menguji pengingat: buat penyewaan dengan tanggal kembali yang sudah lewat, buka layar Penyewaan, lalu tekan **Uji Pengingat Background**. Notifikasi muncul sekitar 10 detik kemudian bila ada transaksi yang terlambat.
6. Menjalankan test DAO dan Repository: `./gradlew connectedAndroidTest` (perlu emulator atau HP yang terhubung).

APK debug: `app/build/outputs/apk/debug/UAS_MP_Kelompok3_APK`

Repository: https://github.com/dzakwanfadil22/GearLog.git

## Pembagian Tugas

| Penanggung jawab | Tugas | Target |
|------------------|-------|--------|
| Askary Muhammad | Entity, DAO, migrasi, Repository, integrasi akhir, APK | Pertemuan 12–15 |
| Dzakwan Fadil Arrosif | ViewModel, validasi, stok, pengembalian, penyimpanan state, logika status loading/error/kosong | Pertemuan 12–14 |
| Sandy Febriansyah | Layout (termasuk tampilan loading/error/kosong), navigasi, adapter, pemilihan foto galeri, slide | Pertemuan 13–15 |
| Ahmad Rifaldo | Worker, notifikasi, test, README, video | Pertemuan 12–16 |

Seluruh anggota memahami kode bagiannya, ikut menguji aplikasi, dan tampil atau bersuara dalam video demo.

## Sumber Luar dan Bantuan Alat

- ChatGPT : dipakai untuk mencari ide berdasarkan panduan yang telah disediakan

- Claude Sonnet 5.5 (Anthropic): dipakai untuk memberikan panduan lengkap langkah-langkah nya untuk menyusun dan membangun aplikasi ini, menyesuakan gradle, memperbaiki eror dan untuk memeriksa kesesuaian proyek dengan panduan UAS, Merapikan README.md, merevisi proposal, dan memperbaiki bug filter kategori Lighting di `HomeFragment.kt`.

- Pinterest : dipakai untuk mencari foto produk sebagai contoh saat tambah barang
