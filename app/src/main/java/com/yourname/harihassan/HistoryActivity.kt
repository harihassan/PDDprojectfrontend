package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class HistoryActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private var currentFilter = "All"
    
    private var allAssessments = mutableListOf<Assessment>()
    private lateinit var requestQueue: com.android.volley.RequestQueue
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        
        requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        
        // Back button - Navigate to home dashboard
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        
        // Download button - Navigate to report download
        findViewById<ImageView>(R.id.btnDownload)?.setOnClickListener {
            startActivity(Intent(this, ReportDownloadActivity::class.java))
        }


        // Filter buttons
        val btnAll = findViewById<MaterialButton>(R.id.btnAll)
        val btnToday = findViewById<MaterialButton>(R.id.btnToday)
        
        // RecyclerView setup
        recyclerView = findViewById(R.id.recyclerViewHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        // Set initial filter selection
        updateFilterSelection(btnAll, btnToday)
        
        // fetchHistoryFromNetwork() // Removed from here to avoid double fetch
        
        // Filter click listeners (Now instantaneous local filtering)
        btnAll.setOnClickListener {
            if (currentFilter != "All") {
                currentFilter = "All"
                updateFilterSelection(btnAll, btnToday)
                applyLocalFilter()
            }
        }
        
        btnToday.setOnClickListener {
            if (currentFilter != "Today") {
                currentFilter = "Today"
                updateFilterSelection(btnAll, btnToday)
                applyLocalFilter()
            }
        }
        
        // Bottom Navigation
        findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_performance
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        val intent = Intent(this@HistoryActivity, HomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_performance -> true
                    R.id.nav_profile -> {
                        val intent = Intent(this@HistoryActivity, ProfileActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    else -> false
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Always refresh from network when screen becomes visible to show latest results
        fetchHistoryFromNetwork()
    }

    private fun updateFilterSelection(btnAll: MaterialButton, btnToday: MaterialButton) {
        // Reset all buttons to outline style
        listOf(btnAll, btnToday).forEach { btn ->
            btn.backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(android.R.color.transparent))
            btn.setTextColor(getColor(R.color.gray))
            btn.strokeColor = android.content.res.ColorStateList.valueOf(getColor(R.color.light_gray))
            btn.strokeWidth = 2
        }
        
        // Highlight selected button with orange background
        val selectedBtn = if (currentFilter == "Today") btnToday else btnAll
        
        selectedBtn.backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.orange))
        selectedBtn.setTextColor(getColor(android.R.color.white))
        selectedBtn.strokeWidth = 0
    }
    
    private fun fetchHistoryFromNetwork() {
        val sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber()
        if (phoneNumber == null) return

        val encodedPhone = java.net.URLEncoder.encode(phoneNumber, "UTF-8")
        val url = "${NetworkConfig.GET_HISTORY_URL}?phone_number=$encodedPhone"
        android.util.Log.d("HISTORY_DEBUG", "Fetching from: $url")

        val stringRequest = com.android.volley.toolbox.StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                android.util.Log.d("HISTORY_DEBUG", "Raw Response: $response")
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        allAssessments.clear()

                        for (i in 0 until dataArray.length()) {
                            val obj = dataArray.getJSONObject(i)
                            val pushups = obj.optInt("pushup_count", 0)
                            val squats = obj.optInt("squat_count", 0)
                            val jumps = obj.optInt("jump_count", 0)
                            val situps = obj.optInt("situp_count", 0)
                            val duration = obj.optInt("duration_seconds", 0)
                            val accuracy = obj.optInt("accuracy_percentage", 0)
                            val dateStr = obj.optString("created_at", "Unknown Date")

                            val category = when {
                                pushups > 0 -> "Push-Ups"
                                situps > 0 -> "Sit-Ups"
                                squats > 0 -> "Squats"
                                jumps > 0 -> "Jumps"
                                else -> "Other"
                            }

                            val mainExercise = when (category) {
                                "Push-Ups" -> "Push-up Workout"
                                "Sit-Ups" -> "Sit-up Session"
                                "Squats" -> "Squat Session"
                                "Jumps" -> "Jump Test"
                                else -> "AI Assessment"
                            }

                            val icon = when (category) {
                                "Push-Ups" -> R.drawable.ic_pushup
                                "Sit-Ups" -> R.drawable.ic_situp
                                "Squats" -> R.drawable.ic_situp
                                "Jumps" -> R.drawable.ic_jump
                                else -> R.drawable.ic_accuracy
                            }

                            val details = "${pushups+squats+jumps+situps} Reps • ${duration}s"
                            val status = if (accuracy > 80) "Good" else "Improve"

                            allAssessments.add(
                                Assessment(
                                    mainExercise,
                                    dateStr,
                                    details,
                                    "$accuracy%",
                                    status,
                                    category,
                                    icon,
                                    pushups,
                                    squats,
                                    jumps,
                                    situps,
                                    duration,
                                    accuracy
                                )
                            )
                        }
                        applyLocalFilter()
                        
                        val totalTests = allAssessments.size
                        findViewById<android.widget.TextView>(R.id.tvTotalTests)?.text = totalTests.toString()
                        
                        val avgAccuracy = if (totalTests > 0) {
                            allAssessments.map { it.accuracy }.average().toInt()
                        } else 0
                        findViewById<android.widget.TextView>(R.id.tvAvgPerformance)?.text = "$avgAccuracy%"
                        
                        val userId = jsonResponse.optString("userId", "Unknown")
                        android.widget.Toast.makeText(this, "Success! User ID: $userId, Records: ${allAssessments.size}", android.widget.Toast.LENGTH_LONG).show()
                    } else {
                        val msg = jsonResponse.optString("message", "Unknown error")
                        android.util.Log.e("HISTORY_DEBUG", "Server error: $msg")
                        android.widget.Toast.makeText(this, "Server Error: $msg", android.widget.Toast.LENGTH_LONG).show()
                        loadMockData()
                    }
                } catch (e: Exception) { 
                    android.util.Log.e("HISTORY_DEBUG", "Parse error: ${e.message}")
                    android.widget.Toast.makeText(this, "Data Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                    loadMockData()
                }
            },
            { error ->
                var errorMsg = when {
                    error is com.android.volley.TimeoutError -> "Timeout: Server is too slow"
                    error is com.android.volley.NoConnectionError -> "No Connection: Check your WiFi/IP"
                    error is com.android.volley.NetworkError -> "Network Error: Cannot reach server"
                    error is com.android.volley.ServerError -> "Server Error (500)"
                    else -> "Connection Error: ${error.message}"
                }
                
                error.networkResponse?.data?.let {
                    val body = String(it, Charsets.UTF_8)
                    try {
                        val json = org.json.JSONObject(body)
                        val serverMsg = json.optString("message")
                        if (serverMsg.isNotEmpty()) errorMsg = "Server says: $serverMsg"
                    } catch (e: Exception) {
                        // If not JSON, show the first 500 chars of the raw body in a Dialog
                        val rawPreview = if (body.length > 500) body.substring(0, 500) else body
                        showMessageDialog("Server Error Trace", "The server crashed with this message:\n\n$rawPreview")
                        errorMsg = "Server Error (See Dialog)"
                    }
                }

                android.util.Log.e("HISTORY_DEBUG", "Network Error: $errorMsg")
                if (!errorMsg.contains("See Dialog")) {
                    android.widget.Toast.makeText(this, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                }
                loadMockData()
            }
        )
        requestQueue.add(stringRequest)
    }

    private fun showMessageDialog(title: String, message: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun applyLocalFilter() {
        val filteredList = if (currentFilter == "All") {
            allAssessments
        } else if (currentFilter == "Today") {
            allAssessments.filter { isToday(it.date) }
        } else {
            allAssessments
        }
        
        val tvNoHistory = findViewById<android.widget.TextView>(R.id.tvNoHistory)
        if (filteredList.isEmpty()) {
            tvNoHistory.visibility = android.view.View.VISIBLE
        } else {
            tvNoHistory.visibility = android.view.View.GONE
        }
        
        adapter = HistoryAdapter(filteredList)
        recyclerView.adapter = adapter
    }

    private fun isToday(dateStr: String): Boolean {
        try {
            val formats = listOf(
                java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()),
                java.text.SimpleDateFormat("MMM dd, h:mm a", java.util.Locale.getDefault()),
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            )
            val todaySdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val today = todaySdf.format(java.util.Date())
            
            for (sdf in formats) {
                try {
                    val date = sdf.parse(dateStr)
                    if (date != null) {
                        if (todaySdf.format(date) == today) return true
                    }
                } catch (e: Exception) {
                    // Continue to next format
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }



    private fun loadMockData() {
        allAssessments.clear()
        allAssessments.addAll(listOf(
            Assessment("Push-up Assessment", "Oct 24, 2:30 PM", "42 Reps", "94%", "Good", "Push-Ups", R.drawable.ic_pushup),
            Assessment("Squat Challenge", "Oct 22, 10:15 AM", "35 Reps", "88%", "Good", "Squats", R.drawable.ic_situp),
            Assessment("Vertical Jump", "Oct 18, 4:45 PM", "28 inches", "76%", "Improve", "Jumps", R.drawable.ic_jump)
        ))
        applyLocalFilter()
        findViewById<android.widget.TextView>(R.id.tvTotalTests)?.text = allAssessments.size.toString()
        
        val avgAccuracy = if (allAssessments.isNotEmpty()) {
            allAssessments.map { it.accuracy }.average().toInt()
        } else 0
        findViewById<android.widget.TextView>(R.id.tvAvgPerformance)?.text = "$avgAccuracy%"
    }
}

data class Assessment(
    val title: String,
    val date: String,
    val details: String,
    val score: String,
    val status: String,
    val category: String,
    val iconRes: Int,
    val pushups: Int = 0,
    val squats: Int = 0,
    val jumps: Int = 0,
    val situps: Int = 0,
    val duration: Int = 0,
    val accuracy: Int = 0
)
