package com.example.gearlog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class RentalEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val namaPenyewa: String,
    val namaBarang: String,

    val tanggalPinjam: Long,
    val tanggalKembaliRencana: Long,

    val biayaSewa: Long,
    val deposit: Long,

    val status: String = "BERJALAN",

    val kondisiAwal: String,
    val kondisiKembali: String = "",
    val catatanKembali: String = "",

    // Relasi ke barang katalog; null untuk transaksi lama/manual.
    val gearItemId: Int? = null,
    // Snapshot foto agar thumbnail tetap tampil di riwayat penyewaan.
    val imageUri: String? = null
)

//Penjelasan sederhana:
//- @Entity menandakan bahwa class ini merupakan tabel database.
//- tableName = "rentals" adalah nama tabel.
//- @PrimaryKey menandakan kolom ID sebagai identitas setiap transaksi.
//- autoGenerate = true membuat ID otomatis.
//- tanggalPinjam dan tanggalKembaliRencana menggunakan tipe Long agar tanggal dapat disimpan sebagai waktu dalam milidetik.
//- status memiliki nilai awal BERJALAN.
//- kondisiAwal mencatat kondisi barang sebelum disewa.
//- kondisiKembali dan catatanKembali menyimpan informasi kondisi ketika barang dikembalikan.