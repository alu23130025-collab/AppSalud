package com.atom.appsalud.di

import android.content.Context
import androidx.room.Room
import com.atom.appsalud.datastore.StoreOnboarding
import com.atom.appsalud.room.SaludDatabase
import com.atom.appsalud.room.SaludDatabaseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de Dagger Hilt encargado de proveer la base de datos Room, su DAO
 * y el almacenamiento de preferencias de Onboarding como Singletons.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun providesSaludDao(saludDatabase: SaludDatabase): SaludDatabaseDao {
        return saludDatabase.saludDao()
    }

    @Singleton
    @Provides
    fun providesSaludDatabase(
        @ApplicationContext context: Context
    ): SaludDatabase {
        return Room.databaseBuilder(
            context,
            SaludDatabase::class.java,
            "salud_db"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Singleton
    @Provides
    fun providesStoreOnboarding(
        @ApplicationContext context: Context
    ): StoreOnboarding {
        return StoreOnboarding(context)
    }
}
