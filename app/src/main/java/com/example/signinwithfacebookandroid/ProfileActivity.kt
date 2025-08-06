package com.example.signinwithfacebookandroid

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.signinwithfacebookandroid.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get user data from intent
        val userName = intent.getStringExtra("user_name") ?: "Unknown"
        val userEmail = intent.getStringExtra("user_email") ?: "No email"
        val userFirstName = intent.getStringExtra("user_first_name") ?: ""
        val userLastName = intent.getStringExtra("user_last_name") ?: ""
        val userId = intent.getStringExtra("user_id") ?: "Unknown"

        // Display user data
        binding.tvUserName.text = "Name: $userName"
        binding.tvUserEmail.text = "Email: $userEmail"
        binding.tvUserFirstName.text = "First Name: $userFirstName"
        binding.tvUserLastName.text = "Last Name: $userLastName"
        binding.tvUserId.text = "User ID: $userId"

        Log.d("ProfileActivity", "User data received: $userName, $userEmail")
    }
} 