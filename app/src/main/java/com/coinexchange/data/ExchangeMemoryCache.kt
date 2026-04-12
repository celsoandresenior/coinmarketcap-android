package com.coinexchange.data

import com.coinexchange.model.Exchange
import com.coinexchange.model.ExchangeDetail

class ExchangeMemoryCache {
    private val exchangePages = mutableMapOf<Int, List<Exchange>>()
    private val exchangeDetails = mutableMapOf<Int, ExchangeDetail>()

    fun getExchangePage(page: Int): List<Exchange>? = exchangePages[page]

    fun putExchangePage(page: Int, exchanges: List<Exchange>) {
        exchangePages[page] = exchanges
    }

    fun getExchangeDetail(exchangeId: Int): ExchangeDetail? = exchangeDetails[exchangeId]

    fun putExchangeDetail(exchangeId: Int, detail: ExchangeDetail) {
        exchangeDetails[exchangeId] = detail
    }

    fun clearExchangePages() {
        exchangePages.clear()
    }
}
