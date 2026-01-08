package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import com.bumptech.glide.Glide

import android.os.Handler
import android.os.Looper

class ProfileActivity : AppCompatActivity() {

    private val refreshHandler = Handler(Looper.getMainLooper())
    private lateinit var refreshRunnable: Runnable
    private var phoneNumber: String? = null
    
    private val editProfileLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            if (data != null) {
                // Determine layout IDs (some might have changed in recent steps, verify visually)
                // We know IDs: txtUserName, txtUserPhone, txtUserRole, txtUserAge, txtUserGender...
                // Wait, gender is not in EditProfileActivity yet? No, it's not. 
                // We will update what we have.
                findViewById<TextView>(R.id.txtUserName).text = data.getStringExtra("full_name")
                findViewById<TextView>(R.id.txtUserPhone).text = data.getStringExtra("phone_number")
                findViewById<TextView>(R.id.txtUserRole).text = data.getStringExtra("sports_field")
                findViewById<TextView>(R.id.txtUserAge).text = data.getStringExtra("age")
                // Gender not editable yet, keep existing
                
                val height = data.getStringExtra("height")
                val width = data.getStringExtra("weight") // Typo? Weight.
                val weight = data.getStringExtra("weight")

                findViewById<TextView>(R.id.txtUserHeight).text = "${height ?: "--"} cm"
                findViewById<TextView>(R.id.txtUserWeight).text = "${weight ?: "--"} kg"
                
                val profilePicPath = data.getStringExtra("profile_picture")
                if (!profilePicPath.isNullOrEmpty()) {
                    val imageUrl = "${NetworkConfig.BASE_URL}/$profilePicPath"
                     Glide.with(this)
                        .load(imageUrl)
                        .placeholder(R.drawable.profile_avatar)
                        .error(R.drawable.profile_avatar)
                        .into(findViewById(R.id.imgProfile))
                }
                Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make full screen / Edge-to-Edge & Immersive Mode
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        
        setContentView(R.layout.activity_profile)
        
        val sessionManager = SessionManager(this)
        phoneNumber = sessionManager.getPhoneNumber()

        // Setup Refresh Runnable
        refreshRunnable = Runnable {
            phoneNumber?.let { fetchProfileData(it) }
            refreshHandler.postDelayed(refreshRunnable, 5000)
        }
        
        if (phoneNumber != null) {
            fetchProfileData(phoneNumber!!)
        }
        
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { 
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        
        // Settings button
        findViewById<ImageView>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        
        // Edit Profile button
        findViewById<Button>(R.id.btnEditProfile).setOnClickListener {
            editProfileLauncher.launch(Intent(this, EditProfileActivity::class.java))
        }
        
        // Log Out button
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            sessionManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        
        // Bottom Navigation
        findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)?.apply {
            selectedItemId = R.id.nav_profile
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        val intent = Intent(this@ProfileActivity, HomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_performance -> {
                        val intent = Intent(this@ProfileActivity, PerformanceSummaryActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(0, 0)
                        true
                    }
                    R.id.nav_profile -> true
                    else -> false
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshHandler.post(refreshRunnable)
        
        // Reset Bottom Navigation Selection to Profile
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav?.menu?.findItem(R.id.nav_profile)?.isChecked = true
    }

    override fun onPause() {
        super.onPause()
        refreshHandler.removeCallbacks(refreshRunnable)
    }

    private fun fetchProfileData(phone: String) {
        val url = "${NetworkConfig.GET_PROFILE_URL}?phone_number=$phone"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val user = jsonResponse.getJSONObject("user")
                        
                        findViewById<TextView>(R.id.txtUserName).text = user.getString("full_name")
                        findViewById<TextView>(R.id.txtUserPhone).text = user.getString("phone_number")
                        findViewById<TextView>(R.id.txtUserRole).text = user.getString("sports_field")
                        findViewById<TextView>(R.id.txtUserAge).text = user.getString("age")
                        findViewById<TextView>(R.id.txtUserGender).text = user.getString("gender")
                        findViewById<TextView>(R.id.txtUserHeight).text = "${user.optString("height", "--")} cm"
                        findViewById<TextView>(R.id.txtUserWeight).text = "${user.optString("weight", "--")} kg"

                        val profilePic = user.optString("profile_picture", "")
                        if (profilePic.isNotEmpty()) {
                            val imageUrl = "${NetworkConfig.BASE_URL}/$profilePic"
                            val imgProfile = findViewById<ImageView>(R.id.imgProfile)
                            Glide.with(this@ProfileActivity)
                                .load(imageUrl)
                                .placeholder(R.drawable.profile_avatar) // Use default if loading
                                .error(R.drawable.profile_avatar)
                                .into(imgProfile)
                        }
                    } else {
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("JSON_ERROR", "Profile Raw Response: $response", e)
                    Toast.makeText(this, "JSON Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(stringRequest)
    }
}
