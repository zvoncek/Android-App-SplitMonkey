package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Log.e
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog

class GroupsActivity : AppCompatActivity() {

    private lateinit var adapter: GroupAdapter
    val groups = mutableListOf<ExpenseGroup>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_groups)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.createButton).setOnClickListener {
            showCreateGroupDialog()
        }


        findViewById<Button>(R.id.nextButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewGroups)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GroupAdapter(
            expenseGroups = groups,
            onGroupClick = { group: ExpenseGroup ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra(GroupKeys.EXTRA_GROUP_ID, group.id)
                    putExtra(GroupKeys.EXTRA_GROUP_NAME, group.name)
                    putExtra(GroupKeys.EXTRA_GROUP_CREATOR, group.creator)
                    //putExtra(GroupKeys.EXTRA_GROUP_MEMBERS, group.memberIds)    //rather passing names??
                }
                startActivity(intent)
                finish()
            },
            onDeleteClick = { group -> deleteGroup(group) }

        )
        recyclerView.adapter = adapter

        loadGroups()


    }

    private fun showCreateGroupDialog() {
        val nameInput = EditText(this).apply {
            hint = "Group name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Create group")
            .setView(nameInput)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text.toString().trim()
                if (name.isBlank()) {
                    nameInput.error = "Enter a group name"
                    nameInput.requestFocus()
                } else {
                    createGroup(name)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private val firestoreClass = FirestoreClass()
    private fun loadGroups() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            try {
                // Fetch user data from Firestore
                val data = firestoreClass.loadGroups(uid)
                groups.clear()
                groups.addAll(data)
                adapter.notifyDataSetChanged()
            } catch (e: Exception) {
                Log.e("GroupsActivity", "Failed to load groups", e)
                Log.d("GroupsActivity", "Loading groups for UID: $uid")
                Toast.makeText(this@GroupsActivity, "Could not load groups", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createGroup(name: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (name.isBlank()) return

        lifecycleScope.launch {
            try {
                val group = firestoreClass.createGroup(name.trim(), uid)
                groups.add(group)
                adapter.notifyItemInserted(groups.lastIndex)
            } catch (e: Exception) {
                Log.e("GroupsActivity", "Failed to create group", e)
                Toast.makeText(this@GroupsActivity, "Could not create group", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteGroup(group: ExpenseGroup) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please sign in to delete groups", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                firestoreClass.deleteGroup(userId, group.id)

                val position = groups.indexOfFirst { it.id == group.id }
                if (position != -1) {
                    groups.removeAt(position)
                    adapter.notifyItemRemoved(position)
                }
            } catch (e: Exception) {
                Log.e("GroupsActivity", "Failed to delete group", e)
                Toast.makeText(
                    this@GroupsActivity,
                    "Could not delete group",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    }
}

