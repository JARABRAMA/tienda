package com.jarabrama.tienda.di

import com.jarabrama.tienda.domain.ports.LocalUserPort
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import com.jarabrama.tienda.domain.ports.ProductBatchPort
import com.jarabrama.tienda.domain.ports.ProductPort
import com.jarabrama.tienda.domain.ports.UserPort
import com.jarabrama.tienda.infrastructure.room.RoomUserRepository
import com.jarabrama.tienda.infrastructure.security.BcryptPasswordEncryptor
import com.jarabrama.tienda.infrastructure.supabase.SupabaseProductBatchRepository
import com.jarabrama.tienda.infrastructure.supabase.SupabaseProductRepository
import com.jarabrama.tienda.infrastructure.supabase.SupabaseUserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserPort(implementation: SupabaseUserRepository): UserPort

    @Binds
    @Singleton
    abstract fun bindLocalUserPort(implementation: RoomUserRepository): LocalUserPort

    @Binds
    @Singleton
    abstract fun bindProductPort(implementation: SupabaseProductRepository): ProductPort

    @Binds
    @Singleton
    abstract fun bindProductBatchPort(implementation: SupabaseProductBatchRepository): ProductBatchPort

    @Binds
    @Singleton
    abstract fun bindPasswordEncryptor(implementation: BcryptPasswordEncryptor): PasswordEncryptor
}
