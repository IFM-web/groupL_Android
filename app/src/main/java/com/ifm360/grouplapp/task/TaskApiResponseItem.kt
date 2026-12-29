package com.ifm360.groupL.activities.tasks.taskapi_response

import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class TaskApiResponseItem(
    val TourAutoID: String?,
    val TourDesc: String?,
    val FromTime: String?,
    val ToTime: String?,
    val ClientCode: String?
): Parcelable