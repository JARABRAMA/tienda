package com.jarabrama.tienda.di

import android.content.Context
import androidx.room.Room
import com.jarabrama.tienda.infrastructure.room.TiendaDatabase
import com.jarabrama.tienda.infrastructure.room.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideTiendaDatabase(
        @ApplicationContext context: Context,
    ): TiendaDatabase = Room.databaseBuilder(
        context,
        TiendaDatabase::class.java,
        "tienda.db",
    ).build()

    @Provides
    fun provideUserDao(database: TiendaDatabase): UserDao = database.userDao()
}
