package com.coinexchange.data

import retrofit2.HttpException
import java.io.IOException

sealed class AppException(message: String) : RuntimeException(message) {
    data object NoInternet : AppException("Sem conexão com a internet.")
    data object RateLimited : AppException("Limite da API atingido. Tente novamente em instantes.")
    data object NotFound : AppException("Não encontramos esses dados na CoinMarketCap.")
    data class Remote(val code: Int) : AppException("A API retornou erro $code.")
    data object Unknown : AppException("Não foi possível carregar os dados agora.")
}

fun Throwable.toUserMessage(): String = when (this) {
    is AppException -> message ?: AppException.Unknown.message.orEmpty()
    is HttpException -> when (code()) {
        401, 403 -> "Chave da API inválida ou sem permissão."
        404 -> AppException.NotFound.message.orEmpty()
        429 -> AppException.RateLimited.message.orEmpty()
        in 500..599 -> "A CoinMarketCap está instável. Tente novamente em instantes."
        else -> AppException.Remote(code()).message.orEmpty()
    }
    is IOException -> "Falha de rede. Verifique sua conexão."
    else -> message ?: AppException.Unknown.message.orEmpty()
}
