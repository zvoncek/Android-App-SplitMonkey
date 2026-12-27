package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class SecondActivity : AppCompatActivity() {

    private lateinit var countText: TextView
    private lateinit var emptyText: TextView
    private lateinit var clearButton: Button
    private lateinit var adapter: ExpenseAdapter
    private lateinit var groupId: String
    val expenses = mutableListOf<Expense>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainSecond)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        countText = findViewById(R.id.countText)
        emptyText = findViewById(R.id.emptyText)
        clearButton = findViewById(R.id.clearButton)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ExpenseAdapter(
            expensesList = expenses,
            onItemClick = { expense: Expense ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra(Keys.EXTRA_EXPENSE_ID, expense.id)
                    putExtra(Keys.EXTRA_TITLE, expense.title)
                    putExtra(Keys.EXTRA_AMOUNT, expense.amount)
                    //putExtra(Keys.EXTRA_CURRENCY, expense.currency)
                    putExtra(Keys.EXTRA_METHOD, expense.method.name)
                }
                startActivity(intent)
                finish()
            },
            onListChanged = { count ->
                updateListInformation(count)
            },
            onDeleteClick = { expense -> deleteExpense(expense) }
            //All  upper functions call adapter
        )
        recyclerView.adapter = adapter
        updateListInformation(adapter.itemCount)
        //TVs live inside expense_item.xml

        //groupId has to be passed
        groupId = intent.getStringExtra(GroupKeys.EXTRA_GROUP_ID).orEmpty()
        if (groupId.isBlank()) {
            Toast.makeText(this, "No group selected", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadExpenses()



    }

    private fun loadExpenses() {    //loads all expenses from Firestore
        val db = FirebaseFirestore.getInstance()
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Log.e("ExpensesActivity", "User not authenticated")
            Toast.makeText(this, "Please sign in to view expenses", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val query = db.collection("groups").document(groupId).collection("expenses")
            query.get()
            .addOnSuccessListener { snapshot ->
                expenses.clear() // Clears old items before refilling
                for (doc in snapshot.documents) {
                    val data = doc.data ?: continue
                    Expense.fromMap(data)?.let { expense ->
                        expenses.add(expense)
                    }
                }
                expenses.sortWith(  //order: time of creation
                    compareByDescending<Expense> { it.createdAtMillis }
                        .thenBy { it.id }
                )
                adapter.notifyDataSetChanged()
                updateListInformation(expenses.size)
            }
            .addOnFailureListener { exception ->
                Log.e("ExpensesActivity", "Failed to load expenses", exception)
                Toast.makeText(this, "Could not load expenses", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateListInformation(count: Int) {

        countText.text = "Number of expenses: $count"

        if (count == 0) {
            emptyText.visibility = View.VISIBLE
            clearButton.isEnabled = false
        } else {
            emptyText.visibility = View.GONE
            clearButton.isEnabled = true
        }
    }

    private fun deleteExpense(expense: Expense) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please sign in to delete expenses", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                FirestoreClass().deleteExpense(groupId, expense.id)
                adapter.removeExpense(expense.id)
            } catch (e: Exception) {
                Log.e("ExpensesActivity", "Failed to delete expense", e)
                Toast.makeText(this@SecondActivity, "Failed to delete expense", Toast.LENGTH_SHORT).show()
            }
        }
    }


    //Username from Firestore collected in MainActivity
    //this function only operates with the Keys.
    /*private fun populateUI(payer: String) {
        val displayName = payer.ifBlank { "Guest" }
        findViewById<TextView>(R.id.payer)?.text = displayName
    }*/


}