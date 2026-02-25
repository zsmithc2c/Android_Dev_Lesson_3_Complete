package com.example.lesson3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.UUID

class ContentUploadActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_content_upload)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.contentUploadLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebaseAuth = FirebaseAuth.getInstance()

        val postInput = findViewById<EditText>(R.id.editTextPost)
        val submitButton = findViewById<Button>(R.id.submitButton)
        val postsContainer = findViewById<LinearLayout>(R.id.postsContainer)

        submitButton.setOnClickListener {
            val postText = postInput.text.toString()

            if (postText.isNotEmpty()) {
                // Display the post locally
                val postView = TextView(this).apply {
                    text = postText
                    textSize = 16f
                    setPadding(0, 16, 0, 16)
                }
                postsContainer.addView(postView)

                // Save the post to Firebase
                val database = FirebaseDatabase.getInstance().reference
                val postId = UUID.randomUUID().toString()
                database.child("posts").child(postId).setValue(postText)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Post submitted!", Toast.LENGTH_SHORT).show()
                    }

                // Clear the input field
                postInput.text.clear()
            } else {
                Toast.makeText(this, "Post cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
