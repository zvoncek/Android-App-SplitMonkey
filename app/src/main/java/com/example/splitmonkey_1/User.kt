package com.example.splitmonkey_1


/**
 * Data class representing a user in the Firestore database.
 *
 * This class is used to map user data to/from Firestore documents. It includes fields for common
 * user attributes like name, email, phone number, and additional data such as address, interests,
 * and profile picture URL.
 */

data class User(
    val id: String = "",
    val name: String? = null,
    val email: String = "",
    val dateOfBirth: String = ""
) {
    /*
    *  * Key Features of Companion Object:
    *          * Singleton by Default: There is only one instance of a companion object per class.
    *          * Access to Private Members: It can access the private members of the containing class.
    *          * Implicit Name: If you don't name the companion object, it will automatically get the name Companion.
    *          * Implements Interfaces: A companion object can implement interfaces.
    *          * Extension Functions: You can define extension functions for a companion object.
    */
    companion object {
        /**
         * Converts a map of Firestore document data into a User object.
         *
         * This method ensures type safety by checking the type of each field in the map before
         * assigning it to the corresponding property in the `User` object. If a field is missing
         * or has the wrong type, a default value is used instead.
         *
         * @param data The map containing the user data fetched from Firestore.
         * @return A `User` object containing the mapped data.
         *
         */
        fun fromMap(data: Map<String, Any?>): User {
            return User(
                // Retrieve the "id" field as a string, or use an empty string if it's missing
                id = data["id"] as? String ?: "",

                // Retrieve the "name" field as a nullable string
                name = data["name"] as? String,

                // Retrieve the "email" field as a string, or use an empty string if it's missing
                email = data["email"] as? String ?: "",

                // Retrieve the "dateOfBirth" field as a string, or use an empty string if it's missing
                dateOfBirth = data["dateOfBirth"] as? String ?: "",

            )
        }
    }
}