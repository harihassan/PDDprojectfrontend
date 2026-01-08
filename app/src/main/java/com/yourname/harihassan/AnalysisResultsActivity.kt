package com.yourname.harihassan

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class AnalysisResultsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_results)

        // Receive Data
        val pushupCount = intent.getIntExtra("PUSHUP_COUNT", 0)
        val squatCount = intent.getIntExtra("SQUAT_COUNT", 0)
        val jumpCount = intent.getIntExtra("JUMP_COUNT", 0)
        val situpCount = intent.getIntExtra("SITUP_COUNT", 0)
        val durationMs = intent.getLongExtra("DURATION_MS", 0L)
        val validFrames = intent.getIntExtra("VALID_FRAMES", 0)
        val isHistory = intent.getBooleanExtra("IS_HISTORY", false)
        
        val durationSec = durationMs / 1000
        val totalReps = pushupCount + squatCount + jumpCount + situpCount
        val calories = (totalReps * 0.5).toInt()
        val accuracy = minOf(99, validFrames * 4)
        
        // Calculate RPM (Reps Per Minute)
        val rpm = if (durationMs > 0) {
            (totalReps.toFloat() / (durationMs.toFloat() / 60000.0f))
        } else 0.0f

        // Bind Views
        findViewById<android.widget.TextView>(R.id.tvPushupCount)?.text = pushupCount.toString()
        findViewById<android.widget.TextView>(R.id.tvSquatCount)?.text = squatCount.toString()
        findViewById<android.widget.TextView>(R.id.tvJumpCount)?.text = jumpCount.toString()
        findViewById<android.widget.TextView>(R.id.tvDuration)?.text = String.format("%02d:%02d", (durationSec / 60).toInt(), (durationSec % 60).toInt())
        findViewById<android.widget.TextView>(R.id.tvCalories)?.text = "~$calories kcal"
        findViewById<android.widget.TextView>(R.id.tvAccuracyText)?.text = "$accuracy%"
        
        val feedbackText = findViewById<android.widget.TextView>(R.id.tvAIFeedback)
        feedbackText?.text = getVariedFeedback(totalReps)

        // Navigation
        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener { finish() }
        
        findViewById<android.view.View>(R.id.btnDone)?.setOnClickListener {
            val homeIntent = android.content.Intent(this, HomeActivity::class.java)
            homeIntent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(homeIntent)
            finish()
        }

        if (isHistory) {
            findViewById<android.view.View>(R.id.btnViewHistory)?.visibility = android.view.View.GONE
        } else {
            findViewById<android.view.View>(R.id.btnViewHistory)?.setOnClickListener {
                val historyIntent = android.content.Intent(this, HistoryActivity::class.java)
                startActivity(historyIntent)
            }
        }
        
        // Auto Save to Backend
        if (!isHistory) {
            val sessionManager = SessionManager(this)
            val phoneNumber = sessionManager.getPhoneNumber()
            if (phoneNumber != null) {
                saveResultsToBackend(phoneNumber, pushupCount, squatCount, jumpCount, situpCount, durationSec.toInt(), accuracy)
            } else {
                android.widget.Toast.makeText(this, "Save Failed: You are not logged in (Session Expired)", android.widget.Toast.LENGTH_LONG).show()
                android.util.Log.e("SAVE_ERROR", "Phone number is null in SessionManager")
            }
        }
    }

    private fun saveResultsToBackend(phone: String, pushups: Int, squats: Int, jumps: Int, situps: Int, duration: Int, accuracy: Int) {
        val url = NetworkConfig.SAVE_RESULTS_URL
        val queue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        
        android.util.Log.d("SAVE_DEBUG", "Saving to: $url for phone: $phone")

        val stringRequest = object : com.android.volley.toolbox.StringRequest(
            Method.POST, url,
            com.android.volley.Response.Listener { response ->
                android.util.Log.d("SAVE_DEBUG", "Server response: $response")
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        android.widget.Toast.makeText(this, "✅ Results saved to Cloud!", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        val msg = jsonResponse.optString("message", "Unknown error")
                        android.widget.Toast.makeText(this, "❌ Save failed: $msg", android.widget.Toast.LENGTH_LONG).show()
                        android.util.Log.e("SAVE_ERROR", "Server returned error: $msg")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    android.widget.Toast.makeText(this@AnalysisResultsActivity, "❌ Server Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                    android.util.Log.e("SAVE_ERROR", "JSON Parse error: ${e.message}. Raw: $response")
                }
            },
            com.android.volley.Response.ErrorListener { error ->
                val responseMsg = error.networkResponse?.data?.let { String(it) } ?: "No server response"
                val errorMsg = when {
                    error is com.android.volley.NoConnectionError -> "No Connection (Check WiFi/IP: ${NetworkConfig.BASE_URL})"
                    error is com.android.volley.TimeoutError -> "Server Timeout (Slow response)"
                    else -> "Connection Error: ${error.message}"
                }
                android.widget.Toast.makeText(this, "❌ Network Error: $errorMsg", android.widget.Toast.LENGTH_LONG).show()
                android.util.Log.e("SAVE_ERROR", "$errorMsg. Body: $responseMsg")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["phone_number"] = phone
                params["pushups"] = pushups.toString()
                params["squats"] = squats.toString()
                params["jumps"] = jumps.toString()
                params["situps"] = situps.toString()
                params["duration"] = duration.toString()
                params["accuracy"] = accuracy.toString()
                return params
            }
        }
        queue.add(stringRequest)
    }

    private fun getVariedFeedback(totalReps: Int): String {
        val highPerformance = listOf(
            "Incredible stamina! You're crushing your fitness goals.",
            "Outstanding performance! Your consistency is paying off.",
            "Beast mode activated! That was an intense session.",
            "Top-tier effort! You're getting stronger every day.",
            "Phenomenal work! Keep pushing your limits."
        )
        
        val mediumPerformance = listOf(
            "Great job! You're making steady progress.",
            "Solid workout! Keep building that momentum.",
            "Good effort! Try to push a little harder next time.",
            "Well done! Consistency is key to success.",
            "Nice work! You're on the right track."
        )
        
        val startPerformance = listOf(
            "Good start! Every rep counts towards your goal.",
            "Keep showing up! The first step is always the hardest.",
            "Nice attempt! Focus on form and steady improvement.",
            "You did it! Building a habit takes time, keep going.",
            "Solid effort! Aim for a few more reps in the next session."
        )
        
        val feedbackList = when {
            totalReps > 20 -> highPerformance
            totalReps > 10 -> mediumPerformance
            else -> startPerformance
        }
        
        return feedbackList.random()
    }
}
