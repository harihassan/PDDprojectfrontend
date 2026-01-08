package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OnboardingTwoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_two)

        // Next button → Onboarding Three
        val nextButton = findViewById<Button>(R.id.btnNext)
        nextButton.setOnClickListener {
            startActivity(Intent(this, OnboardingThreeActivity::class.java))
            finish()
        }

        // ✅ Skip → Login
        val skipText = findViewById<TextView>(R.id.skipText)
        if (skipText == null) {
            android.util.Log.e("OnboardingTwo", "skipText is NULL - layout failed!")
            return
        }
        android.util.Log.d("OnboardingTwo", "skipText found, setting listener")
        skipText.setOnClickListener {
            android.util.Log.d("OnboardingTwo", "SKIP CLICKED!")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }


    }
}
