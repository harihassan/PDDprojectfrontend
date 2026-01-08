package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OnboardingOneActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_one)
 
        // Session Check
        val sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
 
        // ✅ This is the line you asked to add
        val startJourneyBtn = findViewById<Button>(R.id.btnStartJourney)

        // Button click → move to next screen
        startJourneyBtn.setOnClickListener {
            startActivity(Intent(this, OnboardingTwoActivity::class.java))
        }
    }
}
