package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        findViewById<Button>(R.id.confirmBtn).setOnClickListener {
            val secondAct = Intent(this, SecondActivity::class.java)
            //val expenseInput = readAndValidateExpense() ?: return@setOnClickListener


            //secondAct.putExtra("money_amount", money)
            //secondAct.putExtra("title_expense", expense)

            startActivity(secondAct)
            finish()

        }

        findViewById<Button>(R.id.nextBtn).setOnClickListener {
            val secondAct = Intent(this, SecondActivity::class.java)
            startActivity(secondAct)
            finish()
        }


    }

    /*
    private fun readAndValidateExpense(): Expense? {
                        //(title, amount, method)
        val expenseTitleEdit = findViewById<TextView>(R.id.expenseInput)
        val moneyEdit = findViewById<TextView>(R.id.moneyInput)



        val expenseTitleText = expenseTitleEdit.text.toString()
        if(expenseTitleEdit == null || expenseTitleText.length > 200) {//Think about the value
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
        if (moneyEdit == null || !(moneyNumber?.isFinite()) || moneyNumber? <= 0.0) {
            Toast.makeText(
                this,
                R.string.errorAmount,
                Toast.LENGTH_LONG  //later implement as text field?
            ).show()
            //moneyText.requestFocus() //cursor on the mistake
            return null
        }



        return Expense(expenseTitleText, moneyNumber, )

    } */

    /** REFERS to FirestoreClass
     * Load user data from Firestore and populate the UI.
     *
     * @param userId The unique ID of the user whose data is being loaded.
     */

    private fun loadUserData(userId: String) {
        lifecycleScope.launch {
            try {
                // Fetch user data from Firestore
                val data = firestoreClass.loadUserData(userId)
                if (data != null) {
                    val user = User.fromMap(data) // Convert Firestore data into a User object
                    populateUI(user) // Populate the UI with user data
                } else {
                    Toast.makeText(this@MainActivity, "No user data found.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Failed to load user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }


}