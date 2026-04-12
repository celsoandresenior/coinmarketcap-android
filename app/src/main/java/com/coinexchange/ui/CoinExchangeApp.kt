package com.coinexchange.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.coinexchange.data.AppContainer
import com.coinexchange.ui.navigation.ExchangeDestination
import com.coinexchange.ui.screen.ExchangeDetailScreen
import com.coinexchange.ui.screen.ExchangeListScreen
import com.coinexchange.ui.viewmodel.ExchangeDetailViewModel
import com.coinexchange.ui.viewmodel.ExchangeListViewModel
import com.coinexchange.ui.viewmodel.ExchangeViewModelFactory

@Composable
fun CoinExchangeApp(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ExchangeDestination.ExchangeList.route,
    ) {
        composable(ExchangeDestination.ExchangeList.route) {
            val viewModel: ExchangeListViewModel = viewModel(
                factory = ExchangeViewModelFactory(
                    repository = appContainer.exchangeRepository,
                    networkMonitor = appContainer.networkMonitor,
                ),
            )
            ExchangeListScreen(
                uiState = viewModel.uiState,
                onRetry = viewModel::loadExchanges,
                onLoadMore = viewModel::loadNextPage,
                onExchangeClick = { exchangeId ->
                    navController.navigate(ExchangeDestination.ExchangeDetail.createRoute(exchangeId))
                },
            )
        }

        composable(
            route = ExchangeDestination.ExchangeDetail.route,
            arguments = listOf(
                navArgument(ExchangeDestination.ExchangeDetail.ARG_EXCHANGE_ID) {
                    type = NavType.IntType
                },
            ),
        ) {
            val exchangeId = checkNotNull(
                it.arguments?.getInt(ExchangeDestination.ExchangeDetail.ARG_EXCHANGE_ID),
            )
            val viewModel: ExchangeDetailViewModel = viewModel(
                factory = ExchangeViewModelFactory(
                    repository = appContainer.exchangeRepository,
                    exchangeId = exchangeId,
                ),
            )
            ExchangeDetailScreen(
                uiState = viewModel.uiState,
                onRetry = viewModel::loadExchangeDetail,
                onBack = navController::popBackStack,
            )
        }
    }
}
