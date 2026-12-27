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
    private val expenseGroups: MutableList<ExpenseGroup>,
    private val onGroupClick: (ExpenseGroup) -> Unit,
    private val onDeleteClick: (ExpenseGroup) -> Unit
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
        val group = expenseGroups[position]
        holder.groupName.text = group.name
        holder.itemView.setOnClickListener { onGroupClick(group) }
    }

    override fun getItemCount(): Int = expenseGroups.size

    fun removeGroup(expenseId: String) {

        val position = expenseGroups.indexOfFirst { expense -> //datatype?
            expense.id == expenseId
        }

        // The item may already have been removed.
        if (position == -1) {
            return
        }

        expenseGroups.removeAt(position)
        notifyItemRemoved(position)
    }

}