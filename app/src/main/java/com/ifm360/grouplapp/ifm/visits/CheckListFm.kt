package com.ifm360.grouplapp.ifm.visits

data class CheckListFm(
    val MessageID: String,
    val AutoID: String,
    val ChecklistName: String,
   // var isChecked: Boolean = false,
    var remarks: String = "",
    var isPhotoUploaded: Boolean = false
    //var hasApiBeenCalled: Boolean = false

)
