package com.coinexchange.data

import com.coinexchange.data.network.CoinMarketCapService
import com.coinexchange.data.network.ExchangeAssetsResponseDto
import com.coinexchange.data.network.ExchangeInfoResponseDto
import com.coinexchange.data.network.ExchangeListingsResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ExchangeRepositoryImplTest {

    private val service = mockk<CoinMarketCapService>()
    private val repository = ExchangeRepositoryImpl(service)

    @Test
    fun `getExchanges maps listings response`() = runTest {
        coEvery { service.getExchangeListings(limit = 20, sort = any()) } returns
            ExchangeListingsResponseDto(
                data = listOf(
                    ExchangeListingsResponseDto.ExchangeListingDto(
                        id = 1,
                        name = "Binance",
                        slug = "binance",
                        dateLaunched = "2017-07-14T00:00:00.000Z",
                        spotVolumeUsd = 123.45,
                    ),
                ),
            )
        coEvery { service.getExchangeInfo("1") } returns
            ExchangeInfoResponseDto(
                data = mapOf(
                    "1" to ExchangeInfoResponseDto.ExchangeInfoDto(
                        id = 1,
                        name = "Binance",
                        logo = "https://logo",
                        description = "Largest exchange",
                        dateLaunched = "2017-07-15T00:00:00.000Z",
                        weeklyVisits = 999,
                        spotVolumeUsd = 500.0,
                    ),
                ),
            )

        val result = repository.getExchanges()

        assertEquals(1, result.size)
        assertEquals("Binance", result.first().name)
        assertEquals("binance", result.first().slug)
        assertEquals("https://logo", result.first().detail?.logoUrl)
        assertEquals("2017-07-15T00:00:00.000Z", result.first().date_launched)
        assertEquals(500.0, result.first().spot_volume_usd ?: 0.0, 0.0)
    }

    @Test
    fun `getExchangeDetail returns info with assets`() = runTest {
        coEvery { service.getExchangeInfo("1") } returns
            ExchangeInfoResponseDto(
                data = mapOf(
                    "1" to ExchangeInfoResponseDto.ExchangeInfoDto(
                        id = 1,
                        name = "Binance",
                        logo = "https://logo",
                        description = "Largest exchange",
                        dateLaunched = "2017-07-14T00:00:00.000Z",
                        weeklyVisits = 999,
                        spotVolumeUsd = 500.0,
                    ),
                ),
            )
        coEvery { service.getExchangeAssets(1) } returns
            ExchangeAssetsResponseDto(
                data = listOf(
                    assetDto(name = "Bitcoin", symbol = "BTC", priceUsd = 63000.0),
                    ExchangeAssetsResponseDto.ExchangeAssetDto(currency = null),
                    assetDto(name = null, symbol = "ETH", priceUsd = 3000.0),
                    assetDto(name = "Solana", symbol = "", priceUsd = 150.0),
                    assetDto(name = "Cardano", symbol = "ADA", priceUsd = null),
                ),
            )

        val result = repository.getExchangeDetail(1)

        assertEquals("Binance", result.name)
        assertEquals(1, result.assets.size)
        assertEquals("Bitcoin", result.assets.first().name)
        assertEquals("BTC", result.assets.first().symbol)
        assertEquals(63000.0, result.assets.first().priceUsd, 0.0)
    }

    private fun assetDto(
        name: String?,
        symbol: String?,
        priceUsd: Double?,
    ) = ExchangeAssetsResponseDto.ExchangeAssetDto(
        currency = ExchangeAssetsResponseDto.ExchangeAssetDto.ExchangeAssetCurrencyDto(
            name = name,
            symbol = symbol,
            priceUsd = priceUsd,
        ),
    )
}
