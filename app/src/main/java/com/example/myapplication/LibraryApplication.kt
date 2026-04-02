package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.repository.BaseUrlRepository
import com.example.myapplication.data.repository.LibraryRepository

class LibraryApplication : Application() {
    lateinit var baseUrlRepository: BaseUrlRepository
    lateinit var networkModule: NetworkModule
    lateinit var libraryRepository: LibraryRepository

    override fun onCreate() {
        super.onCreate()
        baseUrlRepository = BaseUrlRepository(this)
        networkModule = NetworkModule(this, baseUrlRepository)
        libraryRepository = LibraryRepository(networkModule)
    }
}
