package com.example.gearlog.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.gearlog.databinding.FragmentDetailBinding
import com.example.gearlog.util.DateFormatter
import com.example.gearlog.viewmodel.RentalViewModel
import com.example.gearlog.viewmodel.RentalViewModelFactory
import com.google.android.material.snackbar.Snackbar

class RentalDetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: RentalViewModel

    private var rentalId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentDetailBinding.inflate(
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

        rentalId = requireArguments().getInt("rentalId")

        setupSpinner()
        observeDetail()
        setupReturnButton()
        observeResult()
    }

    private fun setupSpinner() {

        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            com.example.gearlog.R.array.return_conditions,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spKondisiKembali.adapter = adapter
    }

    private fun observeDetail() {

        viewModel.getRentalById(rentalId)
            .observe(viewLifecycleOwner) { rental ->

                if (rental == null) {
                    return@observe
                }

                binding.tvNamaBarang.text =
                    "Barang: ${rental.namaBarang}"

                binding.tvNamaPenyewa.text =
                    "Penyewa: ${rental.namaPenyewa}"

                binding.tvTanggalPinjam.text =
                    "Tanggal pinjam: ${DateFormatter.format(rental.tanggalPinjam)}"

                binding.tvTanggalKembali.text =
                    "Tanggal kembali: ${DateFormatter.format(rental.tanggalKembaliRencana)}"

                binding.tvBiayaSewa.text =
                    "Biaya sewa: Rp ${rental.biayaSewa}"

                binding.tvDeposit.text =
                    "Deposit: Rp ${rental.deposit}"

                binding.tvKondisiAwal.text =
                    "Kondisi awal: ${rental.kondisiAwal}"

                binding.tvStatus.text =
                    "Status: ${if (rental.status == "BERJALAN") {
                        "Sedang Berjalan"
                    } else {
                        "Dikembalikan"
                    }}"

                if (rental.status == "DIKEMBALIKAN") {

                    binding.spKondisiKembali.visibility = View.GONE
                    binding.etCatatanKembali.visibility = View.GONE
                    binding.btnMarkReturned.visibility = View.GONE

                    binding.tvKondisiKembali.visibility = View.VISIBLE

                    binding.tvKondisiKembali.text =
                        "Kondisi kembali: ${rental.kondisiKembali}\n" +
                                "Catatan: ${rental.catatanKembali}"

                } else {

                    binding.spKondisiKembali.visibility = View.VISIBLE
                    binding.etCatatanKembali.visibility = View.VISIBLE
                    binding.btnMarkReturned.visibility = View.VISIBLE

                    binding.tvKondisiKembali.visibility = View.GONE
                }
            }
    }

    private fun setupReturnButton() {

        binding.btnMarkReturned.setOnClickListener {

            val condition =
                binding.spKondisiKembali.selectedItem.toString()

            val note =
                binding.etCatatanKembali.text.toString().trim()

            viewModel.markReturned(
                rentalId,
                condition,
                note
            )
        }
    }

    private fun observeResult() {

        viewModel.operationSuccess.observe(viewLifecycleOwner) {

            if (it == true) {

                viewModel.clearOperationState()

                Toast.makeText(
                    requireContext(),
                    "Barang berhasil dikembalikan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->

            if (!message.isNullOrBlank()) {

                Snackbar.make(
                    binding.root,
                    "Gagal memperbarui: $message",
                    Snackbar.LENGTH_LONG
                ).show()

                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
