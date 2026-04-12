package com.coinexchange.data

import android.content.Context
import com.coinexchange.BuildConfig
import com.coinexchange.data.connectivity.AndroidNetworkMonitor
import com.coinexchange.data.network.ApiKeyInterceptor
import com.coinexchange.data.network.CoinMarketCapService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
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
    val networkMonitor = AndroidNetworkMonitor(context)

    val exchangeRepository: ExchangeRepository = ExchangeRepositoryImpl(
        service = coinMarketCapService,
        networkMonitor = networkMonitor,
    )

    private companion object {
        const val BASE_URL = "https://pro-api.coinmarketcap.com/"
    }
}
