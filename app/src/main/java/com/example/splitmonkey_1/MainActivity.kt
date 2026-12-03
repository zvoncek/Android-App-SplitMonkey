package com.example.splitmonkey_1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.lifecycle.lifecycleScope
import com.example.splitmonkey_1.FirestoreClass
import com.example.splitmonkey_1.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        if (currentUser != null) {

            loadUserData(currentUser.uid)
        } else {
            // Optional: send back to LoginActivity if no user is signed in
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        /*
        val payer = currentUser.displayName   //curent user
        val exp_title = findViewById<EditText>(R.id.expenseInput).toString()
        val amount = findViewById<EditText>(R.id.moneyInput).toString()
        */


        findViewById<Button>(R.id.confirmBtn).setOnClickListener {

            val expense = readAndValidateExpense() ?: return@setOnClickListener
            (payer, exp_title, amount) = expense
            val secondAct = Intent(this, SecondActivity::class.java)

            //Display inputs in the next activity
            secondAct.putExtra(Keys.EXTRA_PAYER, payer) //PASSING DATA to the next activity
            secondAct.putExtra(Keys.EXTRA_TITLE, exp_title)
            secondAct.putExtra(Keys.EXTRA_AMOUNT, amount)
            startActivity(secondAct)


            startActivity(secondAct)
            finish()

        }


    }




        private fun readAndValidateExpense(): Expense? {
            //(title, amount, method)
            val expenseTitleEdit = findViewById<TextView>(R.id.expenseInput)
            val moneyEdit = findViewById<TextView>(R.id.moneyInput)


            val expenseTitleText = expenseTitleEdit.text.toString()
            if (expenseTitleEdit == null || expenseTitleText.length > 200) {//Think about the value
                //only non string value can be null
                Toast.makeText(
                    this,
                    R.string.errorExpense,
                    Toast.LENGTH_LONG  //later implement as text field?
                ).show()
                //expenseTitleText.requestFocus() //cursor on the mistake
                return null
            }


            val moneyText = moneyEdit.text.toString()
                .trim() //remove spaces before and after
                .replace(',', '.')
            val moneyNumber = moneyText.toDoubleOrNull()
            if (moneyNumber == null || !moneyNumber.isFinite() || moneyNumber <= 0.0) {
                Toast.makeText(
                    this,
                    R.string.errorAmount,
                    Toast.LENGTH_LONG  //later implement as text field?
                ).show()
                //moneyText.requestFocus() //cursor on the mistake
                return null
            }
            val payerText = currentUser.displayName

            return Expense(payerText,expenseTitleText, moneyNumber,)
        }




    private val firestoreClass = FirestoreClass() // Firestore interaction helper class
    private fun loadUserData(userId: String) {
        lifecycleScope.launch {
            try {
                // Fetch user data from Firestore
                val data = firestoreClass.loadUserData(userId)

                val username = data?.get("name") as? String
                if (data != null) {
                    val user = User.fromMap(data) // Convert Firestore data into a User object
                } else {
                    Toast.makeText(this@MainActivity, "No user data found.", Toast.LENGTH_SHORT)
                        .show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Failed to load user data: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


    }



}