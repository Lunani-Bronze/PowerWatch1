package com.bronze.powerwatch.data.model

data class TokenUi(
    val id: String = "",
    val tokenCode: String = "",
    val amountPaid: Double = 0.0,
    val unitsBought: Double = 0.0,
    val paymentMethod: String = "",
    val status: String = "",
    val date: String = "",
    val time: String = ""
)