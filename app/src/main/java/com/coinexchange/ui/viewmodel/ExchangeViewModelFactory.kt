package com.coinexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.data.connectivity.NetworkMonitor

class ExchangeViewModelFactory(
    private val repository: ExchangeRepository,
    private val networkMonitor: NetworkMonitor? = null,
    private val exchangeId: Int? = null,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ExchangeListViewModel::class.java) ->
                ExchangeListViewModel(
                    repository = repository,
                    networkMonitor = checkNotNull(networkMonitor) { "networkMonitor is required." },
                ) as T

            modelClass.isAssignableFrom(ExchangeDetailViewModel::class.java) ->
                ExchangeDetailViewModel(
                    repository = repository,
                    exchangeId = checkNotNull(exchangeId) { "exchangeId is required." },
                ) as T

            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
