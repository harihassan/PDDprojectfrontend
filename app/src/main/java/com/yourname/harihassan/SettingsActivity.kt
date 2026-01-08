package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Back button
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Notifications
        findViewById<LinearLayout>(R.id.btnNotifications)?.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }

        // About
        findViewById<LinearLayout>(R.id.btnAbout)?.setOnClickListener {
            startActivity(Intent(this, HelpSupportActivity::class.java))
        }

        // Log Out
        findViewById<TextView>(R.id.btnLogout)?.setOnClickListener {
            Toast.makeText(this, "Logging Out...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
