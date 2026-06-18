package com.nabilakhairunnisa0028.picory.model

data class MomentRequest(
    val user_email: String,
    val title: String?,
    val caption: String?,
    val image_url: String?,
    val is_favorite: Boolean = false
)