package com.nexuspay.core.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor() {
    fun isSecure(): Boolean = true
}
