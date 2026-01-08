package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class CreateProfileActivity : AppCompatActivity() {

    private val createProfileUrl = NetworkConfig.CREATE_PROFILE_URL
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_profile)

        // 🔹 Initialize Views
        val inputFullName = findViewById<EditText>(R.id.inputFullName)
        val inputAge = findViewById<EditText>(R.id.inputAge)
        val genderSpinner = findViewById<Spinner>(R.id.genderSpinner)
        val inputSportField = findViewById<EditText>(R.id.inputSportField)
        val inputPhone = findViewById<EditText>(R.id.inputPhone)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnCreateAccount = findViewById<Button>(R.id.btnCreateAccount)
        val txtLogin = findViewById<TextView>(R.id.txtLogin)
        val btnBack = findViewById<ImageButton>(R.id.backBtn)

        sessionManager = SessionManager(this)

        // 🔹 Gender Spinner Setup
        val genders = arrayOf("Male", "Female", "Other")
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            genders
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = spinnerAdapter

        // 🔙 Back Button
        btnBack.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // 🔐 Login Text
        txtLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // ✅ Create Account Button
        btnCreateAccount.setOnClickListener {

            val name = inputFullName.text.toString().trim()
            val age = inputAge.text.toString().trim()
            val gender = genderSpinner.selectedItem.toString()
            val sport = inputSportField.text.toString().trim()   // ✅ FIXED
            val phone = inputPhone.text.toString().trim()
            val password = inputPassword.text.toString().trim()

            if (name.isEmpty() || age.isEmpty() || sport.isEmpty() ||
                phone.isEmpty() || password.isEmpty()
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createProfile(name, age, gender, sport, phone, password)
        }
    }

    // 🌐 API CALL
    private fun createProfile(
        name: String,
        age: String,
        gender: String,
        sport: String,
        phone: String,
        pass: String
    ) {
        val queue = Volley.newRequestQueue(this)

        val request = object : StringRequest(
            Request.Method.POST,
            createProfileUrl,
            { response ->
                try {
                    val json = JSONObject(response)
                    val status = json.getString("status")
                    val message = json.getString("message")

                    if (status == "success") {

                        val user = json.getJSONObject("user")
                        val phoneKey = user.getString("phone_number")
                        val nameKey = user.getString("full_name")

                        // 💾 Save Session
                        sessionManager.createSession(phoneKey, nameKey)

                        Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()

                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()

                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    android.util.Log.e("JSON_ERROR", "Raw Response: $response", e)
                    Toast.makeText(this@CreateProfileActivity, "Data Error: ${e.message}. Raw: $response", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                val responseMsg = error.networkResponse?.data?.let { String(it) } ?: "No server response body"
                val errorMsg = when {
                    error is com.android.volley.NoConnectionError -> "No Connection: Check your WiFi or SERVER_IP (${NetworkConfig.BASE_URL})"
                    error is com.android.volley.TimeoutError -> "Timeout: Server took too long"
                    error.networkResponse != null -> "Server Error: ${error.networkResponse.statusCode}. Body: $responseMsg"
                    else -> "Network Error: ${error.message}"
                }
                android.util.Log.e("VOLLEY_ERROR", errorMsg)
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "full_name" to name,
                    "age" to age,
                    "gender" to gender,
                    "sports_field" to sport, // ✅ BACKEND KEY CORRECT
                    "phone_number" to phone,
                    "password" to pass
                )
            }
        }

        queue.add(request)
    }
}
