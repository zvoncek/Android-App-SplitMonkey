package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FirebaseFirestore

class SecondActivity : AppCompatActivity() {
    private lateinit var adapter: ExpenseAdapter //used inside OnCreate and loadExpenses

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        loadExpenses()

        //Initialize TextView fields
        //they live inside expense_item.xml
        val payerTV = findViewById<TextView>(R.id.payer)
        val expenseTV = findViewById<TextView>(R.id.expenseTitle)
        val amountTV = findViewById<TextView>(R.id.amount)
        val methodTV = findViewById<TextView>(R.id.splitMethod)

        //define values of fields <- passed from MainActivity into Keys
        val payer = intent.getStringExtra(Keys.EXTRA_PAYER).orEmpty()
        val expense = intent.getStringExtra(Keys.EXTRA_TITLE).orEmpty()
        val amount = intent.getDoubleExtra(Keys.EXTRA_AMOUNT, 0.0)
        val currency = intent.getStringExtra(Keys.EXTRA_CURRENCY).orEmpty()
        val method = intent.getStringExtra(Keys.EXTRA_METHOD).orEmpty()
        val expenseId = intent.getStringExtra(Keys.EXTRA_EXPENSE_ID).orEmpty()

        val countText = findViewById<TextView>(R.id.countText)
        val clearButton = findViewById<Button>(R.id.clearButton)

        Log.d("SecondActivity", "Tracked expense in firebase: $expenseId")
        payerTV.text = payer.toString()
        expenseTV.text = expense.toString()
        amountTV.text = amount.toString() + " " + currency.toString()
        methodTV.text = method.toString()


        val adapter = ExpenseAdapter(
            expensesList = expenses,
            onItemClick = { expense: Expense ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra(Keys.EXTRA_TITLE, expense.title)
                    putExtra(Keys.EXTRA_AMOUNT, expense.amount)
                    putExtra(Keys.EXTRA_METHOD, expense.method.name)
                }
                startActivity(intent)
                finish()
            },
            onListChanged = { count ->
                countText.text = "Total: $count"
               // clearButton.visibility = if (count == 0) View.VISIBLE else View.GONE
            }
        )

        /*findViewById<MaterialCardView>(R.id.expenseCard).setOnClickListener {
            val mainAct = Intent(this, MainActivity::class.java)
            mainAct.apply{
                putExtra(Keys.EXTRA_TITLE, expense)
                putExtra(Keys.EXTRA_AMOUNT, amount)
                putExtra(Keys.EXTRA_METHOD, method)
            }
            startActivity(mainAct)
            finish()
        } */
    }

    val expenses = mutableListOf<Expense>()
    private fun loadExpenses() {    //loads all expenses from Firestore
        val db = FirebaseFirestore.getInstance()

        db.collection("expenses")
            .get()
            .addOnSuccessListener { snapshot ->
                expenses.clear() // Clears old items before refilling
                for (doc in snapshot.documents) {
                    val data = doc.data ?: continue
                    Expense.fromMap(data)?.let { expense ->
                        expenses.add(expense)
                    }
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("ExpensesActivity", "Failed to load expenses", exception)
            }
    }


    //Username from Firestore collected in MainActivity
    //this function only operates with the Keys.
    /*private fun populateUI(payer: String) {
        val displayName = payer.ifBlank { "Guest" }
        findViewById<TextView>(R.id.payer)?.text = displayName
    }*/


}