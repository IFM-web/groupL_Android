package com.ifm360.grouplapp.menu.uniform

data class UniformItems(
    val UniformID: String,
    val UniformItem: String,
    var Status: String,
    var isPhotoSubmitted: Boolean = false
)
