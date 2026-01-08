package com.yourname.harihassan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class ReportDownloadActivity : AppCompatActivity() {

    private lateinit var requestQueue: com.android.volley.RequestQueue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_download)

        requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
        
        // 1. Set User Profile Info
        val sessionManager = SessionManager(this)
        val name = sessionManager.getUserName() ?: "Athlete"
        val sport = "General Fitness" // Could be fetched from profile if available, for now static or generic
        
        findViewById<TextView>(R.id.tvAthleteName).text = name
        findViewById<TextView>(R.id.tvSport).text = sport

        // 2. Fetch History Data for Analysis
        fetchHistoryData()

        // Back Button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Set Date
        val dateTv = findViewById<TextView>(R.id.tvDate)
        dateTv.text = "Date: " + java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date())

        // Download Button
        findViewById<MaterialButton>(R.id.btnDownloadPdf).setOnClickListener {
            val reportView = findViewById<View>(R.id.reportContainer)
            generatePdf(reportView)
        }

        // Back to Home Button
        findViewById<MaterialButton>(R.id.btnBackToHome).setOnClickListener {
            val intent = android.content.Intent(this, HomeActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun fetchHistoryData() {
        val sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber()
        if (phoneNumber == null) {
            findViewById<TextView>(R.id.tvAnalysisSummary).text = "Could not load data: Not logged in."
            return
        }

        val encodedPhone = java.net.URLEncoder.encode(phoneNumber, "UTF-8")
        val url = "${NetworkConfig.GET_HISTORY_URL}?phone_number=$encodedPhone"

        val stringRequest = com.android.volley.toolbox.StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        val dataArray = jsonResponse.getJSONArray("data")
                        generateAnalysis(dataArray)
                    } else {
                        findViewById<TextView>(R.id.tvAnalysisSummary).text = "Analysis unavailable: ${jsonResponse.getString("message")}"
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    findViewById<TextView>(R.id.tvAnalysisSummary).text = "Error processing data for analysis."
                }
            },
            { error ->
                findViewById<TextView>(R.id.tvAnalysisSummary).text = "Network error: Could not fetch history data."
            }
        )
        requestQueue.add(stringRequest)
    }

    private fun generateAnalysis(dataArray: org.json.JSONArray) {
        val totalTests = dataArray.length()
        if (totalTests == 0) {
            findViewById<TextView>(R.id.tvStat1Value).text = "0"
            findViewById<TextView>(R.id.tvStat2Value).text = "0%"
            findViewById<TextView>(R.id.tvAnalysisSummary).text = "No workout history found. Complete your first assessment to see your analysis here."
            return
        }

        var totalAccuracy = 0
        var totalPushups = 0
        var totalSquats = 0
        var totalJumps = 0
        
        for (i in 0 until totalTests) {
            val obj = dataArray.getJSONObject(i)
            totalAccuracy += obj.optInt("accuracy_percentage", 0)
            totalPushups += obj.optInt("pushup_count", 0)
            totalSquats += obj.optInt("squat_count", 0)
            totalJumps += obj.optInt("jump_count", 0)
        }

        val avgAccuracy = totalAccuracy / totalTests
        
        findViewById<TextView>(R.id.tvStat1Value).text = totalTests.toString()
        findViewById<TextView>(R.id.tvStat2Value).text = "$avgAccuracy%"

        val summary = StringBuilder()
        summary.append("You have completed $totalTests sessions with an average accuracy of $avgAccuracy%. ")
        
        if (avgAccuracy > 85) {
            summary.append("Your form is excellent! consistent high accuracy indicates mastery of the exercises. ")
        } else if (avgAccuracy > 70) {
            summary.append("Your form is good, but there is room for refinement. Focus on precision in your next sessions. ")
        } else {
            summary.append("Focus on improving your form accuracy. Quality reps are better than quantity. ")
        }

        val favoriteExercise = when {
            totalPushups >= totalSquats && totalPushups >= totalJumps -> "Push-ups"
            totalSquats >= totalPushups && totalSquats >= totalJumps -> "Squats"
            else -> "Jumps"
        }
        
        summary.append("Your most frequent activity appears to be $favoriteExercise. ")
        summary.append("Keep pushing your limits to see further improvements!")

        findViewById<TextView>(R.id.tvAnalysisSummary).text = summary.toString()
    }

    private fun generatePdf(view: View) {
        val displayMetrics = resources.displayMetrics
        val width = view.width
        val height = view.height

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = document.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint()
        paint.color = Color.WHITE
        canvas.drawPaint(paint)

        view.draw(canvas)

        document.finishPage(page)

        // Save file
        val fileName = "Performance_Report_${System.currentTimeMillis()}.pdf"
        // For simplicity in this demo, saving to app-specific storage or external files dir
        // In a real production app targeting Android 10+, use MediaStore or Storage Access Framework for public folders
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        try {
            document.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Error generating PDF: " + e.message, Toast.LENGTH_SHORT).show()
        }

        document.close()
    }
}
