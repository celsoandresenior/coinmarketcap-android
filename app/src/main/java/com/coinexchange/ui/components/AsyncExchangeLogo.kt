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
    val painter = rememberAsyncImagePainter(model = logoUrl)

    if (painter.state is AsyncImagePainter.State.Success) {
        Image(
            painter = painter,
            contentDescription = stringResource(R.string.exchange_logo),
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(56.dp)
                .clip(CircleShape),
        )
    } else {
        Surface(
            tonalElevation = 4.dp,
            shape = CircleShape,
            modifier = modifier.size(56.dp),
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
}

