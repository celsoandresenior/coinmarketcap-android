package com.coinexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coinexchange.data.ExchangeRepository
import com.coinexchange.model.ExchangeDetail
import com.coinexchange.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExchangeDetailViewModel(
    private val repository: ExchangeRepository,
    private val exchangeId: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ExchangeDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<ExchangeDetail>> = _uiState.asStateFlow()

    init {
        loadExchangeDetail()
    }

    fun loadExchangeDetail() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            _uiState.value = runCatching {
                repository.getExchangeDetail(exchangeId)
            }.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Unable to load exchange detail.") },
            )
        }
    }
}
