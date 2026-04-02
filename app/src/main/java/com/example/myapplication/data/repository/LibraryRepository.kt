package com.example.myapplication.data.repository

import com.example.myapplication.data.model.*
import com.example.myapplication.data.network.NetworkModule
import retrofit2.Response

class LibraryRepository(private val networkModule: NetworkModule) {

    private suspend fun getService() = networkModule.getCurrentApiService()

    // Books
    suspend fun getBooks() = getService().getBooks()
    suspend fun createBook(book: Book) = getService().createBook(book)
    suspend fun getBook(id: String) = getService().getBook(id)
    suspend fun updateBook(id: String, book: Book) = getService().updateBook(id, book)
    suspend fun deleteBook(id: String) = getService().deleteBook(id)

    // Categories
    suspend fun getCategories() = getService().getCategories()
    suspend fun createCategory(category: Category) = getService().createCategory(category)
    suspend fun getCategory(id: String) = getService().getCategory(id)
    suspend fun updateCategory(id: String, category: Category) = getService().updateCategory(id, category)
    suspend fun deleteCategory(id: String) = getService().deleteCategory(id)

    // Publishers
    suspend fun getPublishers() = getService().getPublishers()
    suspend fun createPublisher(publisher: Publisher) = getService().createPublisher(publisher)
    suspend fun getPublisher(id: String) = getService().getPublisher(id)
    suspend fun updatePublisher(id: String, publisher: Publisher) = getService().updatePublisher(id, publisher)
    suspend fun deletePublisher(id: String) = getService().deletePublisher(id)

    // Writers
    suspend fun getWriters() = getService().getWriters()
    suspend fun createWriter(writer: Writer) = getService().createWriter(writer)
    suspend fun getWriter(id: String) = getService().getWriter(id)
    suspend fun updateWriter(id: String, writer: Writer) = getService().updateWriter(id, writer)
    suspend fun deleteWriter(id: String) = getService().deleteWriter(id)

    // Relational
    suspend fun getBooksByCategory(categoryId: String) = getService().getBooksByCategory(categoryId)
    suspend fun getBooksByPublisher(publisherId: String) = getService().getBooksByPublisher(publisherId)
    suspend fun getBooksByWriter(writerId: String) = getService().getBooksByWriter(writerId)
}
