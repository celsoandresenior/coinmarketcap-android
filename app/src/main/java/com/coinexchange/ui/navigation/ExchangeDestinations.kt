package com.coinexchange.ui.navigation

sealed interface ExchangeDestination {
    val route: String

    data object ExchangeList : ExchangeDestination {
        override val route: String = "exchange_list"
    }

    data object ExchangeDetail : ExchangeDestination {
        const val ARG_EXCHANGE_ID = "exchangeId"
        override val route: String = "exchange_detail/{$ARG_EXCHANGE_ID}"

        fun createRoute(exchangeId: Int): String = "exchange_detail/$exchangeId"
    }
}

