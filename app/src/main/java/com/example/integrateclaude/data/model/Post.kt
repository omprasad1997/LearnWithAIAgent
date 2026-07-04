package com.example.integrateclaude.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data class representing a Post object fetched from the REST API.
 */
data class Post(
    @SerializedName("userId") val userId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)
