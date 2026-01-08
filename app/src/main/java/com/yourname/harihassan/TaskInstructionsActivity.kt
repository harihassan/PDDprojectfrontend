package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class TaskInstructionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_instructions)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnStartTest = findViewById<Button>(R.id.btnStartTestResult)

        btnBack.setOnClickListener {
            finish()
        }

        btnStartTest.setOnClickListener {
            // Navigate to the Start Test (Results intro) Activity
            startActivity(Intent(this, StartTestActivity::class.java))
            // Keeping navigation stack open
        }
    }
}
