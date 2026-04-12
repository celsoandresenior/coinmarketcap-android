package com.coinexchange.data

import com.coinexchange.data.network.CoinMarketCapService
import com.coinexchange.data.network.ExchangeAssetsResponseDto
import com.coinexchange.data.network.ExchangeInfoResponseDto
import com.coinexchange.model.Exchange
import com.coinexchange.model.ExchangeAsset
import com.coinexchange.model.ExchangeDetail

interface ExchangeRepository {
    suspend fun getExchanges(limit: Int = DEFAULT_LIMIT): List<Exchange>
    suspend fun getExchangeDetail(exchangeId: Int): ExchangeDetail

    companion object {
        const val DEFAULT_LIMIT = 20
    }
}

class ExchangeRepositoryImpl(
    private val service: CoinMarketCapService,
) : ExchangeRepository {

    override suspend fun getExchanges(limit: Int): List<Exchange> {
        val listings = service.getExchangeListings(limit = limit)
        val exchanges = listings.data.map { it.toExchange() }
        if (exchanges.isEmpty()) return exchanges

        val details = service.getExchangeInfo(exchanges.joinToString(separator = ",") { it.id.toString() }).data
        return exchanges.map { exchange ->
            val detail = details[exchange.id.toString()]?.toExchangeDetail(assets = emptyList())
            exchange.copy(
                detail = detail,
                date_launched = detail?.dateLaunched ?: exchange.date_launched,
                spot_volume_usd = detail?.spotVolumeUsd ?: exchange.spot_volume_usd,
            )
        }
    }

    override suspend fun getExchangeDetail(exchangeId: Int): ExchangeDetail {
        val info = service.getExchangeInfo(exchangeId.toString())
            .data[exchangeId.toString()]
            ?: error("Exchange info not found for id=$exchangeId")
        val assets = service.getExchangeAssets(exchangeId).data.mapNotNull { it.toExchangeAssetOrNull() }
        return info.toExchangeDetail(assets)
    }
}

private fun com.coinexchange.data.network.ExchangeListingsResponseDto.ExchangeListingDto.toExchange(): Exchange = Exchange(
    id = id,
    name = name,
    slug = slug,
    date_launched = dateLaunched ?: "N/A",
    spot_volume_usd = spotVolumeUsd ?: 0.0,
)

private fun ExchangeInfoResponseDto.ExchangeInfoDto.toExchangeDetail(
    assets: List<ExchangeAsset>,
): ExchangeDetail = ExchangeDetail(
    id = id,
    name = name,
    description = description.orEmpty(),
    logoUrl = logo.orEmpty(),
    dateLaunched = dateLaunched.orEmpty(),
    weeklyVisits = weeklyVisits ?: 0,
    spotVolumeUsd = spotVolumeUsd ?: 0.0,
    assets = assets,
)

private fun ExchangeAssetsResponseDto.ExchangeAssetDto.toExchangeAssetOrNull(): ExchangeAsset? {
    val currency = currency ?: return null
    val validName = currency.name?.takeIf { it.isNotBlank() } ?: return null
    val validSymbol = currency.symbol?.takeIf { it.isNotBlank() } ?: return null
    val validPriceUsd = currency.priceUsd ?: return null

    return ExchangeAsset(
        name = validName,
        symbol = validSymbol,
        priceUsd = validPriceUsd,
    )
}
