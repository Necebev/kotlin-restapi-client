package com.example.myapplication.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Book(
    val id: String,
    val writerId: String,
    val publisherId: String,
    val categoryId: String,
    val title: String,
    val coverImage: String?,
    val ISBN: String?,
    val price: String?,
    var content: String?
)

@JsonClass(generateAdapter = true)
data class Writer(
    val id: String,
    val name: String,
    val bio: String?
)

@JsonClass(generateAdapter = true)
data class Category(
    val id: String,
    val name: String
)

@JsonClass(generateAdapter = true)
data class Publisher(
    val id: String,
    val name: String
)

data class ApiResponse<T>(
    val code: Int,
    val count: Int?,
    val items: List<T> = emptyList()
)
