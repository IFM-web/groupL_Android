package com.ifm360.grouplapp.menu.material.response

data class MaterialConsumeResponse(
    val AutoID: String,
    val MaterialName: String,
    val MaterialQuantity: String,
    val Message: String? = null
)
