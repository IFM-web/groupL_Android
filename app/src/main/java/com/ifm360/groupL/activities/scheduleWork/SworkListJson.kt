package com.ifm360.groupL.activities.scheduleWork

import com.google.gson.annotations.SerializedName

data class SworkListJson(
    @SerializedName("ClientCode") val clientCode: String,
    @SerializedName("ChecklistHeaderAutoID") val checklistHeaderAutoID: String,
    @SerializedName("ChecklistID") val checklistID: String,
    @SerializedName("Remarks") val remarks: String,
    @SerializedName("empID") val empID: String,
    @SerializedName("empName") val empName: String,
    @SerializedName("asmtID") val asmtID: String,
    @SerializedName("LocationAutoID") val locationAutoID: String,
    @SerializedName("CompanyCode") val companyCode: String
)
