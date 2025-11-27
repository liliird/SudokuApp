package com.app.examenapp.di

import com.app.examenapp.data.remote.api.SudokuApi
import com.app.examenapp.data.repository.SudokuRepositoryImpl
import com.app.examenapp.domain.repository.SudokuRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// di/AppModule.kt
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient
            .Builder()
            .addInterceptor { chain ->
                val newRequest =
                    chain
                        .request()
                        .newBuilder()
                        .addHeader("X-Api-Key", "VzXkGz/xpxo3TJrIZM7lYg==eBs303ongyHNLi02")
                        .build()
                chain.proceed(newRequest)
            }.build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit
            .Builder()
            .baseUrl("https://api.api-ninjas.com/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideSudokuApi(retrofit: Retrofit): SudokuApi = retrofit.create(SudokuApi::class.java)

    @Provides
    @Singleton
    fun provideSudokuRepository(api: SudokuApi): SudokuRepository = SudokuRepositoryImpl(api)
}
