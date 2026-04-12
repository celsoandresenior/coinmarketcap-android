package com.coinexchange

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.coinexchange.ui.CoinExchangeApp
import com.coinexchange.ui.theme.CoinExchangeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CoinExchange)
        super.onCreate(savedInstanceState)
        setContent {
            CoinExchangeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CoinExchangeApp(appContainer = (application as CoinExchangeApplication).container)
                }
            }
        }
    }
}
