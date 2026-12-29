package com.ifm360.grouplapp.menu.material.response

data class MaterialConsumptionModel(
    val autoId: String,
    val materialName: String,
    var availableStock: String,
    val originalStock: String,       // Original available
    var consumption: String? = "0"
)
