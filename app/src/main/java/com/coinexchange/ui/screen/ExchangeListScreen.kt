package com.coinexchange.ui.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coinexchange.model.Exchange
import com.coinexchange.ui.UiState
import com.coinexchange.ui.components.AsyncExchangeLogo
import com.coinexchange.ui.components.ErrorView
import com.coinexchange.ui.components.SkeletonBlock
import com.coinexchange.ui.format.asReadableDate
import com.coinexchange.ui.format.asUsd
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ExchangeListScreen(
    uiState: StateFlow<UiState<List<Exchange>>>,
    onRetry: () -> Unit,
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
        when (state) {
            UiState.Loading -> ExchangeListSkeleton(innerPadding = innerPadding)
            is UiState.Error -> ErrorView(message = (state as UiState.Error).message, onRetry = onRetry)
            is UiState.Success -> ExchangeListContent(
                exchanges = (state as UiState.Success<List<Exchange>>).data,
                innerPadding = innerPadding,
                onExchangeClick = onExchangeClick,
            )
        }
    }
}

@Composable
private fun ExchangeListContent(
    exchanges: List<Exchange>,
    innerPadding: PaddingValues,
    onExchangeClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(exchanges, key = Exchange::id) { exchange ->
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
