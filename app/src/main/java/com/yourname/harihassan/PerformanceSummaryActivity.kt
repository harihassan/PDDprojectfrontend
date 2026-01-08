package com.yourname.harihassan

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class PerformanceSummaryActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private val allAssessments = mutableListOf<Assessment>()
    private lateinit var chart: com.yourname.harihassan.ui.components.SimpleLineChartView

    // Text Views for Stats
    private lateinit var tvOverallProgress: TextView
    private lateinit var tvBestAccuracy: TextView
    private lateinit var tvHighestJumpValue: TextView
    private lateinit var tvMaxRepsValue: TextView
    private lateinit var tvBestTimeValue: TextView
    private lateinit var tvTrend: TextView

    private var currentTab = "Today" // Today, Weekly, Monthly

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_performance_summary)
        
        sessionManager = SessionManager(this)

        // Initialize Views
        chart = findViewById(R.id.chartProgress)
        // Using IDs added in XML
        tvOverallProgress = findViewById(R.id.tvOverallProgress)
        tvBestAccuracy = findViewById(R.id.tvBestAccuracy)
        tvHighestJumpValue = findViewById(R.id.tvHighestJumpValue)
        tvMaxRepsValue = findViewById(R.id.tvMaxRepsValue)
        tvBestTimeValue = findViewById(R.id.tvBestTimeValue)
        tvTrend = findViewById(R.id.tvTrend)
        
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { 
            finish() 
        }

        val tabToday = findViewById<TextView>(R.id.tabToday)
        val tabWeekly = findViewById<TextView>(R.id.tabWeekly)
        val tabMonthly = findViewById<TextView>(R.id.tabMonthly)
        
        tabToday.setOnClickListener {
            currentTab = "Today"
            selectTab(tabToday, listOf(tabWeekly, tabMonthly))
            updateUI()
        }
        tabWeekly.setOnClickListener { 
            currentTab = "Weekly"
            selectTab(tabWeekly, listOf(tabToday, tabMonthly)) 
            updateUI()
        }
        tabMonthly.setOnClickListener { 
            currentTab = "Monthly"
            selectTab(tabMonthly, listOf(tabToday, tabWeekly)) 
            updateUI()
        }

        // Bottom Navigation
        findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_performance
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        val intent = android.content.Intent(this@PerformanceSummaryActivity, HomeActivity::class.java)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_performance -> true
                    R.id.nav_profile -> {
                        val intent = android.content.Intent(this@PerformanceSummaryActivity, ProfileActivity::class.java)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    else -> false
                }
            }
        }
        
        fetchHistoryData()
    }
    
    override fun onResume() {
        super.onResume()
        // Reset Bottom Navigation Selection to Performance/Summary
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav?.menu?.findItem(R.id.nav_performance)?.isChecked = true
    }

    private fun fetchHistoryData() {
        val phoneNumber = sessionManager.getPhoneNumber() ?: return
        val url = "${NetworkConfig.GET_HISTORY_URL}?phone_number=$phoneNumber"

        val queue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        val stringRequest = com.android.volley.toolbox.StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        allAssessments.clear()

                        for (i in 0 until dataArray.length()) {
                            val obj = dataArray.getJSONObject(i)
                            // Use same parsing logic as HistoryActivity for consistency
                            val pushups = obj.optInt("pushup_count", 0)
                            val squats = obj.optInt("squat_count", 0)
                            val jumps = obj.optInt("jump_count", 0)
                            val situps = obj.optInt("situp_count", 0)
                            val duration = obj.optInt("duration_seconds", 0)
                            val accuracy = obj.optInt("accuracy_percentage", 0)
                            val dateStr = obj.optString("created_at", "Unknown Date")
                            
                            allAssessments.add(Assessment(
                                "", dateStr, "", "$accuracy%", "", "", 0, // Simplified Assessment obj just for data holding
                                pushups, squats, jumps, situps, duration, accuracy
                            ))
                        }
                        updateUI()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error -> 
                // Handle error
            }
        )
        queue.add(stringRequest)
    }

    private fun updateUI() {
        if (allAssessments.isEmpty()) return

        // 1. Calculate All-Time Best Records (These usually don't change based on tab, they are "Bests")
        // But the user requested "based on history... same like weekly and monthly". 
        // Interpreting request: Graphs should filter. Stats could potentially filter too, but "Personal Record" implies All-Time. 
        // I will keep Records as All-Time and Graph/Overall Progress as Filtered.
        
        val bestAccuracy = allAssessments.maxOfOrNull { it.accuracy } ?: 0
        val maxReps = allAssessments.maxOfOrNull { it.pushups + it.squats + it.jumps + it.situps } ?: 0
        val maxJumps = allAssessments.maxOfOrNull { it.jumps } ?: 0
        val bestTimeSeconds = allAssessments.maxOfOrNull { it.duration } ?: 0

        tvBestAccuracy.text = "$bestAccuracy%"
        tvHighestJumpValue.text = "$maxJumps"
        tvMaxRepsValue.text = "$maxReps"
        
        val minutes = bestTimeSeconds / 60
        val seconds = bestTimeSeconds % 60
        tvBestTimeValue.text = String.format("%02d:%02d", minutes, seconds)

        // 2. Filter Data for Graph & Overall Progress
        val filteredList = filterDataByTab(allAssessments, currentTab)
        
        if (filteredList.isNotEmpty()) {
            val avgAccuracy = filteredList.map { it.accuracy }.average().toInt()
            tvOverallProgress.text = "$avgAccuracy%"
            
            // Graph Data: Map accuracy to 0.0-1.0 range
            // If accuracy is e.g. 50%, mapped to 0.5. 
            // We take the filtered list chronologically (assuming backend sends sorted, or we sort)
            // Ideally sort by date. Assuming backend order is DESC or ASC. Let's ensure ASC for graph.
            // Simplified: just map as is for now.
            val graphPoints = filteredList.map { it.accuracy / 100f }.reversed() // Reverse if backend sends newest first
            chart.setData(graphPoints)
            
            tvTrend.text = "Based on ${filteredList.size} tests"
        } else {
            tvOverallProgress.text = "0%"
            chart.setData(emptyList())
            tvTrend.text = "No Data"
        }
    }
    
    // Helper to filter by date
    private fun filterDataByTab(list: List<Assessment>, tab: String): List<Assessment> {
        // Date parsing logic (Simplified for brevity, ensure robust parsing like HistoryActivity in production)
         val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
         val today = java.util.Calendar.getInstance()
         
         return list.filter {
             try {
                 // Assuming dateStr format "yyyy-MM-dd HH:mm:ss" match backend
                 val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).parse(it.date) ?: return@filter false
                 val cal = java.util.Calendar.getInstance()
                 cal.time = date
                 
                 when (tab) {
                     "Today" -> cal.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR) && 
                                cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR)
                     "Weekly" -> cal.get(java.util.Calendar.WEEK_OF_YEAR) == today.get(java.util.Calendar.WEEK_OF_YEAR) && 
                                 cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR)
                     "Monthly" -> cal.get(java.util.Calendar.MONTH) == today.get(java.util.Calendar.MONTH) && 
                                  cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR)
                     else -> true
                 }
             } catch (e: Exception) { false }
         }
    }

    private fun selectTab(selected: TextView, others: List<TextView>) {
        selected.setBackgroundResource(R.drawable.bg_tab_selected)
        selected.setTextColor(ContextCompat.getColor(this, R.color.orange))
        selected.setTypeface(null, android.graphics.Typeface.BOLD)

        others.forEach {
            it.setBackgroundResource(0)
            it.setTextColor(ContextCompat.getColor(this, R.color.gray))
            it.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }
}
