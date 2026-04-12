package com.coinexchange.ui.viewmodel

import com.coinexchange.model.Exchange

data class ExchangeListUiState(
    val exchanges: List<Exchange> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val canLoadMore: Boolean = true,
    val errorMessage: String? = null,
)
