package com.example.splitmonkey_1


data class Expense(val id: String = "",
                   val title: String,
                   val amount: Double,
                   val method: SplitMethod,
                   val createdAtMillis: Long = System.currentTimeMillis()
        ) {

    //calling a function within class itself
    // our method fromMap converts values returned by Firestore into an object
    companion object {
        fun fromMap(values: Map<String, Any>): Expense? {
            val id = values["id"] as? String ?: return null
            val title = values["title"] as? String ?: return null
            val amount = (values["amount"] as? Number)?.toDouble() ?: return null
            //val currency = values["currency"] as? String ?: return null
            val method = when (val rawMethod = values["method"]) {  //SAFETY for not returning null
                is SplitMethod -> rawMethod
                is String -> runCatching { SplitMethod.valueOf(rawMethod) }.getOrDefault(SplitMethod.SPLIT_EQUALLY)
                else -> SplitMethod.SPLIT_EQUALLY
            }
            val createdAtMillis =
            (values["createdAtMillis"] as? Number)?.toLong() ?: 0L  //time of creation

            //val payer = values["payer"] as? String ?: return null
            return Expense(id,title, amount, method)
        }
    }
}
enum class SplitMethod{
    SPLIT_EQUALLY,
    SPLIT_PERCENTAGE,
    SPLIT_CUSTOM_AMOUNTS
}


data class ExpenseGroup(
    val id: String,
    val name: String,
    val creator: String,
    val memberIds: List<String> = emptyList()
){
    override fun toString() = name //group appers with its name

    companion object{
        fun fromMap(id: String, data: Map<String, Any?>): ExpenseGroup? {
            val name = data["name"] as? String ?: return null
            val creator = data["creator"] as? String ?: return null
            val memberIds = (data["memberIds"] as? List<*>)?.filterIsInstance<String>()
                ?: return null      //has to be a list and extract string elements
            return ExpenseGroup(id, name, creator, memberIds)
        }
    }
}



