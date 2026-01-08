package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.yourname.harihassan.PerformanceSummaryActivity

class AchievementsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_achievements)

        // Back button - Navigate to home dashboard
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Consistency Streak card - Navigate to Activity Calendar
        findViewById<android.widget.RelativeLayout>(R.id.cardConsistencyStreak)?.setOnClickListener {
            startActivity(Intent(this, ActivityCalendarActivity::class.java))
        }

        // View All Badges - Navigate to AllBadgesActivity
        findViewById<android.view.View>(R.id.btnViewAllBadges)?.setOnClickListener {
            startActivity(Intent(this, AllBadgesActivity::class.java))
        }

        findViewById<ImageView>(R.id.btnAllBadgesHeader)?.setOnClickListener {
            startActivity(Intent(this, AllBadgesActivity::class.java))
        }

        // Bottom Navigation
        findViewById<BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_home
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        val intent = Intent(this@AchievementsActivity, HomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_performance -> {
                        val intent = Intent(this@AchievementsActivity, PerformanceSummaryActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_profile -> {
                        val intent = Intent(this@AchievementsActivity, ProfileActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    else -> false
                }
            }
        }
        
        // Initialize badged as locked (alpha/grayscale) first
        initializeBadges()
        
        // Fetch data to unlock badges
        fetchHistoryData()
    }
    
    private fun initializeBadges() {
        val badges = listOf(
            R.id.cardBadgeFirstTest,
            R.id.cardBadgePushups,
            R.id.cardBadgeConsistency,
            R.id.cardBadgeAccuracy
        )
        
        badges.forEach { id ->
            val card = findViewById<com.google.android.material.card.MaterialCardView>(id)
            card.alpha = 0.5f // Dimmed
        }
    }

    private fun fetchHistoryData() {
        val sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber() ?: return

        val encodedPhone = java.net.URLEncoder.encode(phoneNumber, "UTF-8")
        val url = "${NetworkConfig.GET_HISTORY_URL}?phone_number=$encodedPhone"
        
        val requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)

        val stringRequest = com.android.volley.toolbox.StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        updateBadges(dataArray)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error ->
                // Ignore errors, just keep badges locked
            }
        )
        requestQueue.add(stringRequest)
    }

    private fun updateBadges(dataArray: org.json.JSONArray) {
        val totalTests = dataArray.length()
        var totalPushups = 0
        var totalAccuracy = 0
        
        for (i in 0 until totalTests) {
            val obj = dataArray.getJSONObject(i)
            totalPushups += obj.optInt("pushup_count", 0)
            totalAccuracy += obj.optInt("accuracy_percentage", 0)
        }
        
        // Level Logic using progressive system
        val (currentLevel, testsInCurrentLevel, testsRequiredForNextLevel) = LevelUtils.calculateLevelInfo(totalTests)

        // Unlock Badges based on Level (User Request: "3 badges" for Level 3)
        if (currentLevel >= 1) unlockBadge(R.id.cardBadgeFirstTest)
        if (currentLevel >= 2) unlockBadge(R.id.cardBadgePushups)
        if (currentLevel >= 3) unlockBadge(R.id.cardBadgeConsistency)
        if (currentLevel >= 4) unlockBadge(R.id.cardBadgeAccuracy)
        
        // Update count
        var unlockedCount = 0
        if (currentLevel >= 1) unlockedCount++
        if (currentLevel >= 2) unlockedCount++
        if (currentLevel >= 3) unlockedCount++
        if (currentLevel >= 4) unlockedCount++
        
        findViewById<android.widget.TextView>(R.id.tvBadgesCount)?.text = "$unlockedCount/50 Badges"
        
        // Update Title
        findViewById<android.widget.TextView>(R.id.tvLevelTitle)?.text = "Level $currentLevel Athlete"
        
        // Update Progress Bar
        val progressBarLayout = findViewById<android.widget.FrameLayout>(R.id.layoutProgressBar)
        val progressBarFill = findViewById<android.view.View>(R.id.viewProgressBarFill)
        
        progressBarLayout.post {
            val totalWidth = progressBarLayout.width
            val fillWidth = (totalWidth * testsInCurrentLevel) / testsRequiredForNextLevel
            val params = progressBarFill.layoutParams
            params.width = fillWidth
            progressBarFill.layoutParams = params
        }
        
        // Update First Test Date
        if (totalTests > 0) {
            try {
                // Assuming dataArray is sorted DESC (Newest first), the last item is the First Test
                val firstTestObj = dataArray.getJSONObject(totalTests - 1)
                val dateStr = firstTestObj.optString("created_at")
                
                // Parse and Format
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
                
                val date = inputFormat.parse(dateStr)
                if (date != null) {
                    val formattedDate = outputFormat.format(date)
                    findViewById<android.widget.TextView>(R.id.tvFirstTestDate)?.text = formattedDate
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun unlockBadge(cardId: Int) {
        val card = findViewById<com.google.android.material.card.MaterialCardView>(cardId)
        card.alpha = 1.0f
        card.strokeWidth = 4
        card.strokeColor = getColor(R.color.orange)
    }
}
