package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class StartTestActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start_test)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnStart = findViewById<Button>(R.id.btnStartAssessment)

        btnBack.setOnClickListener {
            finish()
        }

        btnStart.setOnClickListener {
            // Navigate to the Pose Detection Activity (Camera)
            startActivity(Intent(this, PoseDetectionActivity::class.java))
            // We usually don't finish() here so user can come back
        }
    }
}
