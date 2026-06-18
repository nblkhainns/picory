package com.nabilakhairunnisa0028.picory.ui.screen

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.model.MomentRequest
import com.nabilakhairunnisa0028.picory.network.ApiStatus
import com.nabilakhairunnisa0028.picory.network.MomentApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

class MainViewModel : ViewModel() {

    var data = mutableStateOf(emptyList<Moment>())
        private set

    var status = MutableStateFlow(ApiStatus.LOADING)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun retrieveData(userEmail: String) {
        if (userEmail.isEmpty()) {
            status.value = ApiStatus.FAILED
            errorMessage.value = "User belum login"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            try {
                val result = MomentApi.service.getMoments(
                    userEmail = "eq.$userEmail"
                )

                data.value = result
                status.value = ApiStatus.SUCCESS
            } catch (e: Exception) {
                status.value = ApiStatus.FAILED
                errorMessage.value = e.message
            }
        }
    }

    fun saveData(userEmail: String, title: String, caption: String, bitmap: Bitmap
    ) {
        if (userEmail.isEmpty()) {
            errorMessage.value = "User belum login"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            try {
                val fileName = createFileName(userEmail)
                val imageBody = bitmap.toImageRequestBody()

                val uploadResponse = MomentApi.service.uploadImage(
                    url = MomentApi.getUploadUrl(fileName),
                    image = imageBody
                )

                if (!uploadResponse.isSuccessful) {
                    throw Exception("Gagal upload gambar: ${uploadResponse.code()}")
                }

                val imageUrl = MomentApi.getImageUrl(fileName)

                val momentRequest = MomentRequest(
                    user_email = userEmail,
                    title = title,
                    caption = caption,
                    image_url = imageUrl,
                    is_favorite = false
                )

                MomentApi.service.addMoment(moment = momentRequest)

                retrieveData(userEmail)
            } catch (e: Exception) {
                status.value = ApiStatus.FAILED
                errorMessage.value = e.message
            }
        }
    }

    fun deleteData(userEmail: String, momentId: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            try {
                val response = MomentApi.service.deleteMoment(
                    id = "eq.$momentId"
                )

                if (!response.isSuccessful) {
                    throw Exception("Gagal hapus data: ${response.code()}")
                }

                retrieveData(userEmail)
            } catch (e: Exception) {
                status.value = ApiStatus.FAILED
                errorMessage.value = e.message
            }
        }
    }

    fun updateData(
        userEmail: String,
        moment: Moment,
        title: String,
        caption: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            try {
                val request = MomentRequest(
                    user_email = userEmail,
                    title = title,
                    caption = caption,
                    image_url = moment.image_url,
                    is_favorite = moment.is_favorite ?: false
                )

                MomentApi.service.updateMoment(
                    id = "eq.${moment.id}",
                    moment = request
                )

                retrieveData(userEmail)
            } catch (e: Exception) {
                status.value = ApiStatus.FAILED
                errorMessage.value = e.message
            }
        }
    }

    private fun createFileName(userEmail: String): String {
        val safeEmail = userEmail.replace("@", "_").replace(".", "_")
        val time = System.currentTimeMillis()
        return "$safeEmail/moment_$time.jpg"
    }

    private fun Bitmap.toImageRequestBody(): RequestBody {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 90, outputStream)

        val byteArray = outputStream.toByteArray()

        return byteArray.toRequestBody(
            "image/jpeg".toMediaTypeOrNull()
        )
    }
    fun clearMessage() { errorMessage.value = null }
}