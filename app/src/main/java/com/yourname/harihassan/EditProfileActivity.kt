package com.yourname.harihassan

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.button.MaterialButton
import com.yourname.harihassan.NetworkConfig
import com.yourname.harihassan.SessionManager
import org.json.JSONObject
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.android.volley.NetworkResponse
import com.android.volley.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var etFullName: EditText
    private lateinit var etPhoneNumber: EditText

    private lateinit var etAge: EditText
    private lateinit var etHeight: EditText
    private lateinit var etWeight: EditText
    private lateinit var ddSport: AutoCompleteTextView
    private lateinit var imgProfile: ImageView
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).into(imgProfile)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        sessionManager = SessionManager(this)
        val phoneNumber = sessionManager.getPhoneNumber()


        etFullName = findViewById(R.id.etFullName)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        etAge = findViewById(R.id.etAge)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        ddSport = findViewById(R.id.ddSport)
        imgProfile = findViewById(R.id.imgProfile)

        // Image Picker
        findViewById<android.view.View>(R.id.btnChangePhoto)?.setOnClickListener {
             pickImageLauncher.launch("image/*")
        }
        imgProfile.setOnClickListener {
             pickImageLauncher.launch("image/*")
        }

        if (phoneNumber != null) {
            fetchProfileData(phoneNumber)
        }

        // Back button
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        // Sport Dropdown
        val sports = listOf("Athletics", "Football", "Basketball", "Tennis", "Swimming", "Others")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sports)
        ddSport.setAdapter(adapter)

        // Save Button
        findViewById<MaterialButton>(R.id.btnSave)?.setOnClickListener {
            if (phoneNumber != null) {
                updateProfile(phoneNumber)
            }
        }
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
                        etFullName.setText(user.optString("full_name", ""))
                        etPhoneNumber.setText(user.optString("phone_number", ""))
                        etAge.setText(user.optString("age", ""))
                        etHeight.setText(user.optString("height", ""))
                        etWeight.setText(user.optString("weight", ""))
                        etWeight.setText(user.optString("weight", ""))
                        ddSport.setText(user.optString("sports_field", "Athletics"), false)
                        
                        val profilePic = user.optString("profile_picture", "")
                        if (profilePic.isNotEmpty()) {
                            val imageUrl = "${NetworkConfig.BASE_URL}/$profilePic"
                            Glide.with(this).load(imageUrl).placeholder(R.drawable.profile_placeholder).into(imgProfile)
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("JSON_ERROR", "Fetch Raw Response: $response", e)
                    Toast.makeText(this, "JSON Error fetching data: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error -> Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show() }
        )
        queue.add(stringRequest)
    }

    private fun updateProfile(phone: String) {
        val url = NetworkConfig.UPDATE_PROFILE_URL

        val multipartRequest = object : VolleyMultipartRequest(
            Method.POST, url,
            Response.Listener { response ->
                try {
                    val jsonString = String(response.data)
                    val jsonResponse = JSONObject(jsonString)
                    Toast.makeText(this@EditProfileActivity, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show()
                    
                    if (jsonResponse.getString("status") == "success") {
                        val actualPhone = jsonResponse.optString("actual_phone_number", etPhoneNumber.text.toString().trim())
                        sessionManager.createSession(actualPhone, etFullName.text.toString().trim())

                        // Pass updated data back to ProfileActivity
                        val resultIntent = android.content.Intent()
                        resultIntent.putExtra("full_name", etFullName.text.toString().trim())
                        resultIntent.putExtra("phone_number", actualPhone) // Use the actual saved phone
                        resultIntent.putExtra("age", etAge.text.toString().trim())
                        resultIntent.putExtra("sports_field", ddSport.text.toString())
                        resultIntent.putExtra("height", etHeight.text.toString().trim())
                        resultIntent.putExtra("weight", etWeight.text.toString().trim())
                        
                        // Pass image path if available (from response or just signal a refresh is needed if not)
                        val newImagePath = jsonResponse.optString("image_url", "")
                        if (newImagePath.isNotEmpty()) {
                            resultIntent.putExtra("profile_picture", newImagePath)
                        }
                        
                        setResult(RESULT_OK, resultIntent)
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@EditProfileActivity, "JSON Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this@EditProfileActivity, "Update failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["current_phone_number"] = phone
                params["phone_number"] = etPhoneNumber.text.toString().trim()
                params["full_name"] = etFullName.text.toString().trim()
                params["age"] = etAge.text.toString().trim()
                params["sports_field"] = ddSport.text.toString()
                params["height"] = etHeight.text.toString().trim()
                params["weight"] = etWeight.text.toString().trim()
                return params
            }

            override fun getByteData(): MutableMap<String, DataPart> {
                val params = HashMap<String, DataPart>()
                selectedImageUri?.let { uri ->
                    try {
                        val inputStream = contentResolver.openInputStream(uri)
                        val bytes = inputStream?.readBytes()
                        bytes?.let {
                            params["profile_picture"] = DataPart("profile.jpg", it, "image/jpeg")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                return params
            }
        }

        Volley.newRequestQueue(this).add(multipartRequest)
    }
}
