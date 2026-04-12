package com.coinexchange.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coinexchange.model.Exchange
import com.coinexchange.ui.components.ErrorView
import com.coinexchange.ui.components.AsyncExchangeLogo
import com.coinexchange.ui.components.SkeletonBlock
import com.coinexchange.ui.format.asReadableDate
import com.coinexchange.ui.format.asUsd
import com.coinexchange.ui.viewmodel.ExchangeListUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ExchangeListScreen(
    uiState: StateFlow<ExchangeListUiState>,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onExchangeClick: (Int) -> Unit,
) {
    val state by uiState.collectAsState()
    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(
                    text = "CoinMarketCap Exchanges",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Top exchanges by 24h spot volume",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
    ) { innerPadding ->
        when {
            state.isInitialLoading -> ExchangeListSkeleton(innerPadding = innerPadding)
            state.errorMessage != null && state.exchanges.isEmpty() -> ErrorView(
                message = state.errorMessage.orEmpty(),
                onRetry = onRetry,
            )
            else -> ExchangeListContent(
                state = state,
                innerPadding = innerPadding,
                onRetry = onRetry,
                onLoadMore = onLoadMore,
                onExchangeClick = onExchangeClick,
            )
        }
    }
}

@Composable
private fun ExchangeListContent(
    state: ExchangeListUiState,
    innerPadding: PaddingValues,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onExchangeClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.isOffline) {
            item(key = "offline-banner") {
                OfflineBanner()
            }
        }

        state.errorMessage?.takeIf { state.exchanges.isNotEmpty() }?.let { message ->
            item(key = "inline-error") {
                InlineError(message = message, onRetry = onRetry)
            }
        }

        items(state.exchanges, key = Exchange::id) { exchange ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExchangeClick(exchange.id) },
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    AsyncExchangeLogo(
                        logoUrl = exchange.detail?.logoUrl.orEmpty(),
                        fallbackText = exchange.name,
                    )
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text(
                            text = exchange.name,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Volume: ${(exchange.detail?.spotVolumeUsd ?: exchange.spot_volume_usd ?: 0.0).asUsd()}",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "Launched: ${(exchange.detail?.dateLaunched ?: exchange.date_launched ?: "N/A").asReadableDate()}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Slug: ${exchange.slug}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

        item(key = "pagination-footer") {
            PaginationFooter(
                isLoading = state.isLoadingMore,
                canLoadMore = state.canLoadMore,
                onLoadMore = onLoadMore,
            )
        }
    }
}

@Composable
private fun OfflineBanner() {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Sem conexão. Mostrando dados salvos quando disponíveis.",
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun InlineError(
    message: String,
    onRetry: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onRetry) {
                Text(text = "Tentar novamente")
            }
        }
    }
}

@Composable
private fun PaginationFooter(
    isLoading: Boolean,
    canLoadMore: Boolean,
    onLoadMore: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isLoading -> CircularProgressIndicator()
            canLoadMore -> Button(onClick = onLoadMore) {
                Text(text = "Carregar mais exchanges")
            }
            else -> Text(
                text = "Você chegou ao fim da lista carregada.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ExchangeListSkeleton(innerPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(8) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp)) {
                    SkeletonBlock(modifier = Modifier.size(56.dp))
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        SkeletonBlock(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(24.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SkeletonBlock(
                            modifier = Modifier
                                .width(180.dp)
                                .height(18.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SkeletonBlock(
                            modifier = Modifier
                                .width(140.dp)
                                .height(16.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SkeletonBlock(
                            modifier = Modifier
                                .width(120.dp)
                                .height(16.dp),
                        )
                    }
                }
            }
        }
    }
}
