package com.coinexchange.data.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface CoinMarketCapService {
    @GET("v1/exchange/map")
    suspend fun getExchangeListings(
        @Query("start") start: Int,
        @Query("limit") limit: Int,
        @Query("sort") sort: String = "volume_24h",
    ): ExchangeListingsResponseDto

    @GET("v1/exchange/info")
    suspend fun getExchangeInfo(
        @Query("id") ids: String,
    ): ExchangeInfoResponseDto

    @GET("v1/exchange/assets")
    suspend fun getExchangeAssets(
        @Query("id") id: Int,
    ): ExchangeAssetsResponseDto
}

data class ExchangeListingsResponseDto(
    @SerializedName("data")
    val data: List<ExchangeListingDto>,
) {
    data class ExchangeListingDto(
        @SerializedName("id")
        val id: Int,
        @SerializedName("name")
        val name: String,
        @SerializedName("slug")
        val slug: String,
        @SerializedName("date_launched")
        val dateLaunched: String? = "N/A",
        @SerializedName("spot_volume_usd")
        val spotVolumeUsd: Double? = 0.0,
    )
}

data class ExchangeInfoResponseDto(
    @SerializedName("data")
    val data: Map<String, ExchangeInfoDto>,
) {
    data class ExchangeInfoDto(
        @SerializedName("id")
        val id: Int,
        @SerializedName("name")
        val name: String,
        @SerializedName("logo")
        val logo: String?,
        @SerializedName("description")
        val description: String?,
        @SerializedName("date_launched")
        val dateLaunched: String?,
        @SerializedName("weekly_visits")
        val weeklyVisits: Long?,
        @SerializedName("spot_volume_usd")
        val spotVolumeUsd: Double?,
    )
}

data class ExchangeAssetsResponseDto(
    @SerializedName("data")
    val data: List<ExchangeAssetDto>,
) {
    data class ExchangeAssetDto(
        @SerializedName("currency")
        val currency: ExchangeAssetCurrencyDto?,
    ) {
        data class ExchangeAssetCurrencyDto(
            @SerializedName("name")
            val name: String?,
            @SerializedName("symbol")
            val symbol: String?,
            @SerializedName("price_usd")
            val priceUsd: Double?,
        )
    }
}
