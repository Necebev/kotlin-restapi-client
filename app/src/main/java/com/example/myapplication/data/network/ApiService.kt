package com.example.myapplication.data.network

import com.example.myapplication.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Books
    @GET("books")
    suspend fun getBooks(): ApiResponse<Book>

    @POST("books")
    suspend fun createBook(@Body book: Book): Response<Unit>

    @GET("books/{id}")
    suspend fun getBook(@Path("id") id: String): ApiResponse<Book>

    @PUT("books/{id}")
    suspend fun updateBook(@Path("id") id: String, @Body book: Book): Response<Unit>

    @DELETE("books/{id}")
    suspend fun deleteBook(@Path("id") id: String): Response<Unit>

    // Categories
    @GET("categories")
    suspend fun getCategories(): ApiResponse<Category>

    @POST("categories")
    suspend fun createCategory(@Body category: Category): Response<Unit>

    @GET("categories/{id}")
    suspend fun getCategory(@Path("id") id: String): ApiResponse<Category>

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: String, @Body category: Category): Response<Unit>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): Response<Unit>

    // Publishers
    @GET("publishers")
    suspend fun getPublishers(): ApiResponse<Publisher>

    @POST("publishers")
    suspend fun createPublisher(@Body publisher: Publisher): Response<Unit>

    @GET("publishers/{id}")
    suspend fun getPublisher(@Path("id") id: String): ApiResponse<Publisher>

    @PUT("publishers/{id}")
    suspend fun updatePublisher(@Path("id") id: String, @Body publisher: Publisher): Response<Unit>

    @DELETE("publishers/{id}")
    suspend fun deletePublisher(@Path("id") id: String): Response<Unit>

    // Writers
    @GET("writers")
    suspend fun getWriters(): ApiResponse<Writer>

    @POST("writers")
    suspend fun createWriter(@Body writer: Writer): Response<Unit>

    @GET("writers/{id}")
    suspend fun getWriter(@Path("id") id: String): ApiResponse<Writer>

    @PUT("writers/{id}")
    suspend fun updateWriter(@Path("id") id: String, @Body writer: Writer): Response<Unit>

    @DELETE("writers/{id}")
    suspend fun deleteWriter(@Path("id") id: String): Response<Unit>

    // Relational
    @GET("categories/{categoryId}/books")
    suspend fun getBooksByCategory(@Path("categoryId") categoryId: String): ApiResponse<Book>

    @GET("publishers/{publisherId}/books")
    suspend fun getBooksByPublisher(@Path("publisherId") publisherId: String): ApiResponse<Book>

    @GET("writers/{writerId}/books")
    suspend fun getBooksByWriter(@Path("writerId") writerId: String): ApiResponse<Book>
}
