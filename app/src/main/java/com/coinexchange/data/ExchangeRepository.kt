package com.coinexchange.data

import com.coinexchange.data.connectivity.AlwaysOnlineNetworkMonitor
import com.coinexchange.data.connectivity.NetworkMonitor
import com.coinexchange.data.network.CoinMarketCapService
import com.coinexchange.data.network.ExchangeAssetsResponseDto
import com.coinexchange.data.network.ExchangeInfoResponseDto
import com.coinexchange.model.Exchange
import com.coinexchange.model.ExchangeAsset
import com.coinexchange.model.ExchangeDetail

interface ExchangeRepository {
    suspend fun getExchanges(
        page: Int = FIRST_PAGE,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        forceRefresh: Boolean = false,
    ): List<Exchange>

    suspend fun getExchangeDetail(
        exchangeId: Int,
        forceRefresh: Boolean = false,
    ): ExchangeDetail

    companion object {
        const val FIRST_PAGE = 1
        const val DEFAULT_PAGE_SIZE = 20
    }
}

class ExchangeRepositoryImpl(
    private val service: CoinMarketCapService,
    private val networkMonitor: NetworkMonitor = AlwaysOnlineNetworkMonitor,
    private val cache: ExchangeMemoryCache = ExchangeMemoryCache(),
) : ExchangeRepository {

    override suspend fun getExchanges(
        page: Int,
        pageSize: Int,
        forceRefresh: Boolean,
    ): List<Exchange> {
        if (!forceRefresh) {
            cache.getExchangePage(page)?.let { return it }
        } else if (page == ExchangeRepository.FIRST_PAGE) {
            cache.clearExchangePages()
        }

        ensureOnline()

        val listings = service.getExchangeListings(
            start = page.toApiStart(pageSize),
            limit = pageSize,
        )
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
        }.also {
            cache.putExchangePage(page, it)
            it.mapNotNull { exchange -> exchange.detail?.let { detail -> exchange.id to detail } }
                .forEach { (exchangeId, detail) -> cache.putExchangeDetail(exchangeId, detail) }
        }
    }

    override suspend fun getExchangeDetail(
        exchangeId: Int,
        forceRefresh: Boolean,
    ): ExchangeDetail {
        if (!forceRefresh) {
            cache.getExchangeDetail(exchangeId)?.takeIf { it.assets.isNotEmpty() }?.let { return it }
        }

        ensureOnline()

        val info = service.getExchangeInfo(exchangeId.toString())
            .data[exchangeId.toString()]
            ?: throw AppException.NotFound
        val assets = service.getExchangeAssets(exchangeId).data.mapNotNull { it.toExchangeAssetOrNull() }
        return info.toExchangeDetail(assets).also { cache.putExchangeDetail(exchangeId, it) }
    }

    private fun ensureOnline() {
        if (!networkMonitor.isOnlineNow()) throw AppException.NoInternet
    }
}

private fun Int.toApiStart(pageSize: Int): Int =
    ((coerceAtLeast(ExchangeRepository.FIRST_PAGE) - 1) * pageSize) + 1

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
