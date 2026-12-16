package com.example.gearlog.ui.form

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.gearlog.data.local.RentalEntity
import com.example.gearlog.databinding.FragmentFormBinding
import com.example.gearlog.util.DateFormatter
import com.example.gearlog.viewmodel.RentalViewModel
import com.example.gearlog.viewmodel.RentalViewModelFactory
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar
import java.util.concurrent.TimeUnit

class RentalFormFragment : Fragment() {

    private companion object {
        const val KEY_TANGGAL_PINJAM = "tanggal_pinjam"
        const val KEY_TANGGAL_KEMBALI = "tanggal_kembali"
    }

    private var _binding: FragmentFormBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: RentalViewModel

    // Disimpan sebagai properti Fragment agar bisa dipakai saat menyimpan transaksi.
    private var selectedGearId: Int = -1
    private var selectedGearImage: String? = null

    private var tanggalPinjamMillis =
        System.currentTimeMillis()

    private var tanggalKembaliMillis =
        tanggalPinjamMillis + TimeUnit.DAYS.toMillis(1)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFormBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(
            requireActivity(),
            RentalViewModelFactory(requireActivity().application)
        )[RentalViewModel::class.java]

        viewModel.clearOperationState()

        // Jika formulir dibuka dari kartu katalog, isi nama barang dan harga otomatis.
        selectedGearId = arguments?.getInt("gearItemId", -1) ?: -1
        val selectedGearName = arguments?.getString("gearName").orEmpty()
        val selectedDailyRate = arguments?.getLong("dailyRate", 0L) ?: 0L
        selectedGearImage = arguments?.getString("gearImageUri")
        if (selectedGearName.isNotBlank()) {
            binding.etNamaBarang.setText(selectedGearName)
        }
        if (selectedDailyRate > 0L) {
            binding.etBiayaSewa.setText(selectedDailyRate.toString())
        }
        if (selectedGearId > 0) {
            binding.etNamaBarang.isEnabled = false
            binding.etNamaBarang.hint = "Barang dipilih dari katalog"
        }

        // Pulihkan tanggal yang sudah dipilih jika layar diputar.
        if (savedInstanceState != null) {
            tanggalPinjamMillis =
                savedInstanceState.getLong(KEY_TANGGAL_PINJAM, tanggalPinjamMillis)
            tanggalKembaliMillis =
                savedInstanceState.getLong(KEY_TANGGAL_KEMBALI, tanggalKembaliMillis)
        }

        tampilkanTanggalAwal()
        setupDatePicker()
        observeResult()

        binding.btnSimpan.setOnClickListener {
            simpanPenyewaan()
        }
    }

    private fun tampilkanTanggalAwal() {

        binding.etTanggalPinjam.setText(
            DateFormatter.format(tanggalPinjamMillis)
        )

        binding.etTanggalKembali.setText(
            DateFormatter.format(tanggalKembaliMillis)
        )
    }

    private fun setupDatePicker() {

        binding.etTanggalPinjam.setOnClickListener {
            bukaDatePicker(true)
        }

        binding.etTanggalKembali.setOnClickListener {
            bukaDatePicker(false)
        }
    }

    private fun bukaDatePicker(isPinjam: Boolean) {

        val calendar = Calendar.getInstance()

        calendar.timeInMillis = if (isPinjam) {
            tanggalPinjamMillis
        } else {
            tanggalKembaliMillis
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->

                val selectedCalendar = Calendar.getInstance()

                selectedCalendar.set(
                    year,
                    month,
                    day,
                    12,
                    0,
                    0
                )

                selectedCalendar.set(
                    Calendar.MILLISECOND,
                    0
                )

                val selectedDate =
                    selectedCalendar.timeInMillis

                if (isPinjam) {

                    tanggalPinjamMillis = selectedDate

                    binding.etTanggalPinjam.setText(
                        DateFormatter.format(selectedDate)
                    )

                } else {

                    tanggalKembaliMillis = selectedDate

                    binding.etTanggalKembali.setText(
                        DateFormatter.format(selectedDate)
                    )
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun simpanPenyewaan() {

        val penyewa = binding.etNamaPenyewa.text.toString().trim()
        val barang = binding.etNamaBarang.text.toString().trim()

        val biaya = binding.etBiayaSewa.text
            .toString().toLongOrNull()

        val deposit = binding.etDeposit.text
            .toString().toLongOrNull()

        val kondisi = binding.etKondisiAwal.text
            .toString().trim()

        // Validasi data wajib
        if (penyewa.isEmpty()) {
            binding.etNamaPenyewa.error = "Nama penyewa wajib diisi"
            return
        }

        if (barang.isEmpty()) {
            binding.etNamaBarang.error = "Nama barang wajib diisi"
            return
        }

        if (biaya == null || biaya < 0) {
            binding.etBiayaSewa.error = "Masukkan biaya yang valid"
            return
        }

        if (deposit == null || deposit < 0) {
            binding.etDeposit.error = "Masukkan deposit yang valid"
            return
        }

        if (kondisi.isEmpty()) {
            binding.etKondisiAwal.error = "Kondisi awal wajib diisi"
            return
        }

        if (tanggalKembaliMillis <= tanggalPinjamMillis) {
            Toast.makeText(
                requireContext(),
                "Tanggal kembali harus setelah tanggal pinjam",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val rental = RentalEntity(
            namaPenyewa = penyewa,
            namaBarang = barang,
            tanggalPinjam = tanggalPinjamMillis,
            tanggalKembaliRencana = tanggalKembaliMillis,
            biayaSewa = biaya,
            deposit = deposit,
            status = "BERJALAN",
            kondisiAwal = kondisi,
            gearItemId = selectedGearId.takeIf { it > 0 },
            imageUri = selectedGearImage
        )

        viewModel.addRental(rental)
    }

    private fun observeResult() {

        viewModel.operationSuccess.observe(viewLifecycleOwner) {
            if (it == true) {

                viewModel.clearOperationState()

                Toast.makeText(
                    requireContext(),
                    "Penyewaan berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->

            if (!message.isNullOrBlank()) {

                Snackbar.make(
                    binding.root,
                    "Gagal menyimpan: $message",
                    Snackbar.LENGTH_LONG
                ).show()

                viewModel.clearError()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_TANGGAL_PINJAM, tanggalPinjamMillis)
        outState.putLong(KEY_TANGGAL_KEMBALI, tanggalKembaliMillis)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
