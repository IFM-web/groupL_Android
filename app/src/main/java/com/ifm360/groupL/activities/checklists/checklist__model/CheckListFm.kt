package com.ifm360.groupL.activities.checklists.checklist__model

data class CheckListFm(
    val MessageID: String,
    val AutoID: String,
    val ChecklistName: String,
   // var isChecked: Boolean = false,
    var remarks: String = "",
    //var hasApiBeenCalled: Boolean = false

)
