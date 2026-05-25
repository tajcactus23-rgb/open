package com.example.axondetector

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.axondetector.adapter.DetectionAdapter
import com.example.axondetector.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = DetectionAdapter()

    private val r92niPhiXyTfhKKzMV5xjM8W1cAd8GN13p = r92niPhiXyTfhKKzMV5xjM8W1cAd8GN13p(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            startScanning()
        } else {
            Toast.makeText(this, "Permissions required for BLE scanning", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.startButton.setOnClickListener {
            if (checkPermissions()) {
                startScanning()
            } else {
                requestPermissions()
            }
        }

        binding.stopButton.setOnClickListener {
            stopService(Intent(this, BleScanService::class.java))
            binding.statusText.text = "Status: Stopped"
        }

        binding.scanModeToggle.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(
                this,
                if (isChecked) "Aggressive Mode" else "Balanced Mode",
                Toast.LENGTH_SHORT
            ).show()
        }

        val exportButton = androidx.appcompat.widget.AppCompatButton(this).apply {
            text = "Export Log"
            setOnClickListener { exportLog() }
        }
        binding.root.addView(exportButton, android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 })
    }

    private fun checkPermissions(): Boolean {
        val permissions = listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
        return permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        val perms = arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
        r92niPhiXyTfhKKzMV5xjM8W1cAd8GN13p.launch(perms)
    }

    private fun startScanning() {
        val intent = Intent(this, BleScanService::class.java)
        ContextCompat.startForegroundService(this, intent)
        binding.statusText.text = "Status: Scanning (Aggressive)"
    }

    private fun exportLog() {
        val logFile = File(getExternalFilesDir(null), "axon_detections.log")
        if (logFile.exists()) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, android.net.Uri.fromFile(logFile))
                putExtra(Intent.EXTRA_SUBJECT, "Axon Detections Log")
            }
            startActivity(Intent.createChooser(shareIntent, "Export Log"))
        } else {
            Toast.makeText(this, "No log file yet", Toast.LENGTH_SHORT).show()
        }
    }
}