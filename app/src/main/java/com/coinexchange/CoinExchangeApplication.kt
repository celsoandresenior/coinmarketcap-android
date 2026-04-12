package com.coinexchange

import android.app.Application
import com.coinexchange.data.AppContainer

class CoinExchangeApplication : Application() {
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
