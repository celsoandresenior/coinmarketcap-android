package com.coinexchange.ui.viewmodel

import app.cash.turbine.test
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.model.Exchange
import com.coinexchange.ui.UiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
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
        coEvery { repository.getExchanges() } returns exchanges

        val viewModel = ExchangeListViewModel(repository)
        advanceUntilIdle()

        viewModel.uiState.test {
            assertEquals(UiState.Success(exchanges), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadExchanges emits error state on failure`() = runTest {
        coEvery { repository.getExchanges() } throws IllegalStateException("Boom")

        val viewModel = ExchangeListViewModel(repository)
        advanceUntilIdle()

        viewModel.uiState.test {
            assertEquals(UiState.Error("Boom"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
