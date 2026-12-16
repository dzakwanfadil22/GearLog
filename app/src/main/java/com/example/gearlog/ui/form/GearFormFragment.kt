package com.example.gearlog.ui.form

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.gearlog.data.local.GearItemEntity
import com.example.gearlog.databinding.FragmentGearFormBinding
import com.example.gearlog.viewmodel.RentalViewModel
import com.example.gearlog.viewmodel.RentalViewModelFactory
import com.google.android.material.snackbar.Snackbar

class GearFormFragment : Fragment() {

    private var _binding: FragmentGearFormBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RentalViewModel
    private var selectedImageUri: Uri? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Beberapa penyedia foto tidak memberikan izin persistable.
            }
            selectedImageUri = uri
            binding.ivPhotoPreview.setImageURI(uri)
            binding.tvPhotoPlaceholder.visibility = View.GONE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGearFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(
            requireActivity(),
            RentalViewModelFactory(requireActivity().application)
        )[RentalViewModel::class.java]
        viewModel.clearOperationState()

        val categories = listOf("Kamera", "Camping", "Tripod", "Audio", "Lighting", "Lainnya")
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spGearCategory.adapter = categoryAdapter

        binding.btnChoosePhoto.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        binding.btnSaveGear.setOnClickListener { saveGear() }
        observeResult()
    }

    private fun saveGear() {
        val name = binding.etGearName.text.toString().trim()
        val price = binding.etDailyRate.text.toString().toLongOrNull()
        val stock = binding.etGearStock.text.toString().toIntOrNull()
        val description = binding.etGearDescription.text.toString().trim()

        if (name.isEmpty()) {
            binding.etGearName.error = "Nama barang wajib diisi"
            return
        }
        if (price == null || price <= 0L) {
            binding.etDailyRate.error = "Masukkan harga sewa yang valid"
            return
        }
        if (stock == null || stock < 0) {
            binding.etGearStock.error = "Masukkan jumlah stok yang valid"
            return
        }

        val item = GearItemEntity(
            name = name,
            category = binding.spGearCategory.selectedItem.toString(),
            dailyRate = price,
            stock = stock,
            description = description,
            imageUri = selectedImageUri?.toString()
        )
        viewModel.addGearItem(item)
    }

    private fun observeResult() {
        viewModel.operationSuccess.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                viewModel.clearOperationState()
                Toast.makeText(requireContext(), "Barang berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, "Gagal menyimpan barang: $message", Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
