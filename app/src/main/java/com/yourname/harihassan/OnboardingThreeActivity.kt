package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OnboardingThreeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_three)

        // Next Button -> Onboarding Four
        val btnNextThree = findViewById<Button>(R.id.btnNextThree)
        btnNextThree.setOnClickListener {
            startActivity(Intent(this, OnboardingFourActivity::class.java))
        }

        // Skip Button -> Login (Accessing directly)
        val skipButton = findViewById<TextView>(R.id.skipText)
        skipButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            // clear task to prevent going back to onboarding
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
