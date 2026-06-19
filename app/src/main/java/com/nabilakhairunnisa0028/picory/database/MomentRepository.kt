package com.nabilakhairunnisa0028.picory.database

import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.model.MomentRequest
import com.nabilakhairunnisa0028.picory.network.MomentApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.net.URL
import kotlin.math.abs

class MomentRepository(
    private val momentDao: MomentDao,
    private val filesDir: File
) {
    fun getLocalMoments(userEmail: String): Flow<List<Moment>> {
        return momentDao.getMoments(userEmail).map { entities ->
            entities.map { it.toMoment() }
        }
    }

    suspend fun refreshMoments(userEmail: String) {
        syncPendingMoments()

        val result = MomentApi.service.getMoments(
            userEmail = "eq.$userEmail"
        )

        val entities = result.map { moment ->
            val oldLocalPath = momentDao.getMomentById(moment.id)?.local_image_path

            val localPath = if (!oldLocalPath.isNullOrBlank() && File(oldLocalPath).exists()) {
                oldLocalPath
            } else {
                downloadImageToLocal(
                    id = moment.id,
                    imageUrl = moment.image_url
                )
            }

            moment.toEntity().copy(
                local_image_path = localPath,
                sync_status = SYNCED
            )
        }

        momentDao.deleteSyncedByUser(userEmail)
        momentDao.insertMoments(entities)
    }

    suspend fun addLocalMoment(moment: MomentEntity) {
        momentDao.insertMoment(moment)
    }

    suspend fun uploadImage(
        uploadUrl: String,
        imageBody: RequestBody
    ): Response<Unit> {
        return MomentApi.service.uploadImage(
            url = uploadUrl,
            image = imageBody
        )
    }

    suspend fun addMoment(momentRequest: MomentRequest): List<Moment> {
        val result = MomentApi.service.addMoment(moment = momentRequest)

        momentDao.insertMoments(
            result.map { it.toEntity() }
        )

        return result
    }

    suspend fun updateMoment(
        id: Long,
        momentRequest: MomentRequest
    ): List<Moment> {
        val result = MomentApi.service.updateMoment(
            id = "eq.$id",
            moment = momentRequest
        )

        momentDao.insertMoments(
            result.map { it.toEntity() }
        )

        return result
    }

    suspend fun deleteMoment(id: Long) {
        if (id < 0) {
            momentDao.deleteMoment(id)
            return
        }

        try {
            val response = MomentApi.service.deleteMoment(
                id = "eq.$id"
            )

            if (!response.isSuccessful) {
                throw Exception("Gagal hapus data: ${response.code()}")
            }

            momentDao.deleteMoment(id)
        } catch (e: Exception) {
            momentDao.updateSyncStatus(
                id = id,
                syncStatus = PENDING_DELETE
            )
        }
    }

    suspend fun syncPendingMoments() {
        val pendingMoments = momentDao.getPendingMoments()

        pendingMoments.forEach { moment ->
            when (moment.sync_status) {
                PENDING_ADD -> syncPendingAdd(moment)
                PENDING_UPDATE -> syncPendingUpdate(moment)
                PENDING_DELETE -> syncPendingDelete(moment)
            }
        }
    }

    private suspend fun syncPendingAdd(moment: MomentEntity) {
        val localPath = moment.local_image_path ?: return
        val fileName = createRemoteFileName(moment)
        val imageBody = fileToRequestBody(localPath)

        val uploadResponse = MomentApi.service.uploadImage(
            url = MomentApi.getUploadUrl(fileName),
            image = imageBody
        )

        if (!uploadResponse.isSuccessful) {
            throw Exception("Gagal sync upload: ${uploadResponse.code()}")
        }

        val imageUrl = MomentApi.getImageUrl(fileName)

        val request = MomentRequest(
            user_email = moment.user_email,
            title = moment.title,
            caption = moment.caption,
            image_url = imageUrl,
            is_favorite = moment.is_favorite ?: false
        )

        val result = MomentApi.service.addMoment(moment = request)

        momentDao.deleteMoment(moment.id)

        momentDao.insertMoments(
            result.map {
                it.toEntity().copy(
                    local_image_path = localPath,
                    sync_status = SYNCED
                )
            }
        )
    }

    private suspend fun syncPendingUpdate(moment: MomentEntity) {
        if (moment.id < 0) {
            syncPendingAdd(moment)
            return
        }

        val request = MomentRequest(
            user_email = moment.user_email,
            title = moment.title,
            caption = moment.caption,
            image_url = moment.image_url,
            is_favorite = moment.is_favorite ?: false
        )

        val result = MomentApi.service.updateMoment(
            id = "eq.${moment.id}",
            moment = request
        )

        momentDao.insertMoments(
            result.map {
                it.toEntity().copy(
                    local_image_path = moment.local_image_path,
                    sync_status = SYNCED
                )
            }
        )
    }

    private suspend fun syncPendingDelete(moment: MomentEntity) {
        if (moment.id < 0) {
            momentDao.deleteMoment(moment.id)
            return
        }

        val response = MomentApi.service.deleteMoment(
            id = "eq.${moment.id}"
        )

        if (!response.isSuccessful) {
            throw Exception("Gagal sync delete: ${response.code()}")
        }

        momentDao.deleteMoment(moment.id)
    }

    private fun fileToRequestBody(path: String): RequestBody {
        val file = File(path)

        return file.readBytes().toRequestBody(
            "image/jpeg".toMediaTypeOrNull()
        )
    }

    private fun createRemoteFileName(moment: MomentEntity): String {
        val safeEmail = moment.user_email.replace("@", "_").replace(".", "_")
        return "$safeEmail/moment_${abs(moment.id)}.jpg"
    }

    private fun downloadImageToLocal(
        id: Long,
        imageUrl: String?
    ): String? {
        if (imageUrl.isNullOrBlank()) return null
        if (!imageUrl.startsWith("http")) return imageUrl

        return try {
            val folder = File(filesDir, "moment_images")
            if (!folder.exists()) {
                folder.mkdirs()
            }

            val file = File(folder, "moment_${kotlin.math.abs(id)}.jpg")

            if (file.exists()) {
                return file.absolutePath
            }

            URL(imageUrl).openStream().use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}

