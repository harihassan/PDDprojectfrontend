package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val sessionManager = SessionManager(this)
        findViewById<android.widget.TextView>(R.id.txtWelcomeName).text = sessionManager.getUserName() ?: "User"

        // Profile image click - navigate to Profile
        findViewById<ImageView>(R.id.imgProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardStartTest).setOnClickListener {
            startActivity(Intent(this, TaskInstructionsActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardPerformance).setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardAchievements).setOnClickListener {
            startActivity(Intent(this, AchievementsActivity::class.java))
        }

        // Bottom Navigation - same pattern as PerformanceSummaryActivity
        findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_home
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> true
                    R.id.nav_performance -> {
                        val intent = Intent(this@HomeActivity, PerformanceSummaryActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_profile -> {
                        val intent = Intent(this@HomeActivity, ProfileActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    else -> false
                }
            }
        }

        // Initial fetch handled in onResume
    }

    override fun onResume() {
        super.onResume()
        // Refresh data every time the screen becomes active
        val sessionManager = SessionManager(this)
        findViewById<android.widget.TextView>(R.id.txtWelcomeName).text = sessionManager.getUserName() ?: "User"
        
        // Reset Bottom Navigation Selection to Home
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav?.menu?.findItem(R.id.nav_home)?.isChecked = true
        
        fetchBadgeData()
        fetchProfileData()
    }

    private fun fetchBadgeData() {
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
                        val totalTests = dataArray.length()
                        
                        // Level Calculation using progressive system
                        val currentLevel = LevelUtils.getLevel(totalTests)
                        
                        findViewById<android.widget.TextView>(R.id.txtHomeBadges)?.text = "$currentLevel Badges"
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    findViewById<android.widget.TextView>(R.id.txtHomeBadges)?.text = "1 Badge"
                }
            },
            { 
                 findViewById<android.widget.TextView>(R.id.txtHomeBadges)?.text = "1 Badge"
            }
        )
        requestQueue.add(stringRequest)
    }

    private fun fetchProfileData() {
        val sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber() ?: return
        val url = "${NetworkConfig.GET_PROFILE_URL}?phone_number=$phoneNumber"

        val requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        val stringRequest = com.android.volley.toolbox.StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val user = jsonResponse.getJSONObject("user")
                        val profilePic = user.optString("profile_picture", "")
                        
                        if (profilePic.isNotEmpty()) {
                            val imageUrl = "${NetworkConfig.BASE_URL}/$profilePic"
                            val imgProfile = findViewById<ImageView>(R.id.imgProfile)
                            com.bumptech.glide.Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.profile_placeholder)
                                .error(R.drawable.profile_placeholder)
                                .circleCrop()
                                .into(imgProfile)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { 
                // Ignore errors
            }
        )
        requestQueue.add(stringRequest)
    }
}
