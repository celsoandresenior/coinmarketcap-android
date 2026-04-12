package com.coinexchange.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.coinexchange.R

@Composable
fun AsyncExchangeLogo(
    logoUrl: String,
    fallbackText: String,
    modifier: Modifier = Modifier,
) {
    val normalizedLogoUrl = logoUrl.takeIf { it.isNotBlank() }
    val painter = rememberAsyncImagePainter(model = normalizedLogoUrl)

    Box(modifier = modifier.size(56.dp)) {
        when {
            normalizedLogoUrl == null || painter.state is AsyncImagePainter.State.Error -> {
                LogoFallback(fallbackText = fallbackText)
            }

            painter.state is AsyncImagePainter.State.Success -> {
                Image(
                    painter = painter,
                    contentDescription = stringResource(R.string.exchange_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                )
            }

            else -> {
                SkeletonBlock(modifier = Modifier.size(56.dp))
            }
        }
    }
}

@Composable
private fun LogoFallback(fallbackText: String) {
    Surface(
        tonalElevation = 4.dp,
        shape = CircleShape,
        modifier = Modifier.size(56.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = fallbackText.take(2).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}
