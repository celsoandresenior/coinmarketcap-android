package com.coinexchange.ui.screen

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.coinexchange.R
import com.coinexchange.model.ExchangeAsset
import com.coinexchange.model.ExchangeDetail
import com.coinexchange.ui.UiState
import com.coinexchange.ui.components.AsyncExchangeLogo
import com.coinexchange.ui.components.ErrorView
import com.coinexchange.ui.components.SkeletonBlock
import com.coinexchange.ui.format.asReadableDate
import com.coinexchange.ui.format.asUsd
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeDetailScreen(
    uiState: StateFlow<UiState<ExchangeDetail>>,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val state by uiState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Exchange details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (state) {
            UiState.Loading -> ExchangeDetailSkeleton(innerPadding = innerPadding)
            is UiState.Error -> ErrorView(message = (state as UiState.Error).message, onRetry = onRetry)
            is UiState.Success -> ExchangeDetailContent(
                exchange = (state as UiState.Success<ExchangeDetail>).data,
                innerPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun ExchangeDetailSkeleton(innerPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        SkeletonBlock(modifier = Modifier.size(56.dp))
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            SkeletonBlock(
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(26.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SkeletonBlock(
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(18.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(18.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                    )
                }
            }
        }

        item {
            SkeletonBlock(
                modifier = Modifier
                    .width(100.dp)
                    .height(28.dp),
            )
        }

        items(6) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        SkeletonBlock(
                            modifier = Modifier
                                .width(150.dp)
                                .height(20.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SkeletonBlock(
                            modifier = Modifier
                                .width(64.dp)
                                .height(16.dp),
                        )
                    }
                    SkeletonBlock(
                        modifier = Modifier
                            .width(92.dp)
                            .height(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExchangeDetailContent(
    exchange: ExchangeDetail,
    innerPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        AsyncExchangeLogo(
                            logoUrl = exchange.logoUrl,
                            fallbackText = exchange.name,
                        )
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(
                                text = exchange.name,
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = "Launched: ${exchange.dateLaunched.asReadableDate()}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "24h volume: ${exchange.spotVolumeUsd.asUsd()}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "Weekly visits: ${exchange.weeklyVisits}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (exchange.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = exchange.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Assets",
                style = MaterialTheme.typography.titleLarge,
            )
        }

        itemsIndexed(
            items = exchange.assets,
            key = { index, asset -> "${asset.symbol}-${asset.name.orEmpty()}-$index" },
        ) { _, asset ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = asset.name.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = asset.symbol,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Text(
                        text = asset.priceUsd.asUsd(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}
