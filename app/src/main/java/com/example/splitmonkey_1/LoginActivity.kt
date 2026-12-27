package com.example.splitmonkey_1

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.BuildConfig
import com.google.firebase.firestore.firestore

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }




        val editTextEmail = findViewById<EditText>(R.id.emailInput) //both in register and login
        val editTextPassword = findViewById<EditText>(R.id.passwordInput)
        val progress = findViewById<ProgressBar>(R.id.progressBar)
        val checkbox = findViewById<CheckBox>(R.id.passwordShowMe)
        setupPasswordToggle(checkbox, editTextPassword)



        // TODO: delete after testing phase
        //  Automatically fill credentials when testing in Debug mode
        if (BuildConfig.DEBUG) {
            editTextEmail.setText("kapibara@gmail.xom")
            editTextPassword.setText("Kapibara123")

            //findViewById<TextView>(R.id.signinBtn).performClick()
        }



        findViewById<TextView>(R.id.signinBtn).setOnClickListener {

            val email = editTextEmail.text.toString()
            val password = editTextPassword.text.toString()

            if(TextUtils.isEmpty(email)){
                Toast.makeText(this, "Enter email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if(TextUtils.isEmpty(password)){
                Toast.makeText(this, "Enter password!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            progress.visibility = View.VISIBLE

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        progress.visibility = View.GONE
                        val user = auth.currentUser
                        val intent = Intent(this, GroupsActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        progress.visibility = View.GONE
                        Toast.makeText(
                            baseContext,
                            "Authentication failed.",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }


        }

        findViewById<TextView>(R.id.noaccountBtn).setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }



        //private fun logInRegisteredUser -> copy from Pawel project
        // FirebaseAuth
    }
}