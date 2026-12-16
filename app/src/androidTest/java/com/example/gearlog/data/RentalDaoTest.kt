package com.example.gearlog.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gearlog.data.local.GearItemEntity
import com.example.gearlog.data.local.RentalDatabase
import com.example.gearlog.data.local.RentalEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pengujian DAO dan Repository memakai database Room in-memory.
 * Dijalankan di perangkat/emulator: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class RentalDaoTest {

    private lateinit var database: RentalDatabase
    private lateinit var repository: RentalRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RentalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RentalRepository(database.rentalDao(), database.gearItemDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun gear(stock: Int) = GearItemEntity(
        id = 1,
        name = "Kamera Mirrorless",
        category = "Kamera",
        dailyRate = 150_000L,
        stock = stock
    )

    private fun rental(gearId: Int?, dueMillis: Long) = RentalEntity(
        id = 1,
        namaPenyewa = "Budi",
        namaBarang = "Kamera Mirrorless",
        tanggalPinjam = dueMillis - 86_400_000L,
        tanggalKembaliRencana = dueMillis,
        biayaSewa = 150_000L,
        deposit = 50_000L,
        kondisiAwal = "Baik",
        gearItemId = gearId
    )

    private fun stockOfGear1(): Int =
        database.openHelper.readableDatabase
            .query("SELECT stock FROM gear_items WHERE id = 1")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }

    @Test
    fun insertRental_decreasesStock() = runBlocking {
        repository.insertGearItem(gear(stock = 2))

        repository.insertRental(rental(gearId = 1, dueMillis = System.currentTimeMillis()))

        assertEquals(1, stockOfGear1())
    }

    @Test
    fun insertRental_failsWhenStockIsEmpty() = runBlocking {
        repository.insertGearItem(gear(stock = 0))

        val result = runCatching {
            repository.insertRental(rental(gearId = 1, dueMillis = System.currentTimeMillis()))
        }

        assertTrue(result.isFailure)
        assertEquals(0, stockOfGear1())
    }

    @Test
    fun markReturned_restoresStockOnlyOnce() = runBlocking {
        repository.insertGearItem(gear(stock = 1))
        repository.insertRental(rental(gearId = 1, dueMillis = System.currentTimeMillis()))
        assertEquals(0, stockOfGear1())

        repository.markReturned(1, "Baik", "Tidak ada catatan")
        repository.markReturned(1, "Baik", "Dipanggil dua kali")

        assertEquals(1, stockOfGear1())
    }

    @Test
    fun countOverdue_countsOnlyActiveRentalsPastDueDate() = runBlocking {
        val now = System.currentTimeMillis()
        repository.insertRental(rental(gearId = null, dueMillis = now - 86_400_000L))

        assertEquals(1, repository.countOverdue(now))

        repository.markReturned(1, "Baik", "")

        assertEquals(0, repository.countOverdue(now))
    }
}
