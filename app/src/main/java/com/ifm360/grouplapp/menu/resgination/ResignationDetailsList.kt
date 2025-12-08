package com.ifm360.grouplapp.menu.resgination

import com.google.gson.annotations.SerializedName

data class ResignationDetailsList (
        val ResignationID: String,
        val Company: String,
        val Region: String,
        val Branch: String,
        @SerializedName("Employee ID") val EmployeeID: String,
        @SerializedName("Employee Name")val EmployeeName: String,
        @SerializedName("Resignation Reason")val ResignationReason: String,
        @SerializedName("Resignation Apply Date")val ResignationApplyDate: String,
        @SerializedName("Proposed Last Working Day By Emp")val ProposedLastWorkingDayByEmp: String
 )
