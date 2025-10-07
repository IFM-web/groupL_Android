package com.ifm360.grouplapp.menu.material

data class CartItem(
    val userId: String,
    val materialName: String,
    val materialUnit: String,
    val materialQuantity: String,
    val branch: String,
    val zone: String,
    val clientCode: String,
    val locationAutoID: String,
    val materialPrice: String,
    val totalCartValue: String
)
