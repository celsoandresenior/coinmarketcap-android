package com.coinexchange.ui.viewmodel

import app.cash.turbine.test
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.model.ExchangeDetail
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
class ExchangeDetailViewModelTest {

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
    fun `loadExchangeDetail emits success state`() = runTest {
        val detail = ExchangeDetail(
            id = 1,
            name = "Binance",
            description = "Largest exchange",
            logoUrl = "https://logo",
            dateLaunched = "2017-07-14T00:00:00.000Z",
            weeklyVisits = 300,
            spotVolumeUsd = 1000.0,
            assets = emptyList(),
        )
        coEvery { repository.getExchangeDetail(1) } returns detail

        val viewModel = ExchangeDetailViewModel(
            repository = repository,
            exchangeId = 1,
        )
        advanceUntilIdle()

        viewModel.uiState.test {
            assertEquals(UiState.Success(detail), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadExchangeDetail emits error state on failure`() = runTest {
        coEvery { repository.getExchangeDetail(1) } throws IllegalArgumentException("Not found")

        val viewModel = ExchangeDetailViewModel(
            repository = repository,
            exchangeId = 1,
        )
        advanceUntilIdle()

        viewModel.uiState.test {
            assertEquals(UiState.Error("Not found"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
