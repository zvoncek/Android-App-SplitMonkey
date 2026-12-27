package com.example.splitmonkey_1

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class ExpenseAdapter(
    private val expensesList: MutableList<Expense>,
    private val onItemClick: (Expense) -> Unit,
    private val onDeleteClick: (Expense) -> Unit,
    private val onListChanged: (Int) -> Unit)
    : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {
    // The activity supplies this function.
    // We call it after deletion to update the counter and empty message.


    // A holder stores references to the views inside ONE item.
    // It does not represent a permanently assigned patient.
    class ExpenseViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imageView: ImageView =
            itemView.findViewById(R.id.imageView)

        val payerTV: TextView =
            itemView.findViewById(R.id.payer)

        val expenseTitleTV: TextView =
            itemView.findViewById(R.id.expenseTitle)
        val amountTV: TextView =
            itemView.findViewById(R.id.amount)
        val splitMethodTV: TextView =
            itemView.findViewById(R.id.splitMethod)


        val deleteButton: Button =
            itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
       // creates and initializes the ViewHolder and its associated View, but does not fill in the view's contents

        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.expense_item, parent, false)      //assigns an expense_item.XML  !!!

        val holder = ExpenseViewHolder(itemView)

        // Demo: filter Logcat by "RecyclerDemo".
        Log.d(
            "RecyclerDemo",
            "CREATE holder=${System.identityHashCode(holder)}"
        )

        return holder
    }

    override fun onBindViewHolder(
        holder: ExpenseViewHolder,
        position: Int
    ) {
    // view of one list item

        val expense = expensesList[position]

        // Fill an existing item view with the current patient's data.
        // This holder may previously have displayed another patient.

        holder.payerTV.text = "Current User"
        holder.expenseTitleTV.text = expense.title
        holder.amountTV.text = "${expense.amount} "
        holder.splitMethodTV.text = expense.method.name
        holder.imageView.setImageResource(R.drawable.image50_50)

        Log.d(
            "RecyclerDemo",
            "BIND holder=${System.identityHashCode(holder)}, " +
                    "patientId=${expense.id}, position=$position"
        )

        holder.itemView.setOnClickListener {
            onItemClick(expense)
        }

        holder.deleteButton.setOnClickListener {
            // Use the patient's ID, not a position saved during binding.
            removeExpense(expense.id)
        }
        holder.deleteButton.setOnClickListener {
            onDeleteClick(expense)
        }
    }

    override fun getItemCount(): Int {
        // Number of data records, not the number of views in memory.
        return expensesList.size
    }

    fun removeExpense(expenseId: String) { //firestore Ids are strings

        // Find the patient's CURRENT position.
        val position = expensesList.indexOfFirst { expense -> //datatype?
            expense.id == expenseId
        }

        // The item may already have been removed.
        if (position == -1) {
            return
        }

        // Step 1: change the data.
        expensesList.removeAt(position)

        // Step 2: tell RecyclerView which item was removed.
        notifyItemRemoved(position)

        // Update the activity's counter and empty message.
        onListChanged(expensesList.size)
    }


}