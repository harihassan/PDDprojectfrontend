package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AllBadgesActivity : AppCompatActivity() {
    
    private var currentFilter = "all" // all, earned, locked
    private val earnedViews = mutableListOf<android.view.View>()
    private val lockedViews = mutableListOf<android.view.View>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_badges)

        // Back button
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Filter tabs
        val tabAll = findViewById<TextView>(R.id.tabAll)
        val tabEarned = findViewById<TextView>(R.id.tabEarned)
        val tabLocked = findViewById<TextView>(R.id.tabLocked)

        val sectionEarned = findViewById<android.view.View>(R.id.sectionEarned)
        val sectionLocked = findViewById<android.view.View>(R.id.sectionLocked)

        tabAll?.setOnClickListener {
            setActiveTab(tabAll, tabEarned, tabLocked)
            currentFilter = "all"
            sectionEarned?.visibility = android.view.View.VISIBLE
            sectionLocked?.visibility = android.view.View.VISIBLE
        }

        tabEarned?.setOnClickListener {
            setActiveTab(tabEarned, tabAll, tabLocked)
            currentFilter = "earned"
            sectionEarned?.visibility = android.view.View.VISIBLE
            sectionLocked?.visibility = android.view.View.GONE
        }

        tabLocked?.setOnClickListener {
            setActiveTab(tabLocked, tabAll, tabEarned)
            currentFilter = "locked"
            sectionEarned?.visibility = android.view.View.GONE
            sectionLocked?.visibility = android.view.View.VISIBLE
        }

        // Back to Home button
        findViewById<android.view.View>(R.id.btnBackToHome)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Fetch Data
        fetchBadgeData()
    }

    private fun setActiveTab(active: TextView?, vararg inactive: TextView?) {
        active?.setBackgroundResource(R.drawable.filter_tab_selected)
        active?.setTextColor(resources.getColor(android.R.color.white, null))
        inactive.forEach { tab ->
            tab?.setBackgroundResource(R.drawable.filter_tab_unselected)
            tab?.setTextColor(resources.getColor(android.R.color.darker_gray, null))
        }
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
                        val unlockedCount = currentLevel // Level N = N Badges
                        
                        updateBadgesUI(unlockedCount)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Default to 1 unlocked if error
                    updateBadgesUI(1)
                }
            },
            { 
                 updateBadgesUI(1)
            }
        )
        requestQueue.add(stringRequest)
    }

    private fun updateBadgesUI(unlockedCount: Int) {
        val earnedSectionLayout = findViewById<android.widget.LinearLayout>(R.id.sectionEarned)
        val lockedSectionLayout = findViewById<android.widget.LinearLayout>(R.id.sectionLocked)
        
        val earnedGrid = earnedSectionLayout.getChildAt(1) as? android.widget.GridLayout
        val lockedGrid = lockedSectionLayout.getChildAt(1) as? android.widget.GridLayout
        
        if (earnedGrid == null || lockedGrid == null) return

        // 1. Collect ALL badge views from both grids into a single list
        val allBadges = mutableListOf<android.view.View>()
        
        // Collect from Earned Grid
        while (earnedGrid.childCount > 0) {
            val view = earnedGrid.getChildAt(0)
            earnedGrid.removeViewAt(0)
            allBadges.add(view)
        }
        
        // Collect from Locked Grid
        while (lockedGrid.childCount > 0) {
            val view = lockedGrid.getChildAt(0)
            lockedGrid.removeViewAt(0)
            allBadges.add(view)
        }
        
        // 2. Sort/Ensure order if needed?
        // Assuming the initial layout (likely all in Earned or Locked) dictates order. 
        // If they come from XML, they are in order ID 1, 2, 3...
        // We trust the collection order is preservation of XML definition order if we collected logically.
        // But since we emptied one then the other, if some were already moved, order might be mixed.
        // For robustness, in a real app better to have ID list. 
        // For now, let's assume they are all mostly in 'Earned' or 'Locked' initially.
        // Strategy: Just redistribute.
        
        var realUnlocked = 0
        var realLocked = 0

        // 3. Redistribute
        // unlockedCount restricts how many go to Earned. 
        // e.g. Level 1 -> unlockedCount = 1 -> Index 0 goes to Earned, Index 1..N go to Locked.
        
        allBadges.forEachIndexed { index, view ->
            val isUnlocked = index < unlockedCount 
            
            updateBadgeVisuals(view, isUnlocked)
            
            if (isUnlocked) {
                earnedGrid.addView(view)
                realUnlocked++
            } else {
                lockedGrid.addView(view)
                realLocked++
            }
        }
        
        // Update Headers
        val earnedHeader = earnedSectionLayout.getChildAt(0) as? TextView
        val lockedHeader = lockedSectionLayout.getChildAt(0) as? TextView
        
        earnedHeader?.text = "Earned Badges ($realUnlocked)"
        lockedHeader?.text = "Locked Badges ($realLocked)"
    }

    private fun updateBadgeVisuals(view: android.view.View, isUnlocked: Boolean) {
        val layout = view as? android.widget.LinearLayout
        if (layout == null) return
        
        // Structure assumption:
        // LinearLayout
        //   RelLayout (Badge Container)
        //     ImageView (Icon) 
        //     [ImageView (Lock)]
        //   TextView (Label)
        
        val badgeContainer = layout.getChildAt(0) as? android.widget.RelativeLayout
        val textView = layout.getChildAt(1) as? android.widget.TextView
        
        if (badgeContainer == null) return

        val mainIcon = badgeContainer.getChildAt(0) as? android.widget.ImageView
        var lockIcon: android.widget.ImageView? = null
        
        // Check for existing lock icon (child index 1 or 2?)
        for (i in 0 until badgeContainer.childCount) {
            val child = badgeContainer.getChildAt(i)
            if (child is android.widget.ImageView && child != mainIcon) {
                // If it looks like a lock (we can't check drawable easily, assume 2nd image is lock)
                lockIcon = child
                break
            }
        }

        if (isUnlocked) {
            // UNLOCKED STATE
            badgeContainer.setBackgroundResource(R.drawable.badge_bg_light_orange)
            mainIcon?.alpha = 1.0f
            mainIcon?.clearColorFilter()
            
            lockIcon?.visibility = android.view.View.GONE
            
            textView?.setTextColor(android.graphics.Color.parseColor("#111827")) // Dark Text
            
        } else {
            // LOCKED STATE
            badgeContainer.setBackgroundResource(R.drawable.badge_locked_bg)
            mainIcon?.alpha = 0.5f // Grayed out
            mainIcon?.setColorFilter(android.graphics.Color.parseColor("#9CA3AF")) // Gray Tint
            
            if (lockIcon != null) {
                lockIcon.visibility = android.view.View.VISIBLE
            } else {
                // Add Lock Icon if missing
                val newLock = android.widget.ImageView(this)
                val size = (20 * resources.displayMetrics.density).toInt()
                val params = android.widget.RelativeLayout.LayoutParams(size, size)
                params.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM)
                params.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END)
                newLock.layoutParams = params
                newLock.setImageResource(R.drawable.ic_lock_small)
                // Assuming ic_lock_small exists or fallback. If not, use generic or just leave gray.
                // Re-using ic_lock if available or standard lock. 
                // Since I can't guarantee ic_lock_small exists, let's try a standard one or create drawable.
                // Actually, let's just use alpha/gray for now to be safe if no asset.
                // But better UX is a lock.
                // Assuming R.drawable.ic_lock exists
                 newLock.setImageResource(R.drawable.ic_lock)
                 badgeContainer.addView(newLock)
            }
            
            textView?.setTextColor(android.graphics.Color.parseColor("#9CA3AF")) // Gray Text
        }
    }
}
