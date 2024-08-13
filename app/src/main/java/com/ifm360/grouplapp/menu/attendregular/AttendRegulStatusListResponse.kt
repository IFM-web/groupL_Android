package com.ifm360.grouplapp.menu.attendregular

data class AttendRegulStatusListResponse(
    val Date: String,
    val SiteName: String,
    val Shift: String,
    val CheckInTime: String,
    val CheckoutTime: String,
    val Remarks: String,
    val ApprovalStatus: String
)
