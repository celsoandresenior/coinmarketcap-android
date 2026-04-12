package com.coinexchange.model

data class Exchange(
    val id: Int,
    val name: String,
    val slug: String,
    val detail: ExchangeDetail? = null,
    val date_launched: String? = "N/A",
    val spot_volume_usd: Double? = 0.0,
)
