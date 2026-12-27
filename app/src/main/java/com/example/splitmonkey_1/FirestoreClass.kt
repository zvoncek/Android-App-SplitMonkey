package com.example.splitmonkey_1


import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.SetOptions

/**
 * A class that handles Firestore operations using Kotlin coroutines.
 */
class FirestoreClass {

    // Instance of FirebaseFirestore to interact with the Firestore database
    private val db = FirebaseFirestore.getInstance()
    suspend fun registerOrUpdateUser(user: User) {      //It can run later!!!
            // Save or overwrite the user document with the given user ID
            db.collection("users").document(user.id).set(user).await()
    }

    suspend fun loadUserData(userId: String): Map<String, Any>? {
            // Fetch the user document with the specified user ID
            val documentSnapshot = db.collection("users")
                .document(userId)
                .get()
                .await() // Suspends until the document is retrieved
            return documentSnapshot.data // Returns the document data as a map, or null if the document does not exist
    }

    suspend fun updateUserData(userId: String, updatedData: Map<String, Any?>) {
            // Filter out null or blank values from the updated data
            val filteredData = updatedData.filterValues { value ->
                value != null && !(value is String && value.isBlank())
            }
            if (filteredData.isEmpty()) return

            // Update the user document with the filtered data
            db.collection("users")
                .document(userId)
                .update(filteredData)
                .await() // Suspends until the operation is complete

    }


    //for GROUP collection
    //userId parameter will be passed as creator
    private fun groupDoc(userId: String, groupId: String) =
        db.collection("groups").document(groupId)

    suspend fun createGroup(name: String, userId: String): ExpenseGroup {
        val document = db.collection("groups").document()
        val newGroup = ExpenseGroup(
            id = document.id,
            name = name.trim(),
            creator = userId,
            memberIds = listOf(userId)
        )

        document.set(newGroup).await()
        return newGroup
    }

    //Loads all groups where the user is a member
    suspend fun loadGroups(userId: String): List<ExpenseGroup> {
        val snapshot = db.collection("groups")
            .whereArrayContains("memberIds", userId)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.data?.let { ExpenseGroup.fromMap(document.id, it) }
        }.sortedBy { it.name.lowercase() }
    }

    suspend fun deleteGroup(userId: String, groupId: String) {
        groupDoc(userId,groupId).delete().await()
    }




    //For EXPENSE collection
    //Path parameters: groups -> expenses
    fun generateExpenseId(groupId: String): String {
        return db.collection("groups")
            .document(groupId)
            .collection("expenses")
            .document()
            .id
    }

    private fun expenseDoc(groupId: String, expenseId: String) =
        db.collection("groups").document(groupId)
            .collection("expenses").document(expenseId)

    suspend fun saveExpense(groupId: String, expenseId: String, expense: Expense) {
        expenseDoc(groupId, expenseId)
            .set(expense, SetOptions.merge()).await()  //merges if this expense already exists
    }
    suspend fun loadExpense(groupId: String, expenseId: String): Map<String, Any>? {
        val snapshot = expenseDoc(groupId, expenseId).get().await()
        return snapshot.data
    }

    suspend fun updateExpense(groupId: String, expenseId: String, changes: Map<String, Any>) {
        expenseDoc(groupId, expenseId).update(changes).await()
    }

    suspend fun deleteExpense(groupId: String, expenseId: String) {
        expenseDoc(groupId, expenseId).delete().await()
    }



}