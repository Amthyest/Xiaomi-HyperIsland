package com.aakash.Xiaomihyperisland.ui.components

import android.graphics.ImageDecoder
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import com.aakash.Xiaomihyperisland.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object HyperCoverBitmapCache {
    @Volatile
    var bitmap: ImageBitmap? = null
}

@Composable
fun HyperCoverImage(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current

    val coverBitmap by produceState<ImageBitmap?>(
        initialValue = HyperCoverBitmapCache.bitmap,
        key1 = isPreview
    ) {
        if (!isPreview && value == null) {
            val decoded = withContext(Dispatchers.IO) {
                try {
                    val source = ImageDecoder.createSource(context.assets, "cover_wallpaper.heic")
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }.asImageBitmap()
                } catch (_: Throwable) {
                    null
                }
            }
            if (decoded != null) {
                HyperCoverBitmapCache.bitmap = decoded
                value = decoded
            }
        }
    }

    val loaded = coverBitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_hyper_hero_banner),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
