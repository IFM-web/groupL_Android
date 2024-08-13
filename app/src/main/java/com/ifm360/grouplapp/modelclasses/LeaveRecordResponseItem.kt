package com.ifm360.grouplapp.modelclasses

data class LeaveRecordResponseItem(
    val LeaveType: String,
    val LeaveReason: String,
    val FromDate: String,
    val ToDate: String,
    val ApplyDate: String,
    val LeaveStatus:String,
    val AutoId:String
)