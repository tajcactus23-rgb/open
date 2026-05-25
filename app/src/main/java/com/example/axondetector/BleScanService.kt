package com.example.axondetector

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Parcelable
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BleScanService : Service() {

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            processScanResult(result)
        }

        override fun onBatchScanResults(results: List<ScanResult>) {
            results.forEach { processScanResult(it) }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE scan failed with error code: $errorCode")
        }
    }

    override fun onCreate() {
        super.onCreate()
        val bluetoothManager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
        bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        startBleScan()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopBleScan()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "BLE Scanning Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when BLE scanning is active"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Axon Detector")
            .setContentText("Scanning for BLE devices...")
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startBleScan() {
        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setReportDelay(0)
            .build()
        bluetoothLeScanner?.startScan(null, scanSettings, scanCallback)
        Log.d(TAG, "BLE scan started")
    }

    private fun stopBleScan() {
        bluetoothLeScanner?.stopScan(scanCallback)
        Log.d(TAG, "BLE scan stopped")
    }

    private fun processScanResult(result: ScanResult) {
        val device = result.device
        val rssi = result.rssi
        val name = device.name ?: "Unknown Device"
        val macAddress = device.address
        val timestamp = System.currentTimeMillis()
        
        // Calculate estimated distance using RSSI
        val txPower = -59 // Typical BLE TX power at 1 meter
        val distance = if (rssi != 0) {
            val ratio = rssi / txPower.toDouble()
            if (ratio < 1.0) {
                Math.pow(ratio, 10.0)
            } else {
                (0.89976) * Math.pow(ratio, 7.7095) + 0.111
            }
        } else {
            -1.0
        }

        // Log to file
        logToFile(timestamp, name, macAddress, rssi, distance)
    }

    private fun logToFile(timestamp: Long, name: String, mac: String, rssi: Int, distance: Double) {
        try {
            val logFile = File(getExternalFilesDir(null), "axon_detections.log")
            val entry = "${dateFormat.format(Date(timestamp))}|${name}|${mac}|${rssi}|${String.format(Locale.getDefault(), "%.2f", distance)}m\n"
            FileWriter(logFile, true).use { writer ->
                writer.write(entry)
            }
            Log.d(TAG, "Logged: $entry")
        } catch (e: Exception) {
            Log.e(TAG, "Error writing to log file", e)
        }
    }

    companion object {
        private const val TAG = "BleScanService"
        private const val CHANNEL_ID = "ble_scanning_channel"
        private const val NOTIFICATION_ID = 1
    }
}