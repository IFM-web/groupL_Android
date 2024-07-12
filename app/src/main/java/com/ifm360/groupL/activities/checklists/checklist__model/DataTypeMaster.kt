package com.ifm360.groupL.activities.checklists.checklist__model

class DataTypeMaster : ArrayList<DataTypeMasterModel>()

class DataTypeMasterModel(
    val DataTypeAutoId: String,
    val DataType: String,
    val Value: String?
)