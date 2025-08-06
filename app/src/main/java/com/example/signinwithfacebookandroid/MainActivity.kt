package com.example.signinwithfacebookandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.example.signinwithfacebookandroid.databinding.ActivityMainBinding
import com.facebook.FacebookSdk

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var callbackManager: CallbackManager
    private lateinit var loginManager: LoginManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Facebook Login
        initializeFacebookLogin()
    }

    private fun initializeFacebookLogin() {
        // Create callback manager
        callbackManager = CallbackManager.Factory.create()
        
        // Get LoginManager instance
        loginManager = LoginManager.getInstance()

        // Set permissions for the login button
        binding.btnFacebookLogin.setReadPermissions(listOf(EMAIL, PUBLIC_PROFILE))

        // Register callback for login button
        binding.btnFacebookLogin.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
            override fun onSuccess(loginResult: LoginResult) {
                Log.d(TAG, "Facebook login successful")
                Log.d("KeyHash", FacebookSdk.getApplicationSignature(this@MainActivity) ?: "")
                handleFacebookLoginSuccess(loginResult)
            }

            override fun onCancel() {
                Log.d(TAG, "Facebook login cancelled")
            }

            override fun onError(exception: FacebookException) {
                Log.e(TAG, "Facebook login error", exception)
            }
        })
    }

    private fun handleFacebookLoginSuccess(loginResult: LoginResult) {
        val accessToken = loginResult.accessToken
        Log.d(TAG, "Access Token: ${accessToken.token}")

        // Create GraphRequest to get user data
        val request = GraphRequest.newMeRequest(accessToken) { obj, response ->
            try {
                if (obj != null) {
                    val userId = obj.optString("id")
                    val userName = obj.optString("name")
                    val userEmail = obj.optString("email")
                    val userFirstName = obj.optString("first_name")
                    val userLastName = obj.optString("last_name")

                    Log.d(TAG, "User ID: $userId")
                    Log.d(TAG, "User Name: $userName")
                    Log.d(TAG, "User Email: $userEmail")
                    Log.d(TAG, "First Name: $userFirstName")
                    Log.d(TAG, "Last Name: $userLastName")

                    // Navigate to ProfileActivity with user data
                    navigateToProfile(userId, userName, userEmail, userFirstName, userLastName)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing Facebook user data", e)
            }
        }

        // Set parameters for the GraphRequest
        val parameters = Bundle()
        parameters.putString(
            "fields",
            "id,name,first_name,last_name,email,picture,birthday,gender,link,locale,location,timezone,updated_time,verified"
        )
        request.parameters = parameters
        request.executeAsync()
    }

    private fun navigateToProfile(
        userId: String,
        userName: String,
        userEmail: String,
        userFirstName: String,
        userLastName: String
    ) {
        val intent = Intent(this, ProfileActivity::class.java).apply {
            putExtra("user_id", userId)
            putExtra("user_name", userName)
            putExtra("user_email", userEmail)
            putExtra("user_first_name", userFirstName)
            putExtra("user_last_name", userLastName)
        }
        startActivity(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }


    companion object {
        private const val TAG = "MainActivity"
        private const val EMAIL = "email"
        private const val PUBLIC_PROFILE = "public_profile"
    }
}