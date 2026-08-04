package com.nexuspay.core.network

import com.nexuspay.core.security.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val bearerToken = sessionManager.getFormattedBearerToken()

        val requestBuilder = originalRequest.newBuilder()
        if (bearerToken != null && originalRequest.header("Authorization") == null) {
            requestBuilder.addHeader("Authorization", bearerToken)
        }

        return chain.proceed(requestBuilder.build())
    }
}
