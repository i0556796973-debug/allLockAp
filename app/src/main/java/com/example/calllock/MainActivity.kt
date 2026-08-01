package com.example.calllock

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnLockNow = findViewById<Button>(R.id.btnLockNow)
        val btnEnableAccessibility = findViewById<Button>(R.id.btnEnableAccessibility)
        val btnRequestPermission = findViewById<Button>(R.id.btnRequestPermission)

        btnRequestPermission.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.READ_PHONE_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.READ_PHONE_STATE), 100
                )
            } else {
                Toast.makeText(this, "ההרשאה כבר מאושרת", Toast.LENGTH_SHORT).show()
            }
        }

        btnEnableAccessibility.setOnClickListener {
            Toast.makeText(
                this,
                "בעמוד הבא: חפש 'נעילה בשיחה' ברשימה והפעל אותו",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnLockNow.setOnClickListener {
            val service = CallLockAccessibilityService.instance
            if (service != null) {
                service.lockScreenNow()
            } else {
                Toast.makeText(
                    this,
                    "יש להפעיל קודם את שירות הנגישות (שלב 2)",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val accessibilityOn = CallLockAccessibilityService.instance != null
        val permOn = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        tvStatus.text = buildString {
            append("הרשאת מצב טלפון: ")
            append(if (permOn) "פעיל ✅" else "כבוי ❌")
            append("\n")
            append("שירות נגישות: ")
            append(if (accessibilityOn) "פעיל ✅" else "כבוי ❌")
        }
    }
}
