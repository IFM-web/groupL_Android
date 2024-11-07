package com.ifm360.grouplapp.menu.musters


data class AttendanceMusterResponse(
    val Date: String,
    val Shift: String,
    val Status: String,
    val CheckIn: String,
    val CheckOut: String
)
