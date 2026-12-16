package com.example.gearlog.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.gearlog.R
import com.example.gearlog.databinding.FragmentHomeBinding
import com.example.gearlog.viewmodel.RentalViewModel
import com.example.gearlog.viewmodel.RentalViewModelFactory
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RentalViewModel
    private lateinit var gearAdapter: GearAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(
            requireActivity(),
            RentalViewModelFactory(requireActivity().application)
        )[RentalViewModel::class.java]

        setupCategories()
        setupCatalog()
        observeData()

        binding.btnAddGear.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_gearFormFragment)
        }

        binding.btnViewRentals.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_rentalListFragment)
        }
    }

    private fun setupCategories() {
        val categories = listOf("Semua", "Kamera", "Camping", "Tripod", "Audio", "Lighting", "Lainnya")
        binding.categoryGroup.removeAllViews()

        categories.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category
                isCheckable = true
                isChecked = category == viewModel.getSelectedCategory()
                setOnClickListener {
                    viewModel.setCategory(category)
                }
            }
            binding.categoryGroup.addView(chip)
        }
    }

    private fun setupCatalog() {
        gearAdapter = GearAdapter { item ->
            if (item.stock <= 0) {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "Stok barang ini sedang habis.",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            } else {
                val args = Bundle().apply {
                    putInt("gearItemId", item.id)
                    putString("gearName", item.name)
                    putLong("dailyRate", item.dailyRate)
                    putString("gearImageUri", item.imageUri)
                }
                findNavController().navigate(
                    R.id.action_homeFragment_to_formFragment,
                    args
                )
            }
        }

        binding.rvGearItems.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = gearAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun observeData() {
        binding.progressBar.visibility = View.VISIBLE

        viewModel.allGearItems.observe(viewLifecycleOwner) { items ->
            binding.progressBar.visibility = View.GONE
            binding.tvItemCount.text = "${items.size} barang terdaftar"
        }

        viewModel.filteredGearItems.observe(viewLifecycleOwner) { items ->
            gearAdapter.submitList(items)
            val selectedCategory = viewModel.getSelectedCategory()
            val totalItems = viewModel.allGearItems.value.orEmpty()
            binding.tvEmptyGear.text = if (totalItems.isEmpty()) {
                "Belum ada barang. Tekan + Tambah Barang untuk mulai membuat katalog."
            } else {
                "Belum ada barang dalam kategori $selectedCategory."
            }
            binding.tvEmptyGear.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
