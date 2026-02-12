# Lesson 10: Navigation and User Profile

## Overview

In Lesson 10, you will finalize the user profile functionality by adding a **Save button** to the Profile page and using Firebase's `setValue()` method to save profile information to the Realtime Database. By the end of this lesson, users will be able to type their full name and username, tap Save, and see that data stored in Firebase. You'll also brainstorm ideas for a content uploading page that will be built in a future lesson.

## Learning Objectives

- Add a Save button to the Profile Activity layout
- Capture user input from EditText fields in Kotlin
- Use Firebase's `setValue()` method to write data to the Realtime Database
- Understand how data is structured under `users/{userId}` in the database
- Begin conceptualizing a content uploading page

## Prerequisites

- Completed Lesson 8 (profile page with Firebase Realtime Database connection)
- Working Firebase project with Authentication and Realtime Database enabled
- Your `google-services.json` file configured in your project

> **Important (GitHub users):** The `google-services.json` file is not included in this repo because it contains Firebase project credentials unique to each student. If you downloaded this code from GitHub, you must add your own `google-services.json` file to the `app/` directory before building. You can download it from your [Firebase Console](https://console.firebase.google.com/) under **Project Settings > General > Your apps > google-services.json**.

---

## Step 1: Review the Profile Layout

Let's start by reviewing what we already have in our profile page layout.

### 1.1 Open the Layout File

Open `app/src/main/res/layout/activity_profile.xml`. You should see the layout we created in Lesson 8 with:

| Element | ID | Purpose |
|---------|-----|---------|
| `TextView` | `profileTitle` | Page title "My Profile" |
| `ImageView` | `profileImageView` | Placeholder for profile picture |
| `EditText` | `editTextFullName` | Input field for the user's full name |
| `EditText` | `editTextProfileUsername` | Input field for the username |
| `EditText` | `editTextProfileEmail` | Input field for the email |

### 1.2 What's Missing?

Right now, the user can type into these fields, but there's **no way to save** the information. We need to add a **Save button** that the user can tap to send their profile data to Firebase.

### 1.3 Add the Save Button

We need to add a `Button` at the bottom of the layout, below the email field. Replace the **entire contents** of `activity_profile.xml` with the following:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/profileLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#F5F5F5"
    android:padding="24dp">

    <TextView
        android:id="@+id/profileTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="My Profile"
        android:textSize="28sp"
        android:textStyle="bold"
        android:textColor="#333333"
        android:fontFamily="sans-serif-medium"
        android:layout_marginTop="24dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <ImageView
        android:id="@+id/profileImageView"
        android:layout_width="100dp"
        android:layout_height="100dp"
        android:layout_marginTop="24dp"
        android:src="@mipmap/ic_launcher_round"
        android:contentDescription="Profile Picture"
        app:layout_constraintTop_toBottomOf="@id/profileTitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <EditText
        android:id="@+id/editTextFullName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:hint="Full Name"
        android:inputType="textPersonName"
        android:padding="16dp"
        android:textSize="16sp"
        android:layout_marginTop="24dp"
        android:background="@android:drawable/edit_text"
        app:layout_constraintTop_toBottomOf="@id/profileImageView"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <EditText
        android:id="@+id/editTextProfileUsername"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:hint="Username"
        android:inputType="text"
        android:padding="16dp"
        android:textSize="16sp"
        android:layout_marginTop="16dp"
        android:background="@android:drawable/edit_text"
        app:layout_constraintTop_toBottomOf="@id/editTextFullName"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <EditText
        android:id="@+id/editTextProfileEmail"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:hint="Email"
        android:inputType="textEmailAddress"
        android:padding="16dp"
        android:textSize="16sp"
        android:layout_marginTop="16dp"
        android:background="@android:drawable/edit_text"
        app:layout_constraintTop_toBottomOf="@id/editTextProfileUsername"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <Button
        android:id="@+id/saveButton"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="Save Profile"
        android:textSize="16sp"
        android:layout_marginTop="24dp"
        android:backgroundTint="#6200EE"
        app:layout_constraintTop_toBottomOf="@id/editTextProfileEmail"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 1.4 What We Added

The only new element is the `Button` at the bottom:

| Attribute | Value | Purpose |
|-----------|-------|---------|
| `android:id` | `@+id/saveButton` | ID we'll use to reference this button in Kotlin |
| `android:text` | `"Save Profile"` | The label displayed on the button |
| `android:backgroundTint` | `#6200EE` | Purple color to match our app's style |
| `app:layout_constraintTop_toBottomOf` | `@id/editTextProfileEmail` | Positions the button below the email field |

---

## Step 2: Review the Current ProfileActivity Code

Before making changes, let's understand what our `ProfileActivity.kt` currently does.

### 2.1 Open ProfileActivity.kt

Open `app/src/main/java/com/example/lesson3/ProfileActivity.kt` (use your own package name if different). The current code should look like this:

```kotlin
package com.example.lesson3

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var myRef: DatabaseReference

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

        // Obtain an instance of the Firebase Realtime Database
        database = FirebaseDatabase.getInstance()
        // Reference a specific location in the database
        myRef = database.getReference("message")

        // Write a test message to the database
        myRef.setValue("Hello, World!")

        // Profile fields
        val fullNameInput = findViewById<EditText>(R.id.editTextFullName)
        val usernameInput = findViewById<EditText>(R.id.editTextProfileUsername)
        val emailInput = findViewById<EditText>(R.id.editTextProfileEmail)
        val profileImage = findViewById<ImageView>(R.id.profileImageView)

        // Auto-fill email from Firebase Auth if available
        val user = firebaseAuth.currentUser
        if (user != null) {
            emailInput.setText(user.email)
        }
    }
}
```

### 2.2 What This Code Currently Does

Let's review the key parts:

- **Firebase Auth** (`firebaseAuth = FirebaseAuth.getInstance()`) — Gets the authentication instance so we can identify the current user
- **Firebase Database test** (`myRef.setValue("Hello, World!")`) — This was our test from Lesson 8 to verify the database connection works. We'll be **replacing** this with real profile data saving.
- **Profile fields** (`findViewById<EditText>(...)`) — Connects our Kotlin code to the XML layout elements
- **Auto-fill email** (`emailInput.setText(user.email)`) — Pre-fills the email field with the signed-in user's email

---

## Step 3: Update ProfileActivity to Save Profile Data

Now we'll update `ProfileActivity.kt` to:
1. Remove the test "Hello, World!" database write
2. Add a reference to our new Save button
3. Set up an `OnClickListener` on the Save button
4. Capture user inputs and save them to Firebase using `setValue()`

### 3.1 Understanding setValue()

`setValue()` is a Firebase method used to save data to a specific location in the database. It **overwrites** whatever is at that location with the new value you provide.

For example, this code:
```kotlin
database.child("users").child(currentUserId).child("fullName").setValue("Abed Nadir")
```

Would create (or update) this structure in your database:
```json
{
  "users": {
    "abc123userId": {
      "fullName": "Abed Nadir"
    }
  }
}
```

Let's break down the path:
- `database` — The root of your Firebase Realtime Database
- `.child("users")` — Navigate into a node called "users"
- `.child(currentUserId)` — Navigate into a node named after the current user's unique ID
- `.child("fullName")` — Navigate into a node called "fullName"
- `.setValue("Abed Nadir")` — Write the value at that location

### 3.2 Replace ProfileActivity.kt

Replace the **entire contents** of `ProfileActivity.kt` with the following:

```kotlin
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
```

### 3.3 Understanding the Changes

Let's walk through what's different from the old code:

**Removed: The test database write**

The old code had these lines that we no longer need:
```kotlin
// OLD - removed
private lateinit var database: FirebaseDatabase
private lateinit var myRef: DatabaseReference

database = FirebaseDatabase.getInstance()
myRef = database.getReference("message")
myRef.setValue("Hello, World!")
```
The "Hello, World!" test served its purpose in Lesson 8 — it proved our database connection worked. Now we're replacing it with real functionality.

**Added: New imports**

```kotlin
import android.widget.Button    // For the Save button
import android.widget.Toast     // For showing feedback messages
```
We added `Button` (to reference our new Save button) and `Toast` (to show a popup message when the save succeeds).

**Added: Save button reference**

```kotlin
val saveButton = findViewById<Button>(R.id.saveButton)
```
This connects our Kotlin code to the Save button we added in the XML layout.

**Added: Getting the current user's ID**

```kotlin
val currentUserId = firebaseAuth.currentUser?.uid ?: return
```
- `firebaseAuth.currentUser?.uid` — Gets the unique ID of the currently signed-in user
- `?: return` — If there's no signed-in user (uid is null), exit the function early. This is a safety check.

**Added: The Save button OnClickListener**

```kotlin
saveButton.setOnClickListener {
    val database = FirebaseDatabase.getInstance().reference

    val fullName = fullNameInput.text.toString()
    val userName = usernameInput.text.toString()

    val userRef = database.child("users").child(currentUserId)
    userRef.child("fullName").setValue(fullName)
    userRef.child("userName").setValue(userName)
        .addOnSuccessListener {
            Toast.makeText(baseContext, "Profile updated successfully.", Toast.LENGTH_SHORT).show()
        }
}
```

Here's what happens step by step when the user taps **Save Profile**:

1. `FirebaseDatabase.getInstance().reference` — Gets a reference to the root of the database
2. `fullNameInput.text.toString()` — Reads whatever the user typed into the Full Name field and converts it to a String
3. `usernameInput.text.toString()` — Same thing for the Username field
4. `database.child("users").child(currentUserId)` — Navigates to the path `users/{userId}` in the database
5. `.child("fullName").setValue(fullName)` — Saves the full name at `users/{userId}/fullName`
6. `.child("userName").setValue(userName)` — Saves the username at `users/{userId}/userName`
7. `.addOnSuccessListener { ... }` — When the database write succeeds, shows a Toast message saying "Profile updated successfully."

After saving, the data in your Firebase Console will look something like this:

```json
{
  "users": {
    "xYz123AbC456": {
      "fullName": "Abed Nadir",
      "userName": "coolcoolcool"
    }
  }
}
```

---

## Step 4: Test Your App

Run your app and test the complete profile save flow:

1. **Log in** to your app
2. **Tap the three-dot menu** in the top-right corner and select **Profile**
3. **Verify** that the Email field is auto-filled with your login email
4. **Type a full name** into the Full Name field (e.g., "Abed Nadir")
5. **Type a username** into the Username field (e.g., "coolcoolcool")
6. **Tap the "Save Profile" button**
7. **Look for the Toast message** — you should see "Profile updated successfully." at the bottom of the screen
8. **Open your Firebase Console** > **Realtime Database** and verify the data appears under `users/{yourUserId}`

> **Note:** You should see a `users` node in your database with your user ID as a child, and `fullName` and `userName` stored inside it.

### Troubleshooting

| Issue | Solution |
|-------|----------|
| Save button doesn't appear | Make sure you added the `<Button>` element in `activity_profile.xml` and it has the ID `saveButton` |
| Nothing happens when tapping Save | Check that you have `saveButton.setOnClickListener` in your Kotlin code |
| Toast message doesn't appear | Verify your `addOnSuccessListener` block is correct. Also check that your Realtime Database is still in test mode |
| Data not showing in Firebase Console | Make sure you're looking at the **Realtime Database** (not Firestore). Also verify your database is in test mode |
| App crashes on the Profile page | Check that `currentUserId` is not null — you must be logged in to use the Profile page |

---

## Step 5: Planning Ahead — Content Uploading

Now that profile saving is working, let's start thinking about the next feature: a **content uploading page**.

### Things to Consider

- **Page Design:** What would a content uploading page look like? What layout would give users the best experience?
- **Essential Elements:** What UI elements would you need? Text fields for descriptions? Buttons for uploading images? A preview area?
- **User Flow:** What steps would a user take to upload content? How would they choose an image or write a post?
- **Viewing Content:** How would users see their own content and content from others? A list? A grid? A feed?
- **Database Structure:** What information would you store for each piece of content (title, description, timestamp, image URL)?

> **Note:** This is a brainstorming section — you're not expected to build anything yet. Use this time to sketch out ideas and think about the design. In a future lesson, we'll start implementing the content uploading feature.

---

## Summary of Changes

### Modified Files
| File | What Changed |
|------|-------------|
| `activity_profile.xml` | Added a "Save Profile" `Button` below the email field |
| `ProfileActivity.kt` | Removed test "Hello, World!" write; added Save button with `OnClickListener` that captures user inputs and saves fullName and userName to Firebase using `setValue()` |

### Key Concepts Covered
- **setValue()** — Firebase method to write data to a specific location in the Realtime Database
- **Database paths** — Navigating the database tree with `.child("nodeName")` to reach the right location
- **OnClickListener** — Attaching a click handler to a button that runs code when the user taps it
- **getText().toString()** — Reading user input from an EditText field as a String
- **addOnSuccessListener** — Running code after a Firebase operation completes successfully
- **Toast** — A short popup message shown to the user for feedback
- **currentUser.uid** — The unique identifier for the currently signed-in Firebase user
