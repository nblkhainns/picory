package com.nabilakhairunnisa0028.picory.model

data class Moment(
    val id: Long,
    val user_email: String,
    val title: String?,
    val caption: String?,
    val image_url: String?,
    val created_at: String?,
    val is_favorite: Boolean?
)