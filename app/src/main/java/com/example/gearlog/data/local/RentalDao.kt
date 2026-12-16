package com.example.gearlog.data.local

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface RentalDao {

    // Mengambil semua data transaksi
    @Query("SELECT * FROM rentals ORDER BY tanggalKembaliRencana ASC")
    fun getAllRentals(): LiveData<List<RentalEntity>>

    // Mengambil detail berdasarkan ID
    @Query("SELECT * FROM rentals WHERE id = :id")
    fun getRentalById(id: Int): LiveData<RentalEntity?>

    // Menambahkan transaksi
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: RentalEntity)

    @Query("UPDATE gear_items SET stock = stock - 1 WHERE id = :gearItemId AND stock > 0")
    suspend fun decreaseGearStock(gearItemId: Int): Int

    // Simpan transaksi dan kurangi stok sebagai satu transaksi database.
    @Transaction
    suspend fun insertRentalWithStock(rental: RentalEntity) {
        val gearId = rental.gearItemId
        if (gearId != null) {
            val changed = decreaseGearStock(gearId)
            if (changed == 0) throw IllegalStateException("Stok barang sudah habis. Silakan muat ulang katalog.")
        }
        insertRental(rental)
    }

    // Memperbarui transaksi
    @Update
    suspend fun updateRental(rental: RentalEntity)

    // Menghapus transaksi
    @Delete
    suspend fun deleteRental(rental: RentalEntity)

    // Mengambil ID barang yang terhubung dengan transaksi.
    @Query("SELECT gearItemId FROM rentals WHERE id = :id")
    suspend fun getGearItemIdForRental(id: Int): Int?

    @Query("UPDATE rentals SET status = 'DIKEMBALIKAN', kondisiKembali = :condition, catatanKembali = :note WHERE id = :id AND status = 'BERJALAN'")
    suspend fun updateRentalAsReturned(id: Int, condition: String, note: String): Int

    @Query("UPDATE gear_items SET stock = stock + 1 WHERE id = :gearItemId")
    suspend fun increaseGearStock(gearItemId: Int)

    // Stok dikembalikan hanya sekali, ketika transaksi aktif berubah menjadi selesai.
    @Transaction
    suspend fun markReturnedAndRestoreStock(id: Int, condition: String, note: String) {
        val gearId = getGearItemIdForRental(id)
        val changed = updateRentalAsReturned(id, condition, note)
        if (changed > 0 && gearId != null) increaseGearStock(gearId)
    }

    // Menghitung transaksi yang sudah melewati tanggal kembali
    @Query("""
        SELECT COUNT(*) FROM rentals
        WHERE status = 'BERJALAN'
        AND tanggalKembaliRencana < :now
    """)
    suspend fun countOverdue(now: Long): Int
}

//Penjelasan sederhana:
//Kode	Fungsi
//@Dao	Menandai interface sebagai tempat perintah database.
//@Query	Menjalankan perintah SQL.
//@Insert	Menambahkan data.
//@Update	Memperbarui data.
//@Delete	Menghapus data.
//suspend	Memungkinkan operasi database dijalankan secara asynchronous.
//LiveData	Mengirim perubahan data agar bisa diamati oleh layar aplikasi.
//
//Contohnya, ketika ada transaksi baru, getAllRentals() akan memberikan daftar transaksi terbaru kepada layar Dashboard.