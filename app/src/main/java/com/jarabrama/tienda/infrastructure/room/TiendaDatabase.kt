package com.jarabrama.tienda.infrastructure.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TiendaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
