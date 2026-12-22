package com.bhavesh.heatwatch.di

import android.content.Context
import androidx.room.Room
import com.bhavesh.heatwatch.data.*
import com.bhavesh.heatwatch.domain.ReadingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun api(): WeatherApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    @Provides @Singleton
    fun db(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "heatwatch.db").build()

    @Provides
    fun dao(db: AppDatabase): ReadingDao = db.readingDao()

    @Provides @Singleton
    fun repository(impl: OfflineFirstRepository): ReadingRepository = impl
}
