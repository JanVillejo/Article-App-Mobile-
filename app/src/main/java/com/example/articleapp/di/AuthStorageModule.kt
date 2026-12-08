package kyc.boilerplate.app.di

import android.content.Context
import com.example.articleapp.security.AuthStorage
import com.example.articleapp.security.AuthStorageDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Single source of truth for [AuthStorage] - Tink AEAD-encrypted (AndroidKeystore-backed)
 * DataStore. See docs/guide/security.md for why this is the only implementation.
 */
@Module
@InstallIn(SingletonComponent::class)
object AuthStorageModule {
    @Provides @Singleton
    fun provideAuthStorage(@ApplicationContext context: Context): AuthStorage =
        AuthStorageDataStore(context)
}
