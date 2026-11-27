package com.example.splitmonkey_1


data class Expense(val title: String, val amount: Double, val method: SplitMethod = SplitMethod.SPLIT_EQUALLY)
//add ID
enum class SplitMethod{
    SPLIT_EQUALLY,
    SPLIT_PERCENTAGE,
    SPLIT_CUSTOM
}
