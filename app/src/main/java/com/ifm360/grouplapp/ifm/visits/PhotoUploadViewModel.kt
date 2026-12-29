
package com.ifm360.grouplapp.ifm.visits

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

sealed class PhotoUploadState {
    object Idle : PhotoUploadState()
    data class Uploading(val questionId: String) : PhotoUploadState()
    data class Success(val questionId: String) : PhotoUploadState()
    data class Failed(val questionId: String) : PhotoUploadState()
}

class PhotoUploadViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val _state =
        MutableStateFlow<PhotoUploadState>(PhotoUploadState.Idle)

    val state: StateFlow<PhotoUploadState> = _state

    private val uploadedQuestionIds = mutableSetOf<String>()

    fun isUploaded(questionId: String): Boolean {
        return uploadedQuestionIds.contains(questionId)
    }

    fun consumeResult() {
        if (_state.value !is PhotoUploadState.Uploading) {
            _state.value = PhotoUploadState.Idle
        }
    }

    fun uploadPhoto(
        uri: Uri,
        questionAutoId: String,
        clientCode: String,
        designation: String,
        visitType: String,
        userId: String,
        userName: String,
        asmtId: String,
        locationId: String,
        companyCode: String
    ) {

        Log.d("PHOTO_DEBUG", "uploadPhoto() called")
        Log.d("PHOTO_DEBUG", "URI = $uri")
        Log.d("PHOTO_DEBUG", "Question ID = $questionAutoId")
        if (_state.value is PhotoUploadState.Uploading) return

        _state.value = PhotoUploadState.Uploading(questionAutoId)

        viewModelScope.launch {
            try {
                val base64 = withContext(Dispatchers.IO) {
                    CommonClass.getBase64FromUri(
                        getApplication<Application>().applicationContext,
                        uri
                    )
                }
                Log.d("PHOTO_DEBUG", "Base64 length = ${base64.length}")

                if (base64.isEmpty()) {
                    Log.e("PHOTO_DEBUG", "Base64 is EMPTY")
                    _state.value = PhotoUploadState.Failed(questionAutoId)
                    return@launch
                }



                val response = withContext(Dispatchers.IO) {
                    Log.d("PHOTO_DEBUG", "API CALL STARTING")
                    RetrofitInstance.apiInstance.insertVisitImage(
                        "sams",
                        clientCode,
                        designation,
                        visitType,
                        questionAutoId,
                        userId,
                        userName,
                        base64,
                        asmtId,
                        locationId,
                        companyCode
                    ).execute()
                }

                if (response.isSuccessful && response.body() != null) {
                    uploadedQuestionIds.add(questionAutoId)
                    _state.value = PhotoUploadState.Success(questionAutoId)
                } else {
                    Log.e(
                        "IMAGE_UPLOAD",
                        "HTTP ${response.code()}: ${response.errorBody()?.string()}"
                    )
                    _state.value = PhotoUploadState.Failed(questionAutoId)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("IMAGE_UPLOAD", "Upload failed", e)
                _state.value = PhotoUploadState.Failed(questionAutoId)
            }
        }
    }
}
