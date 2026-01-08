package com.yourname.harihassan

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class PoseDetectionActivity : AppCompatActivity() {

    private val VIDEO_PICK_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pose_detection)

        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<android.widget.Button>(R.id.btnPickVideo).setOnClickListener {
            openGalleryForVideo()
        }
        
        findViewById<android.widget.TextView>(R.id.tvSkip)?.setOnClickListener {
            android.widget.Toast.makeText(this, "Demo mode not implemented - please pick a real video!", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<android.widget.TextView>(R.id.tvResults)?.text = "🤖 AI Push-up Counter\n\nTap 'Select from Device' to start analysis"
    }

    private fun openGalleryForVideo() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "video/*"
        startActivityForResult(intent, VIDEO_PICK_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == VIDEO_PICK_CODE && resultCode == Activity.RESULT_OK) {
            val videoUri: Uri = data?.data ?: return

            val intent = Intent(this, VideoProcessingActivity::class.java)
            intent.data = videoUri
            intent.putExtra("VIDEO_URI", videoUri.toString()) // 🛡️ Double-Safe Redundancy
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(intent)
        }
    }
}
