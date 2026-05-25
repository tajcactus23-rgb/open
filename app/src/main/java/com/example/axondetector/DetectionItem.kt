package com.example.axondetector

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DetectionItem(
    val timestamp: Long,
    val deviceName: String,
    val macAddress: String,
    val rssi: Int,
    val distance: Double
) : Parcelable