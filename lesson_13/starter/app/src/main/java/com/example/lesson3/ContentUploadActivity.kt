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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class ContentUploadActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var postsContainer: LinearLayout
    private var currentUsername: String = ""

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
        postsContainer = findViewById(R.id.postsContainer)

        // Fetch the current user's username from Firebase
        val currentUserId = firebaseAuth.currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance().reference
        database.child("users").child(currentUserId).child("userName")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    currentUsername = snapshot.getValue(String::class.java) ?: ""
                }
                override fun onCancelled(error: DatabaseError) {}
            })

        submitButton.setOnClickListener {
            val postText = postInput.text.toString()

            if (postText.isNotEmpty()) {
                // Save the post to Firebase with username
                val postId = UUID.randomUUID().toString()
                val postMap = hashMapOf<String, Any>(
                    "text" to postText,
                    "username" to currentUsername
                )
                database.child("posts").child(postId).setValue(postMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Post submitted!", Toast.LENGTH_SHORT).show()
                    }

                // Clear the input field
                postInput.text.clear()
            } else {
                Toast.makeText(this, "Post cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        // Fetch and display all posts from Firebase
        fetchAllPosts()
    }

    private fun fetchAllPosts() {
        val database = FirebaseDatabase.getInstance().reference
        database.child("posts").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                postsContainer.removeAllViews()
                snapshot.children.forEach { postSnapshot ->
                    val text = postSnapshot.child("text").getValue(String::class.java) ?: ""
                    val username = postSnapshot.child("username").getValue(String::class.java) ?: "Anonymous"

                    val postView = TextView(this@ContentUploadActivity).apply {
                        this.text = "$username: $text"
                        textSize = 16f
                        setPadding(0, 16, 0, 16)
                    }
                    postsContainer.addView(postView)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
