package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class NotificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        // Back button
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rvNotifications)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val notifications = listOf(
            NotificationItem("New Feature", "Check out the new AI Analysis tool!", "2 mins ago", true),
            NotificationItem("Reminder", "You have a scheduled test tomorrow.", "1 hour ago", false),
            NotificationItem("Achievement", "You earned the 'Early Bird' badge!", "1 day ago", false),
            NotificationItem("System", "App update available (v1.2.0)", "2 days ago", false),
            NotificationItem("Tip", "Hydrate well before your next session.", "3 days ago", false)
        )

        recyclerView.adapter = NotificationAdapter(notifications)

        // Bottom Navigation
        findViewById<BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_home
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        val intent = Intent(this@NotificationActivity, HomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                        true
                    }
                    R.id.nav_performance -> {
                        val intent = Intent(this@NotificationActivity, PerformanceSummaryActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_profile -> {
                        val intent = Intent(this@NotificationActivity, ProfileActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }
}

data class NotificationItem(
    val title: String,
    val message: String,
    val time: String,
    val isUnread: Boolean
)
