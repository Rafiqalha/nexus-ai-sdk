package com.nexuspay.core.security.di

import com.nexuspay.core.security.verification.IdentityVerificationService
import com.nexuspay.core.security.verification.RemoteVerificationService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    @Binds
    abstract fun bindIdentityVerificationService(
        remoteVerificationService: RemoteVerificationService
    ): IdentityVerificationService
}
