package com.example.splitmonkey_1


data class Expense(val id: String = "",
                   val title: String,
                   val amount: Double,
                   val method: SplitMethod = SplitMethod.SPLIT_EQUALLY) {

    //calling a function within class itself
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
            //val payer = values["payer"] as? String ?: return null
            return Expense(id,title, amount, method)
        }
    }
}
enum class SplitMethod{
    SPLIT_EQUALLY,
    SPLIT_PERCENTAGE,
    SPLIT_CUSTOM
}
