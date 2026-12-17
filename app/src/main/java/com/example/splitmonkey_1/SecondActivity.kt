package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class SecondActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val payerTV = findViewById<TextView>(R.id.payer)
        val expenseTV = findViewById<TextView>(R.id.expenseTitle)
        val amountTV = findViewById<TextView>(R.id.amount)
        val methodTV = findViewById<TextView>(R.id.splitMethod)

        val payer = intent.getStringExtra(Keys.EXTRA_PAYER).orEmpty()
        populateUI(payer)
        val expense = intent.getStringExtra(Keys.EXTRA_TITLE).orEmpty()
        val amount = intent.getDoubleExtra(Keys.EXTRA_AMOUNT, 0.0)
        val currency = intent.getStringExtra(Keys.EXTRA_CURRENCY).orEmpty()
        val method = intent.getStringExtra(Keys.EXTRA_METHOD).orEmpty()

        val expenseId = intent.getStringExtra(Keys.EXTRA_EXPENSE_ID).orEmpty()
        Log.d("SecondActivity", "Tracked expense in firebase: $expenseId")
        payerTV.text = payer.toString()
        expenseTV.text = expense.toString()
        amountTV.text = amount.toString() + " " +currency.toString()
        methodTV.text = method.toString()

        findViewById<MaterialCardView>(R.id.expenseCard).setOnClickListener {
            val mainAct = Intent(this, MainActivity::class.java)
            mainAct.apply{
                putExtra(Keys.EXTRA_TITLE, expense)
                putExtra(Keys.EXTRA_AMOUNT, amount)
                putExtra(Keys.EXTRA_METHOD, method)
            }
            startActivity(mainAct)
            finish()
        }



    }

    //Username from Firestore collected in MainActivity
    //this function only operates with the Keys.
    private fun populateUI(payer: String) {
        val displayName = payer.ifBlank { "Guest" }
        findViewById<TextView>(R.id.payer)?.text = displayName
    }


}