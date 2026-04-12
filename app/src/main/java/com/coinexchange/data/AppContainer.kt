package com.coinexchange.data

import com.coinexchange.BuildConfig
import com.coinexchange.data.network.ApiKeyInterceptor
import com.coinexchange.data.network.CoinMarketCapService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(ApiKeyInterceptor(BuildConfig.COINMARKETCAP_API_KEY))
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val coinMarketCapService = retrofit.create(CoinMarketCapService::class.java)

    val exchangeRepository: ExchangeRepository = ExchangeRepositoryImpl(coinMarketCapService)

    private companion object {
        const val BASE_URL = "https://pro-api.coinmarketcap.com/"
    }
}
