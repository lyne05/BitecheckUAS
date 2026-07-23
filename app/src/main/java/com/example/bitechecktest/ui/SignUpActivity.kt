package com.example.bitechecktest.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.example.bitechecktest.MainActivity
import com.example.bitechecktest.data.SessionManager
import com.example.bitechecktest.databinding.ActivitySignUpBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        session = SessionManager(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSignUp.setOnClickListener { signUp() }
    }

    private fun signUp() {
        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        if (name.isBlank()) binding.tilFullName.error = "Name is required"
        if (email.isBlank()) binding.tilEmail.error = "Email is required"
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) binding.tilEmail.error = "Invalid format"
        if (password.isBlank()) binding.tilPassword.error = "Password is required"
        else if (password.length < 8) binding.tilPassword.error = "Password must be at least 8 characters long"
        if (binding.tilFullName.error != null || binding.tilEmail.error != null || binding.tilPassword.error != null) return

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = auth.currentUser ?: return@addOnSuccessListener
                user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build())
                FirebaseFirestore.getInstance().collection("users").document(user.uid).set(
                    mapOf(
                        "name" to name,
                        "email" to email,
                        "createdAt" to System.currentTimeMillis()
                    )
                )
                session.setLogin(true)
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Sign up failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
