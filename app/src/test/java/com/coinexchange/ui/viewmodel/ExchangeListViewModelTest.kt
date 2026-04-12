package com.coinexchange.ui.viewmodel

import app.cash.turbine.test
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.data.connectivity.NetworkMonitor
import com.coinexchange.model.Exchange
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeListViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<ExchangeRepository>()
    private lateinit var networkMonitor: FakeNetworkMonitor

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        networkMonitor = FakeNetworkMonitor()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadExchanges emits success state`() = runTest {
        val exchanges = listOf(
            Exchange(
                id = 1,
                name = "Binance",
                slug = "binance",
                spot_volume_usd = 100.0,
                date_launched = "2017-07-14T00:00:00.000Z",
            ),
        )
        coEvery { repository.getExchanges(page = 1, pageSize = 20, forceRefresh = true) } returns exchanges

        val viewModel = ExchangeListViewModel(
            repository = repository,
            networkMonitor = networkMonitor,
        )
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(exchanges, state.exchanges)
            assertEquals(false, state.isInitialLoading)
            assertEquals(null, state.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadExchanges emits error state on failure`() = runTest {
        coEvery {
            repository.getExchanges(page = 1, pageSize = 20, forceRefresh = true)
        } throws IllegalStateException("Boom")

        val viewModel = ExchangeListViewModel(
            repository = repository,
            networkMonitor = networkMonitor,
        )
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(false, state.isInitialLoading)
            assertEquals("Boom", state.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadNextPage appends exchanges`() = runTest {
        val firstPage = (1..20).map(::exchange)
        val secondPage = listOf(exchange(21))
        coEvery {
            repository.getExchanges(page = 1, pageSize = 20, forceRefresh = true)
        } returns firstPage
        coEvery {
            repository.getExchanges(page = 2, pageSize = 20, forceRefresh = false)
        } returns secondPage

        val viewModel = ExchangeListViewModel(
            repository = repository,
            networkMonitor = networkMonitor,
        )
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(firstPage + secondPage, state.exchanges)
            assertEquals(false, state.isLoadingMore)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `network monitor updates offline flag`() = runTest {
        coEvery {
            repository.getExchanges(page = 1, pageSize = 20, forceRefresh = true)
        } returns emptyList()

        val viewModel = ExchangeListViewModel(
            repository = repository,
            networkMonitor = networkMonitor,
        )
        advanceUntilIdle()
        networkMonitor.online.value = false
        advanceUntilIdle()

        viewModel.uiState.test {
            assertEquals(true, awaitItem().isOffline)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun exchange(id: Int) = Exchange(
        id = id,
        name = "Exchange $id",
        slug = "exchange-$id",
        spot_volume_usd = 100.0,
        date_launched = "2017-07-14T00:00:00.000Z",
    )

    private class FakeNetworkMonitor : NetworkMonitor {
        val online = MutableStateFlow(true)
        override val isOnline = online.asStateFlow()
        override fun isOnlineNow(): Boolean = online.value
    }
}
