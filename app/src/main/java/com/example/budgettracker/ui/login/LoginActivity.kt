package com.example.budgettracker.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.budgettracker.MainActivity
import com.example.budgettracker.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // If already logged in, skip straight to main
        val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
        if (prefs.getBoolean("logged_in", false)) {
            goToMain(); return
        }

        // Login button
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""

            if (email.isEmpty() || password.isEmpty()) {
                toast("Please fill in all fields"); return@setOnClickListener
            }

            val savedEmail = prefs.getString("email_$email", null)
            val savedPass  = prefs.getString("pass_$email",  null)

            if (savedEmail == null) {
                toast("No account found. Please sign up first.")
            } else if (savedPass != password) {
                toast("Incorrect password.")
            } else {
                prefs.edit()
                    .putBoolean("logged_in", true)
                    .putString("current_user", email)
                    .apply()
                goToMain()
            }
        }

        // Sign Up button — toggle to sign-up mode
        binding.btnSignUp.setOnClickListener {
            val email    = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""

            if (email.isEmpty() || password.isEmpty()) {
                toast("Please fill in all fields"); return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Please enter a valid email"); return@setOnClickListener
            }
            if (password.length < 6) {
                toast("Password must be at least 6 characters"); return@setOnClickListener
            }
            if (prefs.getString("email_$email", null) != null) {
                toast("Account already exists. Please log in."); return@setOnClickListener
            }

            // Derive display name from email local part
            val name = email.substringBefore("@")
                .replaceFirstChar { it.uppercaseChar() }

            prefs.edit()
                .putString("email_$email", email)
                .putString("pass_$email",  password)
                .putString("name_$email",  name)
                .putBoolean("logged_in",   true)
                .putString("current_user", email)
                .apply()

            toast("Account created! Welcome, $name 🎉")
            goToMain()
        }

        binding.tvSignUpLink.setOnClickListener {
            toast("Enter your email and tap Sign Up to create an account.")
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
