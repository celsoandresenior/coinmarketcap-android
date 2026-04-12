package com.coinexchange.model

data class ExchangeDetail(
    val id: Int,
    val name: String,
    val description: String,
    val logoUrl: String,
    val dateLaunched: String,
    val weeklyVisits: Long,
    val spotVolumeUsd: Double,
    val assets: List<ExchangeAsset>,
)

