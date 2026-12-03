package com.example.splitmonkey_1

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.util.Log
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.example.splitmonkey_1.FirestoreClass
import com.example.splitmonkey_1.User
import kotlinx.coroutines.launch


class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    public override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser //We are not checking if user is signed in
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance() //initialize

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val editTextUsername = findViewById<EditText>(R.id.nameInput)
        val editTextEmail = findViewById<EditText>(R.id.emailInput) //both in register and login
        val editTextDate = findViewById<EditText>(R.id.dateInput)
        val editTextPassword = findViewById<EditText>(R.id.passwordInput)
        val checkbox = findViewById<CheckBox>(R.id.passwordShow)
        setupPasswordToggle(checkbox, editTextPassword)
        //REQUIREMENTS
        //6-30 characters
        //uppercase, lowercase and a number

        val registerBtn = findViewById<Button>(R.id.registerBtn)
        val progress = findViewById<ProgressBar>(R.id.progressBar)
        val login = findViewById<TextView>(R.id.backLogin)

        registerBtn.setOnClickListener {
            progress.visibility = View.VISIBLE
            val name = editTextUsername.text.toString()
            val email = editTextEmail.text.toString()
            val dateOfBirth = editTextDate.text.toString()
            val password = editTextPassword.text.toString()


            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Enter email!", Toast.LENGTH_SHORT).show()
            }
            if (TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Enter password!", Toast.LENGTH_SHORT).show()
            }

            //Code from Firebase Authenticator
            auth.createUserWithEmailAndPassword(
                email,
                password
            )  //Method checks password REQUIREMENTS
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        progress.visibility = View.GONE
                        val firebaseUser: FirebaseUser = task.result!!.user!!
                        val currentUser = auth.currentUser //doesn't store in the cloud
                        Toast.makeText(
                            this,
                            "You are registered successfully.",
                            Toast.LENGTH_LONG
                        ).show()

                        //Connect username and other data to firebase
                        val user = User(    //User class
                            id = firebaseUser.uid,
                            name = name,
                            email = email,
                            dateOfBirth = dateOfBirth
                        )


                        lifecycleScope.launch {
                            try {   //CREATE INSTANCE OF FIRESTORE CLASS
                                    //Creates collection and map
                                val firestoreClass = FirestoreClass()
                                firestoreClass.registerOrUpdateUser(user)
                                Toast.makeText(this@RegisterActivity, "Data saved successfully!", Toast.LENGTH_SHORT).show()

                                auth.signOut()
                                val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                                startActivity(intent)
                                finish()
                            } catch (e: Exception) {
                                Toast.makeText(this@RegisterActivity, "Failed to save data: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }

                        Handler(Looper.getMainLooper()).postDelayed({
                            if (!isFinishing && !isDestroyed) {
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }

                        }, 2000L)
                    } else {
                        progress.visibility = View.GONE
                        // If sign in fails, display a message to the user.
                        Log.w(TAG, "createUserWithEmail:failure", task.exception)
                        Toast.makeText(
                            baseContext,
                            "Authentication failed.",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }

                }
        }

        login.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}

