package com.nabilakhairunnisa0028.picory.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nabilakhairunnisa0028.picory.model.Moment

const val SYNCED = "SYNCED"
const val PENDING_ADD = "PENDING_ADD"
const val PENDING_UPDATE = "PENDING_UPDATE"
const val PENDING_DELETE = "PENDING_DELETE"

@Entity(tableName = "moments")
data class MomentEntity(
    @PrimaryKey
    val id: Long,
    val user_email: String,
    val title: String?,
    val caption: String?,
    val image_url: String?,
    val created_at: String?,
    val is_favorite: Boolean?,
    val local_image_path: String?,
    val sync_status: String
)

fun MomentEntity.toMoment(): Moment {
    return Moment(
        id = id,
        user_email = user_email,
        title = title,
        caption = caption,
        image_url = local_image_path ?: image_url,
        created_at = created_at,
        is_favorite = is_favorite
    )
}

fun Moment.toEntity(): MomentEntity {
    return MomentEntity(
        id = id,
        user_email = user_email,
        title = title,
        caption = caption,
        image_url = image_url,
        created_at = created_at,
        is_favorite = is_favorite,
        local_image_path = null,
        sync_status = SYNCED
    )
}