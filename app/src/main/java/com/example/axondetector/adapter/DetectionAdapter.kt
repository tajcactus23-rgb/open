package com.example.axondetector.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.axondetector.databinding.ItemDetectionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetectionAdapter : ListAdapter<com.example.axondetector.DetectionItem, DetectionAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDetectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemDetectionBinding) : RecyclerView.ViewHolder(binding.root) {
        private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

        fun bind(item: com.example.axondetector.DetectionItem) {
            binding.tvTime.text = timeFormat.format(Date(item.timestamp))
            binding.tvName.text = item.deviceName
            binding.tvMac.text = "MAC: ${item.macAddress}"
            binding.tvRssi.text = "RSSI: ${item.rssi} dBm"
            binding.tvDistance.text = "Est. ${String.format(Locale.getDefault(), "%.2f", item.distance)}m"
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<com.example.axondetector.DetectionItem>() {
        override fun areItemsTheSame(oldItem: com.example.axondetector.DetectionItem, newItem: com.example.axondetector.DetectionItem): Boolean {
            return oldItem.macAddress == newItem.macAddress && oldItem.timestamp == newItem.timestamp
        }

        override fun areContentsTheSame(oldItem: com.example.axondetector.DetectionItem, newItem: com.example.axondetector.DetectionItem): Boolean {
            return oldItem == newItem
        }
    }
}