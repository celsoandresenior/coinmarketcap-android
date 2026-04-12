package com.coinexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.data.connectivity.NetworkMonitor
import com.coinexchange.data.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExchangeListViewModel(
    private val repository: ExchangeRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExchangeListUiState())
    val uiState: StateFlow<ExchangeListUiState> = _uiState.asStateFlow()

    private var currentPage = ExchangeRepository.FIRST_PAGE

    init {
        observeConnectivity()
        loadExchanges()
    }

    fun loadExchanges() {
        currentPage = ExchangeRepository.FIRST_PAGE
        _uiState.update {
            it.copy(
                isInitialLoading = it.exchanges.isEmpty(),
                isRefreshing = it.exchanges.isNotEmpty(),
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            runCatching {
                repository.getExchanges(page = currentPage, forceRefresh = true)
            }.onSuccess { exchanges ->
                _uiState.update {
                    it.copy(
                        exchanges = exchanges,
                        isInitialLoading = false,
                        isRefreshing = false,
                        canLoadMore = exchanges.size >= ExchangeRepository.DEFAULT_PAGE_SIZE,
                        errorMessage = null,
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        isRefreshing = false,
                        errorMessage = error.toUserMessage(),
                    )
                }
            }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isInitialLoading || state.isLoadingMore || !state.canLoadMore) return

        val nextPage = currentPage + 1
        _uiState.update { it.copy(isLoadingMore = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching {
                repository.getExchanges(page = nextPage)
            }.onSuccess { exchanges ->
                currentPage = nextPage
                _uiState.update {
                    it.copy(
                        exchanges = it.exchanges + exchanges,
                        isLoadingMore = false,
                        canLoadMore = exchanges.size >= ExchangeRepository.DEFAULT_PAGE_SIZE,
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        errorMessage = error.toUserMessage(),
                    )
                }
            }
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { isOnline ->
                _uiState.update { it.copy(isOffline = !isOnline) }
            }
        }
    }
}
