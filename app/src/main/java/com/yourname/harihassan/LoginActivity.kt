package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private val loginUrl = NetworkConfig.LOGIN_URL
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val inputPhone = findViewById<EditText>(R.id.inputPhone)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        sessionManager = SessionManager(this)

        btnLogin.setOnClickListener {
            val phone = inputPhone.text.toString().trim()
            val password = inputPassword.text.toString().trim()

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter phone and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(phone, password)
        }

        // FORGOT PASSWORD
        val forgotPassword = findViewById<TextView>(R.id.txtForgotPassword)
        forgotPassword.setOnClickListener {
            startActivity(Intent(this, ResetPasswordActivity::class.java))
        }

        // SIGN UP text → CREATE PROFILE
        val signUpText = findViewById<TextView>(R.id.txtSignUp)
        signUpText.setOnClickListener {
            startActivity(Intent(this, CreateProfileActivity::class.java))
            finish()
        }

         
    }

    private fun checkServerHealth() {
        val url = NetworkConfig.BASE_URL + "/health_check.php" // Use text-based health check
        val queue = Volley.newRequestQueue(this)
        
        Toast.makeText(this, "Checking: $url", Toast.LENGTH_SHORT).show()
        
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                android.app.AlertDialog.Builder(this)
                    .setTitle("Server Response")
                    .setMessage(response)
                    .setPositiveButton("OK", null)
                    .show()
            },
            { error ->
                val errorType = when(error) {
                    is com.android.volley.NoConnectionError -> "NO CONNECTION (Check WiFi/IP)"
                    is com.android.volley.TimeoutError -> "TIMEOUT (Server too slow)"
                    else -> "ERROR: ${error.message}"
                }
                android.app.AlertDialog.Builder(this)
                    .setTitle("Connection Failed")
                    .setMessage("URL: $url\n\nIssue: $errorType\n\nSuggestion: Make sure your computer IP is still ${NetworkConfig.BASE_URL.split("/")[2]} and XAMPP is ON.")
                    .setPositiveButton("OK", null)
                    .show()
            })
        queue.add(request)
    }

    private fun loginUser(phone: String, pass: String) {
        val queue = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, loginUrl,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    val status = jsonResponse.getString("status")
                    val message = jsonResponse.getString("message")

                    if (status == "success") {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        
                        // Save session
                        val userJson = jsonResponse.getJSONObject("user")
                        val phoneKey = userJson.getString("phone_number")
                        val nameKey = userJson.getString("full_name")
                        sessionManager.createSession(phoneKey, nameKey)

                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("JSON_ERROR", "Raw Response: $response", e)
                    Toast.makeText(this, "JSON Error: ${e.message}. See logs for raw response.", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                val errorType = error.javaClass.simpleName
                val errorMessage = when {
                    error.networkResponse != null -> "Status Code: ${error.networkResponse.statusCode}"
                    error.message != null -> error.message
                    else -> "Connection failed (Type: $errorType). Ensure your server is running at ${NetworkConfig.BASE_URL}"
                }
                android.util.Log.e("VOLLEY_ERROR", "Error Type: $errorType, Message: $errorMessage", error)
                Toast.makeText(this, "Network Error: $errorMessage", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["phone_number"] = phone
                params["password"] = pass
                return params
            }
        }
        queue.add(stringRequest)
    }
}
