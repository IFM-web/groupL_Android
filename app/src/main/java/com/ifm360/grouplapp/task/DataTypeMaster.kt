package com.ifm360.grouplapp.task

class DataTypeMaster : ArrayList<DataTypeMasterModel>()

class DataTypeMasterModel(
    val DataTypeAutoId: String,
    val DataType: String,
    val Value: String?
)