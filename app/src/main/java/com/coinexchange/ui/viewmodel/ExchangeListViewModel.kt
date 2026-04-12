package com.coinexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.model.Exchange
import com.coinexchange.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExchangeListViewModel(
    private val repository: ExchangeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<List<Exchange>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Exchange>>> = _uiState.asStateFlow()

    init {
        loadExchanges()
    }

    fun loadExchanges() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            _uiState.value = runCatching {
                repository.getExchanges()
            }.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Unable to load exchanges.") },
            )
        }
    }
}
