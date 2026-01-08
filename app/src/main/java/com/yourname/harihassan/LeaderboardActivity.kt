package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LeaderboardActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LeaderboardAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)
        
        // Back button - Navigate to home dashboard
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        
        // RecyclerView setup
        recyclerView = findViewById(R.id.recyclerViewLeaderboard)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        // Fetch real data from server
        fetchLeaderboardData()
    }

    private fun fetchLeaderboardData() {
        val url = "${NetworkConfig.BASE_URL}/get_leaderboard.php"
        android.util.Log.d("Leaderboard", "Fetching from: $url")
        val queue = Volley.newRequestQueue(this)
        
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                android.util.Log.d("Leaderboard", "Raw Response: $response")
                try {
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        val athleteList = mutableListOf<Athlete>()
                        
                        for (i in 0 until dataArray.length()) {
                            val obj = dataArray.getJSONObject(i)
                            val profilePic = obj.optString("profile_picture", "")
                            val fullProfileUrl = if (profilePic.isNotEmpty()) {
                                if (profilePic.startsWith("http")) profilePic 
                                else "${NetworkConfig.BASE_URL}/$profilePic"
                            } else ""

                            val athlete = Athlete(
                                rank = i + 1,
                                name = obj.optString("name", "Unknown"),
                                phoneNumber = obj.optString("phone_number", ""),
                                overallPct = obj.optInt("overall_pct", 0),
                                level = obj.optInt("level", 1),
                                profilePictureUrl = fullProfileUrl
                            )
                            athleteList.add(athlete)
                        }
                        
                        // Show current user status at the top
                        val sessionManager = SessionManager(this)
                        val currentUserPhone = sessionManager.getPhoneNumber()
                        val currentUserAthlete = athleteList.find { it.phoneNumber == currentUserPhone }
                        
                        currentUserAthlete?.let { athlete ->
                            findViewById<androidx.cardview.widget.CardView>(R.id.cardYourStatus).visibility = android.view.View.VISIBLE
                            findViewById<TextView>(R.id.tvYourRank).text = athlete.rank.toString()
                            findViewById<TextView>(R.id.tvYourName).text = "${athlete.name} (You)"
                            findViewById<TextView>(R.id.tvYourLevel).text = "Level ${athlete.level}"
                            findViewById<TextView>(R.id.tvYourScore).text = "${athlete.overallPct}%"
                            
                            val ivYourProfile = findViewById<ImageView>(R.id.ivYourProfile)
                            if (athlete.profilePictureUrl.isNotEmpty()) {
                                com.bumptech.glide.Glide.with(this)
                                    .load(athlete.profilePictureUrl)
                                    .placeholder(R.drawable.profile_placeholder)
                                    .circleCrop()
                                    .into(ivYourProfile)
                            }
                        }
                        
                        adapter = LeaderboardAdapter(athleteList)
                        recyclerView.adapter = adapter
                        
                        if (athleteList.isEmpty()) {
                            Toast.makeText(this, "No data available yet", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        val message = jsonResponse.optString("message", "Unknown server error")
                        Toast.makeText(this, "Server Error: $message", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("Leaderboard", "Parse Error", e)
                    Toast.makeText(this, "Error parsing data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                android.util.Log.e("Leaderboard", "Network Error", error)
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            })
            
        queue.add(stringRequest)
    }
}


data class Athlete(
    val rank: Int,
    val name: String,
    val phoneNumber: String = "",
    val overallPct: Int = 0,
    val level: Int = 1,
    val profilePictureUrl: String = ""
)
