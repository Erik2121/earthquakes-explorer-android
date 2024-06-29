package com.example.earthquakes_explorer_v2.screens.ui.logIn_signUp

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.earthquakes_explorer_v2.R
import com.example.earthquakes_explorer_v2.screens.ui.home.HomeActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class SignUp : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var signUpEmail: EditText
    private lateinit var signUpPassword: EditText
    private lateinit var signUpRetryPassword: EditText
    private lateinit var signUpButton: Button
    private lateinit var logInButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth
        signUpEmail = findViewById(R.id.signUpEmail)
        signUpPassword = findViewById(R.id.signUpPassword)
        signUpRetryPassword = findViewById(R.id.signUpRetypePassword)
        signUpButton = findViewById(R.id.buttonSignUp)
        logInButton = findViewById(R.id.backLogin)

        signUpButton.setOnClickListener {
            register()
        }
        logInButton.setOnClickListener {
            Intent(this, LogIn::class.java).also {
                startActivity(it)
            }
        }
    }

    private fun register() {
        val email = signUpEmail.text.toString()
        val password = signUpPassword.text.toString()
        val retryPassword = signUpRetryPassword.text.toString()

        if (password.isNotEmpty() && retryPassword.isNotEmpty() && password != retryPassword) {
            signUpRetryPassword.error = "Passwords do not match"
            return
        }
        if (password.length < 6 && retryPassword.length < 6) {
            signUpPassword.error = "Password must be at least 6 characters long"
            signUpRetryPassword.error = "Password must be at least 6 characters long"
            return
        }
        if (email.isEmpty()) {
            signUpEmail.error = "Email is required"
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign in success, update UI with the signed-in user's information
                    Log.d(TAG, "createUserWithEmail:success")
                    Handler(Looper.getMainLooper()).postDelayed({
                        Intent(this, HomeActivity::class.java).also {
                            startActivity(it)
                        }
                        finish()
                    }, 1000)

                } else {

                    Log.w(TAG, "createUserWithEmail:failure", task.exception)
                    Toast.makeText(
                        baseContext,
                        "Authentication failed.",
                        Toast.LENGTH_SHORT,
                    ).show()

                }
            }
    }
}