# Lesson 13: Posts Page and Profile Pictures with Glide

## Overview

In Lesson 13, you will enhance the Posts page by adding **profile pictures** next to each post and laying the groundwork for a **reply system**. Right now, posts only show the username and text as a plain line. By the end of this lesson, each post will display the author's profile picture in a circular format, the username in bold, the post text below it, and a Reply button. You will also learn how to use a third-party image loading library called **Glide** and how Android manages external dependencies through the **version catalog** system.

This lesson builds directly on Lesson 12, where you created the content upload page with the ability to submit and display posts from Firebase.

## Learning Objectives

- Add a new third-party library (Glide) to your project using the Gradle version catalog
- Fetch additional user data (profile picture URL) from Firebase alongside the username
- Use Glide to load and display images from URLs in your app
- Build complex view hierarchies programmatically using nested LinearLayouts
- Use `Log.d()` for debug logging during development
- Scaffold placeholder UI elements for features that will be built in future lessons

## Prerequisites

- Completed Lesson 12 (content upload page with posts and Firebase)
- Working Firebase project with Authentication and Realtime Database enabled
- Your `google-services.json` file configured in your project
- At least one user in your Firebase database with a `profilePicUrl` field (you can add one manually in the Firebase Console for testing)

> **Important (GitHub users):** The `google-services.json` file is not included in this repo because it contains Firebase project credentials unique to each student. If you downloaded this code from GitHub, you must add your own `google-services.json` file to the `app/` directory before building. You can download it from your [Firebase Console](https://console.firebase.google.com/) under **Project Settings > General > Your apps > google-services.json**.

---

## Step 1: Add the Glide Library to Your Project

Before we can display profile pictures from URLs, we need to add an **image loading library** to our project. We will use **Glide**, one of the most popular image loading libraries for Android.

### 1.1 What Is Glide and Why Do We Need It?

Loading images from the internet might sound simple, but there is a lot going on behind the scenes:

- **Network request** -- The app needs to download the image data from a URL
- **Caching** -- Downloaded images should be saved locally so they do not need to be re-downloaded every time
- **Memory management** -- Large images need to be resized so they do not use too much memory and crash the app
- **Placeholder handling** -- The app should display something while the image is loading
- **Transformations** -- You might want to crop the image into a circle for a profile picture

Writing all of this from scratch would be hundreds of lines of code. Glide handles all of it in just a few lines. It is maintained by the team at Bumptech and is used by many production Android apps.

### 1.2 Understanding the Version Catalog

Android projects use a file called `libs.versions.toml` (located in the `gradle/` directory) to manage all library versions in one place. This is called the **version catalog**. It has three sections:

| Section | Purpose | Example |
|---------|---------|---------|
| `[versions]` | Declares version numbers as named variables | `glide = "4.16.0"` |
| `[libraries]` | Defines library coordinates using those version variables | `glide = { group = "com.github.bumptech.glide", name = "glide", version.ref = "glide" }` |
| `[plugins]` | Defines Gradle plugins | `android-application = { id = "com.android.application", version.ref = "agp" }` |

The advantage of this system is that if you need to update a library version later, you only change it in one place (the `[versions]` section) rather than hunting through multiple build files.

### 1.3 Update `gradle/libs.versions.toml`

Open `gradle/libs.versions.toml`. You need to add two things: a version entry and a library entry.

Replace the **entire contents** of the file with the following:

```toml
[versions]
agp = "8.13.2"
kotlin = "2.0.21"
coreKtx = "1.17.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
appcompat = "1.7.1"
material = "1.13.0"
activity = "1.12.2"
constraintlayout = "2.2.1"
fragment = "1.8.9"
googleServices = "4.4.2"
firebaseAuth = "23.1.0"
firebaseBom = "33.7.0"
firebaseDatabase = "21.0.0"
glide = "4.16.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }
androidx-activity = { group = "androidx.activity", name = "activity", version.ref = "activity" }
androidx-constraintlayout = { group = "androidx.constraintlayout", name = "constraintlayout", version.ref = "constraintlayout" }
androidx-fragment = { group = "androidx.fragment", name = "fragment", version.ref = "fragment" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
firebase-database = { group = "com.google.firebase", name = "firebase-database" }
glide = { group = "com.github.bumptech.glide", name = "glide", version.ref = "glide" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

### 1.4 What We Added

Two new lines were added:

**In the `[versions]` section** (after `firebaseDatabase = "21.0.0"`):
```toml
glide = "4.16.0"
```
This declares a version variable named `glide` with the value `4.16.0`.

**In the `[libraries]` section** (after the `firebase-database` line):
```toml
glide = { group = "com.github.bumptech.glide", name = "glide", version.ref = "glide" }
```
This defines the Glide library using its Maven coordinates:
- `group` -- The organization that publishes the library (`com.github.bumptech.glide`)
- `name` -- The specific library artifact (`glide`)
- `version.ref` -- Points back to the version variable we defined above

### 1.5 Update `app/build.gradle.kts`

Now that the version catalog knows about Glide, we need to tell our app module to actually use it. Open `app/build.gradle.kts` and find the `dependencies` block. Add the Glide dependency after the `firebase-database` line.

Replace the **entire contents** of `app/build.gradle.kts` with the following:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example.lesson3"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.lesson3"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.fragment)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.glide)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
```

### 1.6 Understanding the Dependency Line

The new line is:
```kotlin
implementation(libs.glide)
```

Here is how this connects:
1. `libs` refers to the version catalog file (`libs.versions.toml`)
2. `.glide` refers to the library entry named `glide` that we added in the `[libraries]` section
3. `implementation(...)` tells Gradle to include this library when building the app

After adding this line, **sync your Gradle files** by clicking the "Sync Now" banner that appears at the top of Android Studio, or by going to **File > Sync Project with Gradle Files**. This downloads the Glide library so your code can use it.

---

## Step 2: Fetch Profile Picture URL from Firebase

Currently, our code only fetches the user's `userName` from Firebase when preparing to submit a post. We need to also fetch the `profilePicUrl` so it can be included with each post.

### 2.1 Understanding the Data Change

In Lesson 12, our Firebase listener was set up to listen to a single field:

```kotlin
// OLD -- Lesson 12 approach
database.child("users").child(currentUserId).child("userName")
    .addValueEventListener(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            currentUsername = snapshot.getValue(String::class.java) ?: ""
        }
        override fun onCancelled(error: DatabaseError) {}
    })
```

This listener points directly at the `userName` child node. The snapshot it receives contains only the username string.

Now we need **two** pieces of data: `userName` and `profilePicUrl`. Instead of setting up two separate listeners (one for each field), we can listen to the **entire user node** and then read individual children from the snapshot:

```kotlin
// NEW -- Listen to the whole user node
database.child("users").child(currentUserId)
    .addValueEventListener(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            currentUsername = snapshot.child("userName").getValue(String::class.java) ?: ""
            currentProfilePicUrl = snapshot.child("profilePicUrl").getValue(String::class.java) ?: ""
        }
        override fun onCancelled(error: DatabaseError) {}
    })
```

Notice the key differences:

| Aspect | Old (Lesson 12) | New (Lesson 13) |
|--------|-----------------|-----------------|
| Listener path | `users/{userId}/userName` | `users/{userId}` |
| Snapshot contains | Just the username string | The entire user object with all fields |
| Reading data | `snapshot.getValue(String::class.java)` | `snapshot.child("userName").getValue(String::class.java)` |
| Fields retrieved | 1 (userName) | 2 (userName + profilePicUrl) |

This approach is more efficient when you need multiple fields from the same parent node, because you only set up one listener instead of several.

### 2.2 Understanding the Post Data Change

We also need to update the `postMap` that gets saved to Firebase when a user submits a post. In Lesson 12, each post stored two fields:

```kotlin
// OLD -- Lesson 12
val postMap = hashMapOf<String, Any>(
    "text" to postText,
    "username" to currentUsername
)
```

Now we add a third field so the profile picture URL travels with the post:

```kotlin
// NEW -- Lesson 13
val postMap = hashMapOf<String, Any>(
    "text" to postText,
    "username" to currentUsername,
    "profilePicUrl" to currentProfilePicUrl
)
```

This means each post in your Firebase database will now look like:

```json
{
  "posts": {
    "some-unique-post-id": {
      "text": "Hello everyone!",
      "username": "coolcoolcool",
      "profilePicUrl": "https://example.com/photo.jpg"
    }
  }
}
```

---

## Step 3: Update the Post Display with Profile Pictures and Reply Button

This is the biggest change in this lesson. We are replacing the simple single-line `TextView` for each post with a richer layout that includes a profile picture, structured text, a Reply button, and a placeholder for replies.

### 3.1 Understanding Programmatic View Creation

In previous lessons, you defined your UI in XML layout files. In this step, we create views **programmatically** -- meaning we build them in Kotlin code instead of XML. This is useful when the number of views is dynamic (we do not know how many posts there will be at compile time).

The layout structure for each post will be:

```
postCard (vertical LinearLayout)
  |
  +-- topRow (horizontal LinearLayout)
  |     |
  |     +-- profilePic (ImageView, 48dp circle)
  |     +-- textContainer (vertical LinearLayout)
  |           |
  |           +-- usernameView (TextView, bold)
  |           +-- postTextView (TextView)
  |
  +-- replyButton (Button)
  +-- layoutReplies (empty vertical LinearLayout -- placeholder)
```

This is a **nested layout** approach: LinearLayouts inside other LinearLayouts. The `topRow` is horizontal (profile picture on the left, text on the right), and everything else stacks vertically.

### 3.2 Understanding Density-Independent Pixels

You will see this pattern in the code:

```kotlin
val size = (48 * resources.displayMetrics.density).toInt()
```

Android screens come in many sizes and resolutions. A "pixel" on a low-resolution phone is much larger than a "pixel" on a high-resolution phone. To make things look the same size on all devices, Android uses **density-independent pixels (dp)**. The `resources.displayMetrics.density` value is a multiplier that converts dp to actual pixels for the current device. For example:
- On a standard screen (1x density): `48 * 1.0 = 48` pixels
- On a high-density screen (2x density): `48 * 2.0 = 96` pixels
- On an extra-high-density screen (3x density): `48 * 3.0 = 144` pixels

The image looks the same physical size on all devices even though the pixel count is different.

### 3.3 Understanding Log.d()

The Reply button uses `Log.d()` to print a debug message:

```kotlin
Log.d("ContentUpload", "Reply clicked on post by $username")
```

`Log.d()` is Android's debug logging function. It takes two arguments:

| Argument | Purpose | Example |
|----------|---------|---------|
| Tag | A label to identify where the log came from | `"ContentUpload"` |
| Message | The actual message to log | `"Reply clicked on post by coolcoolcool"` |

You can view these messages in Android Studio's **Logcat** window (usually at the bottom of the IDE). This is extremely useful during development because you can verify that buttons are being clicked, values are correct, and code paths are being reached -- all without changing the visible UI.

### 3.4 Understanding Placeholder Scaffolding

The empty `layoutReplies` LinearLayout at the bottom of each post card is a **placeholder** or **scaffold**. It does not do anything yet -- it is just an empty container. In a future lesson, you will add reply functionality that populates this container with reply views.

This is a common development pattern: you set up the structural foundation now so that adding the feature later requires less refactoring. The Reply button is part of this scaffolding too -- right now it only logs a message, but later it will trigger the reply input UI.

### 3.5 Replace ContentUploadActivity.kt

Now that you understand all the concepts, let's put it all together. Open `app/src/main/java/com/example/lesson3/ContentUploadActivity.kt` and replace the **entire contents** with the following:

```kotlin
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
```

### 3.6 Understanding the Changes

Let's walk through everything that is different from the Lesson 12 version.

**New imports:**

```kotlin
import android.util.Log              // For debug logging
import android.widget.ImageView       // For the profile picture
import com.bumptech.glide.Glide       // The Glide image loading library
```

These three imports bring in the tools we need: `Log` for debug output, `ImageView` for displaying images in the UI, and `Glide` for loading images from URLs.

**New class-level variable:**

```kotlin
private var currentProfilePicUrl: String = ""
```

This stores the current user's profile picture URL so it can be included when submitting a post, just like `currentUsername` stores the username.

**Updated Firebase listener (fetching user data):**

The listener changed from pointing at `users/{userId}/userName` to pointing at `users/{userId}`. This lets us read both `userName` and `profilePicUrl` from a single snapshot (as explained in Step 2.1).

**Updated post submission (postMap):**

The HashMap now includes `"profilePicUrl" to currentProfilePicUrl` as a third field.

**Completely rewritten fetchAllPosts():**

This is where most of the new code lives. Instead of creating a simple `TextView` for each post, we now build a structured card with multiple nested views. Here is a breakdown of each piece:

1. **Reading profilePicUrl from the snapshot:**
   ```kotlin
   val profilePicUrl = postSnapshot.child("profilePicUrl").getValue(String::class.java) ?: ""
   ```

2. **Creating the post card container:**
   ```kotlin
   val postCard = LinearLayout(this@ContentUploadActivity).apply {
       orientation = LinearLayout.VERTICAL
       setPadding(0, 16, 0, 16)
   }
   ```
   This is the outermost container for a single post. It stacks everything vertically.

3. **Creating the top row:**
   ```kotlin
   val topRow = LinearLayout(this@ContentUploadActivity).apply {
       orientation = LinearLayout.HORIZONTAL
       setPadding(0, 0, 0, 8)
   }
   ```
   This row arranges the profile picture and text side by side horizontally.

4. **Creating and sizing the profile picture ImageView:**
   ```kotlin
   val profilePic = ImageView(this@ContentUploadActivity).apply {
       val size = (48 * resources.displayMetrics.density).toInt()
       layoutParams = LinearLayout.LayoutParams(size, size).apply {
           marginEnd = (12 * resources.displayMetrics.density).toInt()
       }
       scaleType = ImageView.ScaleType.CENTER_CROP
   }
   ```
   The image is 48dp square with 12dp of margin on the right. `CENTER_CROP` ensures the image fills the square without distortion.

5. **Loading the image with Glide:**
   ```kotlin
   if (profilePicUrl.isNotEmpty()) {
       Glide.with(this@ContentUploadActivity)
           .load(profilePicUrl)
           .circleCrop()
           .into(profilePic)
   }
   ```
   Let's break this chain down:

   | Method | Purpose |
   |--------|---------|
   | `Glide.with(this@ContentUploadActivity)` | Tells Glide which Activity's lifecycle to tie into (so it stops loading if the Activity is destroyed) |
   | `.load(profilePicUrl)` | The URL of the image to download |
   | `.circleCrop()` | Crops the image into a circle -- perfect for profile pictures |
   | `.into(profilePic)` | The ImageView where the loaded image should be placed |

   The `if` check prevents Glide from attempting to load an empty string as a URL.

6. **Creating the text container with username and post text:**
   ```kotlin
   val textContainer = LinearLayout(this@ContentUploadActivity).apply {
       orientation = LinearLayout.VERTICAL
       layoutParams = LinearLayout.LayoutParams(
           LinearLayout.LayoutParams.MATCH_PARENT,
           LinearLayout.LayoutParams.WRAP_CONTENT
       )
   }
   ```
   `MATCH_PARENT` for width makes the text container fill all remaining horizontal space next to the profile picture. `WRAP_CONTENT` for height means it only takes as much vertical space as needed.

7. **Bold username and post text:**
   ```kotlin
   val usernameView = TextView(this@ContentUploadActivity).apply {
       this.text = username
       textSize = 14f
       setTypeface(null, android.graphics.Typeface.BOLD)
   }
   ```
   `setTypeface(null, android.graphics.Typeface.BOLD)` makes the username text bold while keeping the default font.

8. **Reply button with Log.d:**
   ```kotlin
   val replyButton = Button(this@ContentUploadActivity).apply {
       this.text = "Reply"
       setOnClickListener {
           Log.d("ContentUpload", "Reply clicked on post by $username")
       }
   }
   ```
   For now, clicking Reply only prints a debug message. You can see it in Logcat.

9. **Empty replies layout:**
   ```kotlin
   val layoutReplies = LinearLayout(this@ContentUploadActivity).apply {
       orientation = LinearLayout.VERTICAL
   }
   ```
   This empty container will hold reply views in a future lesson.

10. **Assembling the views:**
    ```kotlin
    textContainer.addView(usernameView)
    textContainer.addView(postTextView)

    topRow.addView(profilePic)
    topRow.addView(textContainer)

    postCard.addView(topRow)
    postCard.addView(replyButton)
    postCard.addView(layoutReplies)

    postsContainer.addView(postCard)
    ```
    Views are assembled from the inside out. First the text container gets its children, then the top row gets its children, then the post card gets the top row, button, and replies layout, and finally the post card is added to the main posts container on screen.

**A note on `this@ContentUploadActivity`:**

You will see `this@ContentUploadActivity` used frequently instead of just `this`. This is because we are inside a lambda or anonymous class (the `ValueEventListener`), where `this` refers to the listener object, not the Activity. The `@ContentUploadActivity` qualifier tells Kotlin that we specifically mean the Activity instance, which is needed for creating views and loading images.

---

## Step 4: Test Your App

Run your app and test the updated posts page:

1. **Sync Gradle** -- Make sure you synced your Gradle files after adding the Glide dependency (look for any sync errors in the Build output)
2. **Build and run** the app on your emulator or device
3. **Log in** to your app
4. **Navigate to the Posts page** using the menu
5. **Submit a new post** -- Type something and tap the submit button
6. **Verify the post appears** with a profile picture (if your user has a `profilePicUrl` in Firebase), bold username, and post text
7. **Tap the Reply button** on any post
8. **Open Logcat** in Android Studio (View > Tool Windows > Logcat) and filter by "ContentUpload" -- you should see the debug message: `Reply clicked on post by [username]`
9. **Check Firebase Console** -- Open your Realtime Database and verify that new posts now include a `profilePicUrl` field alongside `text` and `username`

> **Tip:** If you do not have a `profilePicUrl` in your user's Firebase data, the profile picture area will just be empty. You can manually add a profile picture URL in the Firebase Console for testing. Navigate to **Realtime Database > users > [your userId]** and add a new field: key = `profilePicUrl`, value = any valid image URL (for example, a placeholder image from `https://picsum.photos/200`).

---

## Step 5: Open Work Time

The remainder of this lesson is dedicated to open work time. Use this time to:

- **Experiment** with the code you have written so far
- **Test different scenarios** -- What happens with very long posts? What if a user has no profile picture?
- **Explore the Firebase Console** -- Look at how your data is structured and think about what other data you might want to store
- **Screen share** with your instructor or classmates to get feedback on your app
- **Plan ahead** -- Think about how the Reply feature will work in the next lesson. What data would a reply need (text, username, which post it belongs to)?

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Build error: "Unresolved reference: glide" | Make sure you added the `glide` entry in both the `[versions]` and `[libraries]` sections of `libs.versions.toml`, and that you synced Gradle |
| Build error: "Unresolved reference: Glide" (capital G) | Make sure you added `implementation(libs.glide)` in `app/build.gradle.kts` and synced Gradle |
| Profile pictures not showing | Verify that posts in Firebase actually have a `profilePicUrl` field with a valid image URL. Check Logcat for any Glide errors |
| App crashes when opening Posts page | Check Logcat for the error. Common causes: missing internet permission (should already be in your manifest from Firebase), or a null reference if you forgot to add `currentProfilePicUrl` variable |
| Reply button does nothing visible | That is expected! The Reply button currently only writes to Logcat. Open the Logcat window and filter by "ContentUpload" to see the message |
| Posts still showing old format (username: text) | Make sure you replaced the entire `ContentUploadActivity.kt` file, including the `fetchAllPosts()` method |
| Gradle sync fails | Check that your `libs.versions.toml` is valid TOML format -- no missing quotes, commas, or brackets. Each entry should be on its own line |
| Profile picture is square, not circular | Make sure you included `.circleCrop()` in the Glide chain before `.into(profilePic)` |

---

## Summary of Changes

### Modified Files

| File | What Changed |
|------|-------------|
| `gradle/libs.versions.toml` | Added Glide version (`4.16.0`) in `[versions]` and Glide library entry in `[libraries]` |
| `app/build.gradle.kts` | Added `implementation(libs.glide)` to the dependencies block |
| `ContentUploadActivity.kt` | Added `currentProfilePicUrl` variable; changed Firebase listener to fetch whole user node (userName + profilePicUrl); updated postMap to include profilePicUrl; rewrote `fetchAllPosts()` to display profile pictures with Glide, structured post cards with nested LinearLayouts, Reply button with Log.d, and empty replies placeholder |

---

## Key Concepts Covered

- **Glide** -- A third-party image loading library that handles downloading, caching, resizing, and transforming images from URLs
- **Version catalog (`libs.versions.toml`)** -- A centralized file for managing all library versions in an Android project, with `[versions]`, `[libraries]`, and `[plugins]` sections
- **Listening to a parent node vs. a child node** -- Fetching an entire user object from Firebase instead of a single field, allowing you to read multiple children from one snapshot
- **Programmatic view creation** -- Building UI elements in Kotlin code (rather than XML) when the number of views is dynamic
- **Nested LinearLayouts** -- Combining horizontal and vertical LinearLayouts to create complex layouts programmatically
- **Density-independent pixels (dp)** -- Using `resources.displayMetrics.density` to convert dp values to actual pixels so UI elements look the same size on all screen densities
- **`Log.d()` for debug logging** -- Writing messages to Logcat that you can view in Android Studio, useful for verifying code behavior without changing the UI
- **Placeholder scaffolding** -- Adding empty UI containers and minimal button handlers as structural groundwork for features that will be implemented in future lessons
- **`Glide.circleCrop()`** -- A Glide transformation that crops images into circles, commonly used for profile pictures
- **`this@ClassName` syntax** -- Kotlin's way of referencing a specific outer class when inside a lambda or anonymous class where `this` would otherwise refer to the inner object
