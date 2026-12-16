package com.example.gearlog.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gearlog.data.local.RentalEntity
import com.example.gearlog.databinding.ItemRentalBinding
import com.example.gearlog.util.DateFormatter
import java.text.NumberFormat
import java.util.Locale

class RentalAdapter(
    private val onClick: (RentalEntity) -> Unit
) : ListAdapter<RentalEntity, RentalAdapter.RentalViewHolder>(DIFF_CALLBACK) {

    class RentalViewHolder(
        private val binding: ItemRentalBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(rental: RentalEntity, onClick: (RentalEntity) -> Unit) {
            binding.tvNamaBarang.text = rental.namaBarang
            if (!rental.imageUri.isNullOrBlank()) {
                try {
                    binding.ivRentalImage.setImageURI(Uri.parse(rental.imageUri))
                    binding.tvRentalImagePlaceholder.visibility = View.GONE
                } catch (_: Exception) {
                    binding.ivRentalImage.setImageResource(android.R.drawable.ic_menu_gallery)
                    binding.tvRentalImagePlaceholder.visibility = View.VISIBLE
                }
            } else {
                binding.ivRentalImage.setImageDrawable(null)
                binding.tvRentalImagePlaceholder.visibility = View.VISIBLE
            }
            binding.tvNamaPenyewa.text = "Penyewa: ${rental.namaPenyewa}"
            binding.tvTanggal.text = "Kembali: ${DateFormatter.format(rental.tanggalKembaliRencana)}"
            val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
            binding.tvBiayaSewa.text = "Rp${formatter.format(rental.biayaSewa)}/hari"

            val isActive = rental.status == "BERJALAN"
            binding.tvStatus.text = if (isActive) "Aktif" else "Selesai"
            binding.tvStatus.setTextColor(
                binding.root.context.getColor(
                    if (isActive) com.example.gearlog.R.color.brand_green
                    else com.example.gearlog.R.color.text_muted
                )
            )
            binding.root.setOnClickListener { onClick(rental) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RentalViewHolder {
        val binding = ItemRentalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RentalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RentalViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<RentalEntity>() {
            override fun areItemsTheSame(oldItem: RentalEntity, newItem: RentalEntity) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: RentalEntity, newItem: RentalEntity) =
                oldItem == newItem
        }
    }
}
