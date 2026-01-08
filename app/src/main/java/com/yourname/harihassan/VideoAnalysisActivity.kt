package com.yourname.harihassan

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import android.content.Intent

class VideoAnalysisActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ MUST be first
        setContentView(R.layout.activity_video_analysis)

        // ✅ Updated IDs from redesigned activity_video_analysis.xml
        val tvMainExerciseType = findViewById<TextView?>(R.id.tvMainExerciseType)
        val tvMainCountValue = findViewById<TextView?>(R.id.tvMainCountValue)
        val tvMainAccuracy = findViewById<TextView?>(R.id.tvMainAccuracy)
        val tvMainTime = findViewById<TextView?>(R.id.tvMainTime)
        val tvMainRPM = findViewById<TextView?>(R.id.tvMainRPM)
        val tvMainCalories = findViewById<TextView?>(R.id.tvMainCalories)
        val tvAIFeedback = findViewById<TextView?>(R.id.tvAIFeedback)

        tvMainExerciseType?.text = "Pushup Analysis"

        val resultJson = intent.getStringExtra("RESULT_DATA")

        // Default values
        if (resultJson.isNullOrEmpty()) {
            tvMainCountValue?.text = "0"
            tvMainAccuracy?.text = "0%"
            return
        }

        val result = Gson().fromJson(resultJson, AnalysisResult::class.java)

        // Map data to new UI elements
        tvMainCountValue?.text = result.reps.toString()
        tvMainAccuracy?.text = "${result.accuracy}%"
        
        // Display new metrics
        val minutes = (result.durationMs / 1000) / 60
        val seconds = (result.durationMs / 1000) % 60
        tvMainTime?.text = String.format("%02d:%02d", minutes, seconds)
        tvMainRPM?.text = String.format("%.1f", result.repsPerMin)
        tvMainCalories?.text = String.format("%.0f", result.calories)

        // Final Score or Feedback
        tvAIFeedback?.text = "Analysis complete! Your score: ${result.finalScore}. Keep it up!"

        // ✅ Navigation Listeners
        findViewById<ImageButton>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnBackToHome)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnViewHistory)?.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // ✅ Auto Save to Backend
        val sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber()
        if (phoneNumber != null) {
            saveResultsToBackend(
                phoneNumber,
                result.reps,
                0, // Squats (not in this flow)
                0, // Jumps
                0, // Situps
                (result.durationMs / 1000).toInt(), // Duration
                result.accuracy
            )
        }
    }

    private fun saveResultsToBackend(phone: String, pushups: Int, squats: Int, jumps: Int, situps: Int, duration: Int, accuracy: Int) {
        val url = NetworkConfig.SAVE_RESULTS_URL
        val queue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        
        android.util.Log.d("SAVE_DEBUG", "Saving to: $url for phone: $phone")

        val stringRequest = object : com.android.volley.toolbox.StringRequest(
            Method.POST, url,
            com.android.volley.Response.Listener { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        android.widget.Toast.makeText(this, "✅ Results saved to Cloud!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SAVE_ERROR", "Error: ${e.message}")
                }
            },
            com.android.volley.Response.ErrorListener { error ->
                android.util.Log.e("SAVE_ERROR", "Network error: ${error.message}")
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
}

/**
 * Keeping this here avoids package/import issues
 */
data class AnalysisResult(
    val reps: Int,
    val validReps: Int,
    val accuracy: Int,
    val consistency: Int,
    val fakeScore: Int,
    val finalScore: Int,
    val durationMs: Long,
    val calories: Float,
    val repsPerMin: Float
)
