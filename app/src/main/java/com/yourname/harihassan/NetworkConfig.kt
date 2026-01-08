package com.yourname.harihassan

object NetworkConfig {
    // 10.0.2.2 is for Android Emulator
    // Use your computer's IP (e.g. "192.168.1.10") if using a physical device
    private const val SERVER_IP = "172.20.10.7"
    
    // Ensure the path matches your server setup
    // For example, if you put backend in htdocs directly:
    const val BASE_URL = "http://$SERVER_IP/talent"
    
    const val LOGIN_URL = "$BASE_URL/login.php"
    const val CREATE_PROFILE_URL = "$BASE_URL/create_profile.php"
    const val GET_PROFILE_URL = "$BASE_URL/get_profile.php"
    const val UPDATE_PROFILE_URL = "$BASE_URL/update_profile.php"
    const val SAVE_RESULTS_URL = "$BASE_URL/save_analysis_results.php"
    const val GET_HISTORY_URL = "$BASE_URL/get_history.php"
    const val RESET_PASSWORD_URL = "$BASE_URL/reset_password.php"

    const val GET_LEADERBOARD_URL = "$BASE_URL/get_leaderboard.php"
}
