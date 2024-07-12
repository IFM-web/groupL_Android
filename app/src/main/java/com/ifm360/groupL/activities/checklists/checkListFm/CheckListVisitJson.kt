package com.ifm360.groupL.activities.checklists.checkListFm

import com.google.gson.annotations.SerializedName

data class CheckListVisitJson(
    @SerializedName("ClientCode") val clientCode: String,
    @SerializedName("Designation") val designation: String,
    @SerializedName("VisitType") val  visitType: String,
    @SerializedName("VisitAutoID") val visitAutoID : String,
    @SerializedName("Remarks") val remarks: String?,
    @SerializedName("empID") val empID: String,
    @SerializedName("empName") val empName: String,
    @SerializedName("asmtID") val asmtID:String,
    @SerializedName("LocationAutoID") val locationAutoID: String,
    @SerializedName("CompanyCode") val companyCode: String
)
