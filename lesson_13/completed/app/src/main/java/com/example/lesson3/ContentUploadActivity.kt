package com.example.lesson3

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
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
    private var currentProfilePicUrl: String = ""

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

        // Fetch the current user's username and profile picture from Firebase
        val currentUserId = firebaseAuth.currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance().reference
        database.child("users").child(currentUserId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    currentUsername = snapshot.child("userName").getValue(String::class.java) ?: ""
                    currentProfilePicUrl = snapshot.child("profilePicUrl").getValue(String::class.java) ?: ""
                }
                override fun onCancelled(error: DatabaseError) {}
            })

        submitButton.setOnClickListener {
            val postText = postInput.text.toString()

            if (postText.isNotEmpty()) {
                // Save the post to Firebase with username and profile picture
                val postId = UUID.randomUUID().toString()
                val postMap = hashMapOf<String, Any>(
                    "text" to postText,
                    "username" to currentUsername,
                    "profilePicUrl" to currentProfilePicUrl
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
                    val profilePicUrl = postSnapshot.child("profilePicUrl").getValue(String::class.java) ?: ""

                    // Create the post card container (vertical LinearLayout)
                    val postCard = LinearLayout(this@ContentUploadActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(0, 16, 0, 16)
                    }

                    // Create the top row (horizontal: profile pic + text)
                    val topRow = LinearLayout(this@ContentUploadActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(0, 0, 0, 8)
                    }

                    // Profile picture ImageView
                    val profilePic = ImageView(this@ContentUploadActivity).apply {
                        val size = (48 * resources.displayMetrics.density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size).apply {
                            marginEnd = (12 * resources.displayMetrics.density).toInt()
                        }
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }

                    // Load profile picture with Glide
                    if (profilePicUrl.isNotEmpty()) {
                        Glide.with(this@ContentUploadActivity)
                            .load(profilePicUrl)
                            .circleCrop()
                            .into(profilePic)
                    }

                    // Text container (vertical: username + post text)
                    val textContainer = LinearLayout(this@ContentUploadActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }

                    val usernameView = TextView(this@ContentUploadActivity).apply {
                        this.text = username
                        textSize = 14f
                        setTypeface(null, android.graphics.Typeface.BOLD)
                    }

                    val postTextView = TextView(this@ContentUploadActivity).apply {
                        this.text = text
                        textSize = 16f
                    }

                    textContainer.addView(usernameView)
                    textContainer.addView(postTextView)

                    topRow.addView(profilePic)
                    topRow.addView(textContainer)

                    // Reply button
                    val replyButton = Button(this@ContentUploadActivity).apply {
                        this.text = "Reply"
                        setOnClickListener {
                            Log.d("ContentUpload", "Reply clicked on post by $username")
                        }
                    }

                    // Empty replies layout (placeholder for future lesson)
                    val layoutReplies = LinearLayout(this@ContentUploadActivity).apply {
                        orientation = LinearLayout.VERTICAL
                    }

                    postCard.addView(topRow)
                    postCard.addView(replyButton)
                    postCard.addView(layoutReplies)

                    postsContainer.addView(postCard)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
