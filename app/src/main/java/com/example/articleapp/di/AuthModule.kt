package com.example.articleapp.di

import com.example.articleapp.BuildConfig
import com.example.articleapp.data.AppRetrofitService
import com.example.articleapp.data.repositories.auth.AuthRemoteDataSource
import com.example.articleapp.data.repositories.auth.AuthRepository
import com.example.articleapp.data.repositories.auth.AuthService
import com.example.articleapp.data.repositories.interceptor.AccessTokenInterceptor
import com.example.articleapp.security.AuthStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
class AuthModule {

    @Provides
    @ViewModelScoped
    fun providesAuthService(
        accessTokenInterceptor: AccessTokenInterceptor
    ): AuthService {
        return AppRetrofitService.Builder()
            .withAuthInterceptor(true)
            .accessTokenInterceptor(accessTokenInterceptor)
            .enableHttpLogging(BuildConfig.DEBUG)
            .build(BuildConfig.BASE_URL, AuthService::class.java)
    }

    @Provides
    @ViewModelScoped
    fun providesAuthRemoteDataSource(authService: AuthService): AuthRemoteDataSource {
        return AuthRemoteDataSource(authService)
    }

    @Provides
    fun providesAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        authStorage: AuthStorage,
    ): AuthRepository {
        return AuthRepository(authRemoteDataSource, authStorage)
    }

}