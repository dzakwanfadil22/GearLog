package com.example.gearlog.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gearlog.R
import com.example.gearlog.databinding.FragmentRentalListBinding
import com.example.gearlog.viewmodel.RentalViewModel
import com.example.gearlog.viewmodel.RentalViewModelFactory
import com.example.gearlog.worker.WorkScheduler
import com.google.android.material.snackbar.Snackbar

class RentalListFragment : Fragment() {

    private var _binding: FragmentRentalListBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RentalViewModel
    private lateinit var rentalAdapter: RentalAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRentalListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(
            requireActivity(),
            RentalViewModelFactory(requireActivity().application)
        )[RentalViewModel::class.java]

        rentalAdapter = RentalAdapter { rental ->
            val bundle = Bundle().apply { putInt("rentalId", rental.id) }
            findNavController().navigate(
                R.id.action_rentalListFragment_to_detailFragment,
                bundle
            )
        }

        binding.rvRentals.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = rentalAdapter
        }

        val currentFilter = viewModel.getSelectedRentalFilter()
        binding.chipAll.isChecked = currentFilter == "SEMUA"
        binding.chipActive.isChecked = currentFilter == "BERJALAN"
        binding.chipCompleted.isChecked = currentFilter == "DIKEMBALIKAN"

        binding.chipAll.setOnClickListener { changeFilter("SEMUA") }
        binding.chipActive.setOnClickListener { changeFilter("BERJALAN") }
        binding.chipCompleted.setOnClickListener { changeFilter("DIKEMBALIKAN") }

        binding.btnAddRental.setOnClickListener {
            findNavController().navigate(R.id.action_rentalListFragment_to_formFragment)
        }

        binding.btnTestWorker.setOnClickListener {
            WorkScheduler.runTest(requireContext())
            Snackbar.make(
                binding.root,
                "Pengujian pengingat telah dijadwalkan.",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        observeData()
    }

    private fun observeData() {
        binding.progressBar.visibility = View.VISIBLE

        viewModel.allRentals.observe(viewLifecycleOwner) { rentals ->
            binding.progressBar.visibility = View.GONE
            binding.tvTotal.text = "Total transaksi: ${rentals.size}"
        }

        viewModel.filteredRentals.observe(viewLifecycleOwner) { filtered ->
            rentalAdapter.submitList(filtered)
            binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            binding.tvEmpty.text = if (viewModel.allRentals.value.isNullOrEmpty()) {
                "Belum ada transaksi penyewaan."
            } else {
                "Tidak ada transaksi pada kategori ini."
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                binding.tvError.text = "Terjadi kesalahan: $message"
                binding.tvError.visibility = View.VISIBLE
                viewModel.clearError()
            }
        }
    }

    private fun changeFilter(filter: String) {
        viewModel.setRentalFilter(filter)
        binding.chipAll.isChecked = filter == "SEMUA"
        binding.chipActive.isChecked = filter == "BERJALAN"
        binding.chipCompleted.isChecked = filter == "DIKEMBALIKAN"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
