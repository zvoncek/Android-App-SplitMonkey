package com.example.splitmonkey_1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Log.e
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class GroupsActivity : AppCompatActivity() {

    private lateinit var adapter: GroupAdapter
    val groups = mutableListOf<ExpenseGroup>()
    val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewGroups)
    recyclerView.layoutManager = LinearLayoutManager(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_groups)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = GroupAdapter(
            groupsList = groups,
            onItemClick = { group: ExpenseGroup ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra(GroupKeys.EXTRA_GROUP_ID, group.id)
                    putExtra(GroupKeys.EXTRA_GROUP_NAME, group.name)
                    putExtra(GroupKeys.EXTRA_GROUP_CREATOR, group.creator)
                    putExtra(GroupKeys.EXTRA_GROUP_MEMBERS, group.memberIds)    //rather passing names??
                }
                startActivity(intent)
                finish()
            },
            onDeleteClick = { group -> deleteGroup(group) }

        )
        recyclerView.adapter = adapter


    }
    private val firestoreClass = FirestoreClass()
    private val groups = mutableListOf<ExpenseGroup>()

    private fun loadGroups() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            try {
                // Fetch user data from Firestore
                val data = firestoreClass.loadGroups(uid)
                groups.clear()
                groups.addAll(data)
                groupAdapter.notifyDataSetChanged()
            } catch (e: Exception) {
                Log.e("GroupsActivity", "Failed to load groups", e)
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
                groupAdapter.notifyItemInserted(groups.lastIndex)
            } catch (e: Exception) {
                Log.e("GroupsActivity", "Failed to create group", e)
                Toast.makeText(this@GroupsActivity, "Could not create group", Toast.LENGTH_SHORT).show()
            }
        }
    }

