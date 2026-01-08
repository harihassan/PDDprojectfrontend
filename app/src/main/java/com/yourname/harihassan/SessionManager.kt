package com.yourname.harihassan

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PHONE = "phone_number"
        private const val KEY_NAME = "user_name"
    }

    fun createSession(phone: String, name: String) {
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putString(KEY_PHONE, phone)
        editor.putString(KEY_NAME, name)
        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false)
    }

    fun getPhoneNumber(): String? {
        return prefs.getString(KEY_PHONE, null)
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_NAME, null)
    }

    fun logout() {
        editor.clear()
        editor.apply()
    }
}
