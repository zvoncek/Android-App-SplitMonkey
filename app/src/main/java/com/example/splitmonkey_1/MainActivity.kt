package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode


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
            val name = currentUser.getDisplayName();
            Log.d("MainActivity", "User name: $name")
        } else {
            // Optional: send back to LoginActivity if no user is signed in
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }






        findViewById<Button>(R.id.confirmBtn).setOnClickListener {

            val expense = readAndValidateExpense() ?: return@setOnClickListener
            val (exp_id, exp_title, amount, method) = expense
            val secondAct = Intent(this, SecondActivity::class.java)

            val currencySel = "€"
            val expenseId = exp_id

            //Display inputs in the next activity
            secondAct.putExtra(Keys.EXTRA_METHOD, method.name) //PASSING DATA to the next activity
            secondAct.putExtra(Keys.EXTRA_TITLE, exp_title)
            secondAct.putExtra(Keys.EXTRA_AMOUNT, amount)
            secondAct.putExtra(Keys.EXTRA_CURRENCY, currencySel)
            secondAct.putExtra(Keys.EXTRA_EXPENSE_ID, expense.id)
            saveExpenseRecord(expense)
            secondAct.putExtra(GroupKeys.EXTRA_GROUP_ID, intent.getStringExtra(GroupKeys.EXTRA_GROUP_ID))

            startActivity(secondAct)
            finish()

        }


    }




        private fun readAndValidateExpense(): Expense? {
            //(title, amount, method)
            val expenseTitleEdit = findViewById<TextView>(R.id.expenseInput)
            val moneyEdit = findViewById<TextView>(R.id.moneyInput)

            val groupId = intent.getStringExtra(GroupKeys.EXTRA_GROUP_ID)   //groups -> expenses
            if (groupId.isNullOrBlank()) {
                Toast.makeText(this, "No group selected", Toast.LENGTH_SHORT).show()
                return null
            }
            val expenseId = firestoreClass.generateExpenseId(groupId)
            val expenseTitleText = expenseTitleEdit.text.toString()
            if(expenseTitleText.isBlank() || expenseTitleText.length > 200){
                Toast.makeText(this, R.string.errorExpense, Toast.LENGTH_LONG).show()
                return null
            }


            val moneyText = moneyEdit.text.toString()
                .trim() //remove spaces before and after
                .replace(',', '.')
            val moneyNumber = try {
                BigDecimal(moneyText)   //use instead of Double to avoid rounding errors
                    .setScale(2, RoundingMode.UNNECESSARY) //max 2 decimals
                    .toDouble()
            } catch (e: NumberFormatException){
                null
            } catch (e: ArithmeticException) {
                null
            }
            if (moneyNumber == null || !moneyNumber.isFinite() || moneyNumber <= 0.0) {
                Toast.makeText(
                    this,
                    R.string.errorAmount,
                    Toast.LENGTH_LONG  //later implement as text field?
                ).show()
                //moneyText.requestFocus() //cursor on the mistake
                return null
            }


            val splitMethods = listOf(
                SplitMethod.SPLIT_EQUALLY,
                SplitMethod.SPLIT_PERCENTAGE,
                SplitMethod.SPLIT_CUSTOM_AMOUNTS
            )
            val selectedMethod = splitMethods[
                findViewById<Spinner>(R.id.splitMethodInput).selectedItemPosition
            ]


            return Expense(expenseId,expenseTitleText, moneyNumber, selectedMethod)
        }

    //conversion for calculations
    private fun money100(euros: Double): Long =
        BigDecimal.valueOf(euros)
            .movePointRight(2)
            .longValueExact()


    private val firestoreClass = FirestoreClass() // Firestore interaction helper class
    private var currentUsername: String = ""
    private fun loadUserData(userId: String) {
        lifecycleScope.launch {
            try {
                // Fetch user data from Firestore
                val data = firestoreClass.loadUserData(userId)
                if (data != null) {
                    val user = User.fromMap(data) // Convert Firestore data into a User object
                    val firestoreUsername = user.name?.takeIf { it.isNotBlank() } ?: "Guest"
                    currentUsername = firestoreUsername
                    Log.d("MainActivity", "Firestore user name: $currentUsername")
                    //populateUI(user)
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

    //Activity's function: reads and validates input data
    //group -> expenses
    private fun saveExpenseRecord(expense: Expense) {
        val groupId = intent.getStringExtra(GroupKeys.EXTRA_GROUP_ID) ?: return
        val expenseId = firestoreClass.generateExpenseId(groupId)
        lifecycleScope.launch {
            try {
                firestoreClass.saveExpense(groupId, expense.id, expense) //function from FirestoreClass
                Toast.makeText(this@MainActivity, "Expense saved.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("MainActivity", "Failed to save expense", e)
                Toast.makeText(this@MainActivity, "Save failed.", Toast.LENGTH_SHORT).show()
            }
        }
    }






}