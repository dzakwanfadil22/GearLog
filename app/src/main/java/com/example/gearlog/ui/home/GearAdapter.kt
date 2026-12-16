package com.example.gearlog.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gearlog.R
import com.example.gearlog.data.local.GearItemEntity
import com.example.gearlog.databinding.ItemGearBinding
import java.text.NumberFormat
import java.util.Locale

class GearAdapter(
    private val onClick: (GearItemEntity) -> Unit
) : ListAdapter<GearItemEntity, GearAdapter.GearViewHolder>(DIFF_CALLBACK) {

    class GearViewHolder(
        private val binding: ItemGearBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GearItemEntity, onClick: (GearItemEntity) -> Unit) {
            binding.tvGearName.text = item.name
            binding.tvGearCategory.text = item.category
            binding.tvGearRate.text = "${formatRupiah(item.dailyRate)}/hari"
            binding.tvGearStock.text = if (item.stock > 0) {
                "Tersedia · ${item.stock} unit"
            } else {
                "Stok habis"
            }

            val imageUri = item.imageUri
            if (!imageUri.isNullOrBlank()) {
                try {
                    binding.ivGearImage.setImageURI(Uri.parse(imageUri))
                    binding.tvImagePlaceholder.visibility = View.GONE
                } catch (_: Exception) {
                    binding.ivGearImage.setImageResource(android.R.drawable.ic_menu_gallery)
                    binding.tvImagePlaceholder.visibility = View.VISIBLE
                }
            } else {
                binding.ivGearImage.setImageResource(android.R.color.transparent)
                binding.tvImagePlaceholder.visibility = View.VISIBLE
            }

            binding.root.setOnClickListener { onClick(item) }
        }

        private fun formatRupiah(value: Long): String {
            val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
            return "Rp${formatter.format(value)}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GearViewHolder {
        val binding = ItemGearBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GearViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GearViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<GearItemEntity>() {
            override fun areItemsTheSame(oldItem: GearItemEntity, newItem: GearItemEntity) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: GearItemEntity, newItem: GearItemEntity) =
                oldItem == newItem
        }
    }
}
