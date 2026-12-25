package com.example.splitmonkey_1

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class GroupAdapter(
    private val groups: MutableList<ExpenseGroup>,
    private val onGroupClick: (ExpenseGroup) -> Unit
) : RecyclerView.Adapter<GroupAdapter.GroupViewHolder>() {

    class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val groupName: TextView = itemView.findViewById(R.id.groupName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.group_item, parent, false)
        return GroupViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val group = groups[position]
        holder.groupName.text = group.name
        holder.itemView.setOnClickListener { onGroupClick(group) }
    }

    override fun getItemCount(): Int = groups.size

    //TODO: delete function
    /*private fun removeExpense(expenseId: String) { //firestore Ids are strings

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
    }*/

}