package com.coinexchange.data

import com.coinexchange.data.network.CoinMarketCapService
import com.coinexchange.data.network.ExchangeAssetsResponseDto
import com.coinexchange.data.network.ExchangeInfoResponseDto
import com.coinexchange.data.network.ExchangeListingsResponseDto
import com.coinexchange.data.connectivity.NetworkMonitor
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class ExchangeRepositoryImplTest {

    private val service = mockk<CoinMarketCapService>()
    private val networkMonitor = FakeNetworkMonitor()
    private val repository = ExchangeRepositoryImpl(
        service = service,
        networkMonitor = networkMonitor,
    )

    @Test
    fun `getExchanges maps listings response`() = runTest {
        coEvery { service.getExchangeListings(start = 1, limit = 20, sort = any()) } returns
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
    fun `getExchanges uses start offset when loading next page`() = runTest {
        coEvery { service.getExchangeListings(start = 21, limit = 20, sort = any()) } returns
            ExchangeListingsResponseDto(
                data = listOf(
                    ExchangeListingsResponseDto.ExchangeListingDto(
                        id = 2,
                        name = "Coinbase",
                        slug = "coinbase",
                    ),
                ),
            )
        coEvery { service.getExchangeInfo("2") } returns
            ExchangeInfoResponseDto(
                data = mapOf(
                    "2" to ExchangeInfoResponseDto.ExchangeInfoDto(
                        id = 2,
                        name = "Coinbase",
                        logo = "https://coinbase",
                        description = "Exchange",
                        dateLaunched = "2012-01-01T00:00:00.000Z",
                        weeklyVisits = 100,
                        spotVolumeUsd = 300.0,
                    ),
                ),
            )

        val result = repository.getExchanges(page = 2)

        assertEquals("Coinbase", result.first().name)
    }

    @Test
    fun `getExchanges returns cached page without another network call`() = runTest {
        coEvery { service.getExchangeListings(start = 1, limit = 20, sort = any()) } returns
            ExchangeListingsResponseDto(
                data = listOf(
                    ExchangeListingsResponseDto.ExchangeListingDto(
                        id = 1,
                        name = "Binance",
                        slug = "binance",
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

        repository.getExchanges()
        repository.getExchanges()

        coVerify(exactly = 1) { service.getExchangeListings(start = 1, limit = 20, sort = any()) }
        coVerify(exactly = 1) { service.getExchangeInfo("1") }
    }

    @Test
    fun `getExchanges throws no internet error before network call`() = runTest {
        networkMonitor.online.value = false

        var capturedError: AppException.NoInternet? = null
        try {
            repository.getExchanges()
            fail("Expected NoInternet exception")
        } catch (error: AppException.NoInternet) {
            capturedError = error
        }

        assertEquals("Sem conexão com a internet.", capturedError?.message)
        coVerify(exactly = 0) { service.getExchangeListings(any(), any(), any()) }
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

    private class FakeNetworkMonitor : NetworkMonitor {
        val online = MutableStateFlow(true)
        override val isOnline = online.asStateFlow()
        override fun isOnlineNow(): Boolean = online.value
    }
}
