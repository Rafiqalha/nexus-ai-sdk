package com.nexuspay.core.network

import com.nexuspay.core.network.api.AuthApiService
import com.nexuspay.core.network.api.LedgerApiService
import com.nexuspay.core.network.api.NotificationApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    @Named("AuthRetrofit")
    fun provideAuthRetrofit(okHttpClient: OkHttpClient): Retrofit {
        // http://127.0.0.1:3001/ connects Android emulator to host localhost:3001
        return Retrofit.Builder()
            .baseUrl("http://127.0.0.1:3001/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @Named("LedgerRetrofit")
    fun provideLedgerRetrofit(okHttpClient: OkHttpClient): Retrofit {
        // http://127.0.0.1:3003/ connects Android emulator to host localhost:3003
        return Retrofit.Builder()
            .baseUrl("http://127.0.0.1:3003/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @Named("NotificationRetrofit")
    fun provideNotificationRetrofit(okHttpClient: OkHttpClient): Retrofit {
        // http://127.0.0.1:3004/ connects Android emulator to host localhost:3004
        return Retrofit.Builder()
            .baseUrl("http://127.0.0.1:3004/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(@Named("AuthRetrofit") retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideLedgerApiService(@Named("LedgerRetrofit") retrofit: Retrofit): LedgerApiService {
        return retrofit.create(LedgerApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNotificationApiService(@Named("NotificationRetrofit") retrofit: Retrofit): NotificationApiService {
        return retrofit.create(NotificationApiService::class.java)
    }
}
