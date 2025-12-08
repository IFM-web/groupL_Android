package com.ifm360.grouplapp.menu.report

import com.google.gson.annotations.SerializedName

data class ReportResponse(
    val SNo:String,
    val Company: String,
    val Region: String,
    val Branch: String,
    @SerializedName("Employee Number")val EmployeeNumber :String,
    @SerializedName("Employee Name")val EmployeeName: String,
    @SerializedName("Customer Name")val CustomerName: String,
    @SerializedName("Site Name")val SiteName: String,
    val Date: String,
    val Status:String,
    val Shift:String,
    val InTime:String,
    val OutTime:String,
    @SerializedName("Working Hours")val WorkingHours:String
)
