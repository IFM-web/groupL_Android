package com.ifm360.groupL.shared_preference.shared_preference_models

data class CurrentUserShiftsDetails(
    var shiftDetails: String,
    val site: String,
    var empId: String,
    var asmtId:String
)
