package com.coinexchange.data.network

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor(
    private val apiKey: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        require(apiKey.isNotBlank()) {
            "CoinMarketCap API key is missing. Set COINMARKETCAP_API_KEY in Gradle properties."
        }

        val request = chain.request()
            .newBuilder()
            .addHeader("X-CMC_PRO_API_KEY", apiKey)
            .build()

        return chain.proceed(request)
    }
}

