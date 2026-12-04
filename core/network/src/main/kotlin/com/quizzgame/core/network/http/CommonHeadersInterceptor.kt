package com.quizzgame.core.network.http

import com.quizzgame.core.network.config.NetworkConfiguration
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.Locale

internal class CommonHeadersInterceptor(
    private val configuration: NetworkConfiguration,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!configuration.baseUrl.accepts(chain.request().url)) {
            throw IOException("API request must use the configured origin")
        }
        val headers = configuration.headers
        val request = chain.request().newBuilder()
            .header(HttpHeaderNames.ACCEPT, HttpHeaderValues.APPLICATION_JSON)
            .header(HttpHeaderNames.ACCEPT_LANGUAGE, Locale.getDefault().toLanguageTag())
            .header(HttpHeaderNames.X_ENDPOINT_VERSION, HttpHeaderValues.ENDPOINT_VERSION)
            .header(HttpHeaderNames.X_CLIENT_PLATFORM, headers.clientPlatform)
            .header(HttpHeaderNames.USER_AGENT, headers.userAgent)
        return chain.proceed(request.build())
    }
}
