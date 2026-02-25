package com.example.lesson3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebaseAuth = FirebaseAuth.getInstance()

        // Profile fields
        val fullNameInput = findViewById<EditText>(R.id.editTextFullName)
        val usernameInput = findViewById<EditText>(R.id.editTextProfileUsername)
        val emailInput = findViewById<EditText>(R.id.editTextProfileEmail)
        val profileImage = findViewById<ImageView>(R.id.profileImageView)
        val saveButton = findViewById<Button>(R.id.saveButton)

        // Auto-fill email from Firebase Auth if available
        val user = firebaseAuth.currentUser
        if (user != null) {
            emailInput.setText(user.email)
        }

        // Get the current user's ID
        val currentUserId = firebaseAuth.currentUser?.uid ?: return

        // Save button click listener
        saveButton.setOnClickListener {
            // Get a reference to the Firebase Realtime Database
            val database = FirebaseDatabase.getInstance().reference

            // Capture the user's input from the EditText fields
            val fullName = fullNameInput.text.toString()
            val userName = usernameInput.text.toString()

            // Update the database with the new values
            val userRef = database.child("users").child(currentUserId)
            userRef.child("fullName").setValue(fullName)
            userRef.child("userName").setValue(userName)
                .addOnSuccessListener {
                    Toast.makeText(baseContext, "Profile updated successfully.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
