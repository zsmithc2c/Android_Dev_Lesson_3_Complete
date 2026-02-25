# Lesson 11: Content Upload

## Overview

In Lesson 11, you will build a **Content Upload page** where users can write and submit text posts. You'll create a brand new Activity with its own layout, add it to your app's navigation menu, and connect it to Firebase Realtime Database so that posts are saved and persist across sessions. By the end of this lesson, users will be able to navigate to the Content Upload page, type a post, tap Submit, and see both the post appear on screen and the data saved in Firebase.

## Learning Objectives

- Create a new Activity and XML layout from scratch
- Build a content posting interface with EditText, Button, and ScrollView
- Dynamically create and add views to a LinearLayout in Kotlin
- Use `UUID.randomUUID()` to generate unique post IDs
- Save post data to Firebase Realtime Database using `setValue()`
- Register a new Activity in `AndroidManifest.xml`
- Add a new item to the app's options menu for navigation

## Prerequisites

- Completed Lesson 10 (profile save functionality with Firebase)
- Working Firebase project with Authentication and Realtime Database enabled
- Your `google-services.json` file configured in your project

> **Important (GitHub users):** The `google-services.json` file is not included in this repo because it contains Firebase project credentials unique to each student. If you downloaded this code from GitHub, you must add your own `google-services.json` file to the `app/` directory before building. You can download it from your [Firebase Console](https://console.firebase.google.com/) under **Project Settings > General > Your apps > google-services.json**.

---

## Step 1: Create the Content Upload Layout

First, we need to design the user interface for our content upload page. This layout will include a title, a text input area where users can type their posts, a submit button, and a scrollable area to display the posts.

### 1.1 Create the Layout File

Create a new file at `app/src/main/res/layout/activity_content_upload.xml` and add the following:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/contentUploadLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#F5F5F5"
    android:padding="24dp">

    <TextView
        android:id="@+id/contentUploadTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Content Upload"
        android:textSize="28sp"
        android:textStyle="bold"
        android:textColor="#333333"
        android:fontFamily="sans-serif-medium"
        android:layout_marginTop="24dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <EditText
        android:id="@+id/editTextPost"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:hint="What's on your mind?"
        android:inputType="textMultiLine"
        android:minLines="3"
        android:padding="16dp"
        android:textSize="16sp"
        android:layout_marginTop="24dp"
        android:background="@android:drawable/edit_text"
        app:layout_constraintTop_toBottomOf="@id/contentUploadTitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <Button
        android:id="@+id/submitButton"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="Submit Post"
        android:textSize="16sp"
        android:layout_marginTop="16dp"
        android:backgroundTint="#6200EE"
        app:layout_constraintTop_toBottomOf="@id/editTextPost"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <ScrollView
        android:id="@+id/postsScrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="24dp"
        app:layout_constraintTop_toBottomOf="@id/submitButton"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:id="@+id/postsContainer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical" />

    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 1.2 Understanding the Layout

Here's what each element does:

| Element | ID | Purpose |
|---------|-----|---------|
| `TextView` | `contentUploadTitle` | Page title — "Content Upload" |
| `EditText` | `editTextPost` | Multi-line text input where users type their posts |
| `Button` | `submitButton` | Button to submit the post |
| `ScrollView` | `postsScrollView` | Makes the posts area scrollable when content exceeds the screen |
| `LinearLayout` | `postsContainer` | Container inside the ScrollView where posts will be added dynamically |

### 1.3 Why ScrollView + LinearLayout?

When we display posts on the page, we want them to appear in a **vertical list** that users can scroll through. Here's how the two elements work together:

- **LinearLayout** (with `orientation="vertical"`) allows us to add views one after another, stacking them vertically. Each time we add a new post, it appears below the previous one.
- **ScrollView** wraps the LinearLayout so that when the posts exceed the screen size, the user can scroll down to see all of them.

> **Note:** The LinearLayout starts out empty — we'll add posts to it dynamically using Kotlin code. There are no child elements defined in the XML because the posts don't exist yet!

---

## Step 2: Create the ContentUploadActivity

Now we need the Kotlin code that powers our content upload page. This Activity will handle capturing text from the EditText and displaying it on the page.

### 2.1 Create the Kotlin File

Create a new file at `app/src/main/java/com/example/lesson3/ContentUploadActivity.kt` (use your own package name if different). Start with this initial version that only handles **local display** — we'll add Firebase in a later step:

```kotlin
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

class ContentUploadActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_content_upload)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.contentUploadLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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

                // Clear the input field
                postInput.text.clear()
            } else {
                Toast.makeText(this, "Post cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
```

### 2.2 Understanding the Code

Let's break down what's happening:

**Connecting to the layout elements:**
```kotlin
val postInput = findViewById<EditText>(R.id.editTextPost)
val submitButton = findViewById<Button>(R.id.submitButton)
val postsContainer = findViewById<LinearLayout>(R.id.postsContainer)
```
We use `findViewById` to get references to the EditText, Button, and LinearLayout from our XML layout. This is the same pattern we've used in ProfileActivity and MainActivity.

**Handling the submit button click:**
```kotlin
submitButton.setOnClickListener {
    val postText = postInput.text.toString()
    // ...
}
```
When the user taps "Submit Post", we grab whatever text they typed into the EditText and convert it to a String.

**Dynamically creating a TextView:**
```kotlin
val postView = TextView(this).apply {
    text = postText
    textSize = 16f
    setPadding(0, 16, 0, 16)
}
postsContainer.addView(postView)
```
This is a new concept! Instead of defining a TextView in XML, we're **creating one programmatically** in Kotlin:

1. `TextView(this)` — Creates a new TextView. The `this` refers to the current Activity (which provides the context needed to create UI elements).
2. `.apply { ... }` — A Kotlin scope function that lets us configure the TextView's properties in a clean block.
3. `text = postText` — Sets the text to whatever the user typed.
4. `textSize = 16f` — Sets the font size to 16sp.
5. `setPadding(0, 16, 0, 16)` — Adds padding above and below the text to visually separate posts.
6. `postsContainer.addView(postView)` — Adds this new TextView as a child of our LinearLayout. It appears at the bottom of the list.

**Clearing the input:**
```kotlin
postInput.text.clear()
```
After adding the post, we clear the EditText so the user can type a new one.

### 2.3 Test the Local Display

At this point, you can run your app, navigate to the Content Upload page, type some text, and tap Submit. You should see your text appear below the button. Try submitting several posts — they should stack vertically.

**But there's a problem:** Close your app completely and reopen it. What happens to your posts? They're gone! That's because we're only storing them in the app's current session memory. In Step 5, we'll fix this by saving posts to Firebase.

---

## Step 3: Register the Activity in AndroidManifest

Every Activity in your app **must be registered** in the `AndroidManifest.xml` file. Without this registration, Android won't know the Activity exists and your app will crash when you try to navigate to it.

### 3.1 Update AndroidManifest.xml

Open `app/src/main/AndroidManifest.xml` and add the `ContentUploadActivity` entry. Here is the complete updated file:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Lesson3">
        <activity
            android:name=".ContentUploadActivity"
            android:exported="false" />
        <activity
            android:name=".ProfileActivity"
            android:exported="false" />
        <activity
            android:name=".LoginActivity"
            android:exported="false" />
        <activity
            android:name=".SignUpActivity"
            android:exported="false" />
        <activity
            android:name=".SettingsActivity"
            android:exported="false" />
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

### 3.2 What We Added

The new line is:
```xml
<activity
    android:name=".ContentUploadActivity"
    android:exported="false" />
```

- `android:name=".ContentUploadActivity"` — The class name of our new Activity (the `.` prefix means it's in the app's package).
- `android:exported="false"` — This Activity is not accessible from outside our app. Only `MainActivity` has `exported="true"` because it's the app's entry point (launcher activity).

---

## Step 4: Add Menu Navigation

Right now there's no way for users to get to the Content Upload page from within the app. We need to add it to the **options menu** in the top-right corner of the action bar — the same menu where the "Profile" option lives.

### 4.1 Update menu_main.xml

Open `app/src/main/res/menu/menu_main.xml` and add a new menu item for Content Upload:

```xml
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/menu_profile"
        android:title="Profile" />
    <item
        android:id="@+id/menu_content_upload"
        android:title="Content Upload" />
</menu>
```

### 4.2 Update MainActivity.kt

Open `app/src/main/java/com/example/lesson3/MainActivity.kt` and update the `onOptionsItemSelected` method to handle the new menu item. Replace the **entire file** with:

```kotlin
package com.example.lesson3

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebaseAuth = FirebaseAuth.getInstance()

        // If user is not logged in, redirect to LoginActivity
        if (firebaseAuth.currentUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Welcome message - display the user's email
        val welcomeMessage = findViewById<TextView>(R.id.welcomeMessage)
        welcomeMessage.text = "Welcome, ${firebaseAuth.currentUser?.email}"

        // Navigation to Settings
        val navigationButton = findViewById<Button>(R.id.navigationButton)
        navigationButton.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // Logout
        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            firebaseAuth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_profile -> {
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.menu_content_upload -> {
                val intent = Intent(this, ContentUploadActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
```

### 4.3 What We Added

The only change is a new case in the `when` block inside `onOptionsItemSelected`:

```kotlin
R.id.menu_content_upload -> {
    val intent = Intent(this, ContentUploadActivity::class.java)
    startActivity(intent)
    true
}
```

This follows the exact same pattern as the Profile navigation:
1. `R.id.menu_content_upload` — Matches the ID we set in `menu_main.xml`
2. `Intent(this, ContentUploadActivity::class.java)` — Creates an explicit Intent to navigate to our new Activity
3. `startActivity(intent)` — Launches the Activity
4. `true` — Tells Android we handled this menu item

---

## Step 5: Connect Posts to Firebase

Right now, posts only exist in the app's current session — they disappear when you close the app. Let's fix that by saving each post to Firebase Realtime Database so they persist across sessions.

### 5.1 Understanding UUID

When we save posts to Firebase, each post needs a **unique identifier** so that posts don't overwrite each other. We'll use `UUID.randomUUID().toString()` to generate these IDs.

**UUID** stands for **Universally Unique Identifier**. It generates a random string like `"550e8400-e29b-41d4-a716-446655440000"` that is virtually guaranteed to be unique. This ensures that even if two users submit posts at the exact same time, they'll each get their own entry in the database.

### 5.2 Understanding the Database Structure

When we save a post, it will be stored in Firebase under a `posts` node like this:

```json
{
  "posts": {
    "550e8400-e29b-41d4-a716-446655440000": "This is my first post!",
    "7c9e6679-7425-40de-944b-e07fc1f90ae7": "Hello everyone!"
  }
}
```

Each post has:
- A **unique ID** (the UUID) as the key
- The **post text** as the value

### 5.3 Update ContentUploadActivity.kt

Now replace the **entire contents** of `ContentUploadActivity.kt` with the following, which adds Firebase saving:

```kotlin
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
```

### 5.4 Understanding the Changes

Here's what we added compared to the local-only version:

**New imports:**
```kotlin
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.UUID
```
- `FirebaseAuth` — To identify the current user (we'll use this more in the next lesson)
- `FirebaseDatabase` — To access the Realtime Database
- `UUID` — To generate unique post IDs

**New class property:**
```kotlin
private lateinit var firebaseAuth: FirebaseAuth
```
And in `onCreate`:
```kotlin
firebaseAuth = FirebaseAuth.getInstance()
```

**The Firebase save code (inside the submit click listener):**
```kotlin
// Save the post to Firebase
val database = FirebaseDatabase.getInstance().reference
val postId = UUID.randomUUID().toString()
database.child("posts").child(postId).setValue(postText)
    .addOnSuccessListener {
        Toast.makeText(this, "Post submitted!", Toast.LENGTH_SHORT).show()
    }
```

Let's walk through this step by step:

1. `FirebaseDatabase.getInstance().reference` — Gets a reference to the root of your Firebase Realtime Database
2. `UUID.randomUUID().toString()` — Generates a unique ID string for this post
3. `database.child("posts")` — Navigates to the "posts" node in the database
4. `.child(postId)` — Creates a child node with our unique ID
5. `.setValue(postText)` — Saves the post text at that location
6. `.addOnSuccessListener { ... }` — When the save succeeds, shows a Toast message

---

## Step 6: Test Your App

Run your app and test the complete content upload flow:

1. **Log in** to your app
2. **Tap the three-dot menu** in the top-right corner
3. **Select "Content Upload"** — you should see the new Content Upload page
4. **Type a post** in the text field (e.g., "Hello, this is my first post!")
5. **Tap "Submit Post"**
6. **Verify the post appears** on the page below the button
7. **Look for the Toast message** — you should see "Post submitted!"
8. **Open your Firebase Console** > **Realtime Database** and verify the post appears under a `posts` node
9. **Submit a few more posts** and confirm each one gets its own unique ID in Firebase
10. **Close and reopen the app** — notice that the posts disappear from the screen (we'll fix this in the next lesson by fetching posts from Firebase on startup!)

### Troubleshooting

| Issue | Solution |
|-------|----------|
| "Content Upload" doesn't appear in the menu | Make sure you added the new `<item>` in `menu_main.xml` with ID `menu_content_upload` |
| App crashes when selecting Content Upload | Check that `ContentUploadActivity` is registered in `AndroidManifest.xml` |
| Post doesn't appear on screen | Verify your `postsContainer.addView(postView)` line is correct and the LinearLayout ID matches |
| Toast doesn't appear / post not in Firebase | Check that your Realtime Database is still in test mode. Also verify the `setValue()` and `addOnSuccessListener` code |
| Posts disappear after reopening the app | This is expected! We're only displaying posts locally for now. In the next lesson, we'll fetch saved posts from Firebase |

---

## Summary of Changes

### New Files
| File | What It Does |
|------|-------------|
| `activity_content_upload.xml` | Layout with title, multi-line EditText for post input, Submit button, and a ScrollView containing a LinearLayout for displaying posts |
| `ContentUploadActivity.kt` | Activity that captures text input, displays posts locally as dynamically created TextViews, and saves each post to Firebase with a unique UUID |

### Modified Files
| File | What Changed |
|------|-------------|
| `menu_main.xml` | Added a "Content Upload" menu item with ID `menu_content_upload` |
| `MainActivity.kt` | Added a new case in `onOptionsItemSelected` to navigate to `ContentUploadActivity` when the Content Upload menu item is selected |
| `AndroidManifest.xml` | Registered `ContentUploadActivity` so Android knows it exists |

### Key Concepts Covered
- **Creating an Activity from scratch** — New Kotlin class extending `AppCompatActivity` with a corresponding XML layout
- **ScrollView + LinearLayout** — Combining these to create a scrollable list of dynamically added content
- **Dynamic view creation** — Using `TextView(this).apply { ... }` to create and configure views in Kotlin code instead of XML
- **addView()** — Adding programmatically created views as children of a LinearLayout
- **UUID (Universally Unique Identifier)** — Generating unique strings to identify each post in the database
- **Firebase setValue()** — Saving data to a specific path in the Realtime Database
- **AndroidManifest registration** — Every Activity must be declared in the manifest
- **Options menu** — Adding new items to `menu_main.xml` and handling them in `onOptionsItemSelected`

## What's Next

In the next lesson, we'll enhance the content page by **fetching posts from Firebase** so they appear when you open the page, and we'll **include the poster's username** with each post to make the feed more social and interactive.
