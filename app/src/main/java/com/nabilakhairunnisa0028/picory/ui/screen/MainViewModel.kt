package com.nabilakhairunnisa0028.picory.ui.screen

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nabilakhairunnisa0028.picory.R
import com.nabilakhairunnisa0028.picory.database.MomentDatabase
import com.nabilakhairunnisa0028.picory.database.MomentEntity
import com.nabilakhairunnisa0028.picory.database.MomentRepository
import com.nabilakhairunnisa0028.picory.database.PENDING_ADD
import com.nabilakhairunnisa0028.picory.database.PENDING_UPDATE
import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.network.ApiStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application

    private val database = MomentDatabase.getDatabase(application)

    private val repository = MomentRepository(
        momentDao = database.momentDao(),
        filesDir = application.filesDir
    )

    private var localDataJob: Job? = null

    var data = mutableStateOf(emptyList<Moment>())
        private set

    var status = MutableStateFlow(ApiStatus.LOADING)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun retrieveData(userEmail: String) {
        if (userEmail.isEmpty()) {
            status.value = ApiStatus.FAILED
            errorMessage.value = app.getString(R.string.pemberitahuan_login)
            return
        }

        localDataJob?.cancel()

        localDataJob = viewModelScope.launch {
            repository.getLocalMoments(userEmail).collect { localData ->
                data.value = localData
                status.value = ApiStatus.SUCCESS
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.refreshMoments(userEmail)
            } catch (e: Exception) {
                if (data.value.isEmpty()) {
                    status.value = ApiStatus.FAILED
                    errorMessage.value = app.getString(R.string.pemberitahuan_koneksi)
                } else {
                    status.value = ApiStatus.SUCCESS
                    errorMessage.value = app.getString(R.string.pemberitahuan_koneksi1)
                }
            }
        }
    }

    fun saveData(userEmail: String, title: String, caption: String, bitmap: Bitmap
    ) {
        if (userEmail.isEmpty()) {
            errorMessage.value = app.getString(R.string.pemberitahuan_login)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            val localId = -System.currentTimeMillis()
            val localImagePath = saveBitmapToLocalFile(bitmap, localId)

            val localMoment = MomentEntity(
                id = localId,
                user_email = userEmail,
                title = title,
                caption = caption,
                image_url = null,
                created_at = null,
                is_favorite = false,
                local_image_path = localImagePath,
                sync_status = PENDING_ADD
            )

            repository.addLocalMoment(localMoment)
            status.value = ApiStatus.SUCCESS

            try {
                repository.syncPendingMoments()
                repository.refreshMoments(userEmail)
            } catch (e: Exception) {
                status.value = ApiStatus.SUCCESS
            }
        }
    }

    fun deleteData(userEmail: String, momentId: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            try {
                repository.deleteMoment(momentId)
                status.value = ApiStatus.SUCCESS
            } catch (e: Exception) {
                status.value = ApiStatus.SUCCESS
            }
        }
    }

    fun updateData(userEmail: String, moment: Moment, title: String, caption: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            errorMessage.value = null

            val syncStatus = if (moment.id < 0) {
                PENDING_ADD
            } else {
                PENDING_UPDATE
            }

            val localImagePath = if (moment.image_url?.startsWith("/") == true) {
                moment.image_url
            } else {
                null
            }

            val remoteImageUrl = if (moment.image_url?.startsWith("http") == true) {
                moment.image_url
            } else {
                null
            }

            val localMoment = MomentEntity(
                id = moment.id,
                user_email = userEmail,
                title = title,
                caption = caption,
                image_url = remoteImageUrl,
                created_at = moment.created_at,
                is_favorite = moment.is_favorite ?: false,
                local_image_path = localImagePath,
                sync_status = syncStatus
            )

            repository.addLocalMoment(localMoment)
            status.value = ApiStatus.SUCCESS

            try {
                repository.syncPendingMoments()
                repository.refreshMoments(userEmail)
            } catch (e: Exception) {
                status.value = ApiStatus.SUCCESS
            }
        }
    }

    private fun saveBitmapToLocalFile(bitmap: Bitmap, id: Long): String {
        val folder = File(app.filesDir, "moment_images")
        if (!folder.exists()) {
            folder.mkdirs()
        }

        val file = File(folder, "moment_${abs(id)}.jpg")

        FileOutputStream(file).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        }

        return file.absolutePath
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

    fun clearMessage() {
        errorMessage.value = null
    }
}