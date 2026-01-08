package com.yourname.harihassan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ResetPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val btnReset = findViewById<Button>(R.id.btnResetPassword)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        val inputPhone = findViewById<android.widget.EditText>(R.id.inputPhone)
        val inputNewPassword = findViewById<android.widget.EditText>(R.id.inputNewPassword)
        val inputConfirmPassword = findViewById<android.widget.EditText>(R.id.inputConfirmPassword)

        btnBack.setOnClickListener {
            finish()
        }

        btnReset.setOnClickListener {
            val phone = inputPhone.text.toString().trim()
            val newPass = inputNewPassword.text.toString().trim()
            val confirmPass = inputConfirmPassword.text.toString().trim()

            if (phone.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            resetPasswordInBackend(phone, newPass)
        }
    }

    private fun resetPasswordInBackend(phone: String, pass: String) {
        val url = NetworkConfig.RESET_PASSWORD_URL
        val queue = com.android.volley.toolbox.Volley.newRequestQueue(this)

        val stringRequest = object : com.android.volley.toolbox.StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.getString("status") == "success") {
                        Toast.makeText(this, "Password Reset Successful", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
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
