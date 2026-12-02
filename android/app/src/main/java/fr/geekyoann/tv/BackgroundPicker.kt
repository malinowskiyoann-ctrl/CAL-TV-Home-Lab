package fr.geekyoann.tv

// Écran « Sélection » du carrousel : grille de vignettes, OK coche / décoche une image.
// Les vignettes (≈ 240 px) sont décodées en arrière-plan, au fil de l'eau, et seulement tant que l'écran est ouvert.

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun decodeThumb(context: Context, ref: BgRef): ImageBitmap? = runCatching {
    val bytes = when (ref) {
        is BgRef.Asset -> context.assets.open(ref.path).use { it.readBytes() }
        is BgRef.Disk -> ref.file.readBytes()
        BgRef.CalDefault -> context.resources.openRawResource(R.drawable.wallpaper_cal).use { it.readBytes() }
    }
    val b = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, b)
    var s = 1
    while (b.outWidth / (s * 2) >= 240) s *= 2
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
        inSampleSize = s; inPreferredConfig = Bitmap.Config.RGB_565
    })?.asImageBitmap()
}.getOrNull()

@Composable
fun BackgroundPicker(
    images: List<BgRef>,
    excluded: Set<String>,
    onToggle: (String) -> Unit,
    onAll: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val accent = LocalAccent.current
    val thumbs = remember { mutableStateMapOf<String, ImageBitmap?>() }
    LaunchedEffect(images) {
        for (ref in images) if (ref.key !in thumbs) thumbs[ref.key] = withContext(Dispatchers.IO) { decodeThumb(context, ref) }
    }
    val kept = images.count { it.key !in excluded }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Cal.Bg.copy(alpha = 0.96f)) }
                .padding(horizontal = 48.dp, vertical = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HudTitle("Sélection des fonds", Modifier.weight(1f))
                Text("$kept / ${images.size} retenues", color = Cal.TextDim, fontSize = 15.sp)
                Spacer(Modifier.width(16.dp))
                PickerButton("Tout") { onAll(true) }
                Spacer(Modifier.width(8.dp))
                PickerButton("Aucune") { onAll(false) }
                Spacer(Modifier.width(8.dp))
                PickerButton("Terminé") { onDismiss() }
            }
            Text("OK sur une image pour l’ajouter ou la retirer du carrousel. Si aucune n’est retenue, toutes tournent.",
                color = Cal.TextDim, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(images, key = { it.key }) { ref ->
                    val on = ref.key !in excluded
                    val shape = RoundedCornerShape(10.dp)
                    Surface(
                        onClick = { onToggle(ref.key) },
                        modifier = Modifier.height(96.dp),
                        shape = ClickableSurfaceDefaults.shape(shape),
                        colors = ClickableSurfaceDefaults.colors(containerColor = Cal.Surface, focusedContainerColor = Cal.SurfaceHi),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(BorderStroke(if (on) 2.dp else 1.dp, if (on) accent else Cal.Line), shape = shape),
                            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = shape),
                        ),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            thumbs[ref.key]?.let {
                                Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                                    alpha = if (on) 1f else 0.30f)
                            }
                            // Pastille cochée / vide (petite surface)
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(6.dp).size(22.dp).drawBehind {
                                    drawCircle(if (on) accent else Cal.Bg.copy(alpha = 0.8f))
                                    drawCircle(Color.White.copy(alpha = 0.8f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                                    if (on) {
                                        val w = size.width
                                        drawLine(Cal.Bg, Offset(w * 0.27f, w * 0.52f), Offset(w * 0.45f, w * 0.70f), strokeWidth = 3f)
                                        drawLine(Cal.Bg, Offset(w * 0.45f, w * 0.70f), Offset(w * 0.75f, w * 0.33f), strokeWidth = 3f)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerButton(label: String, onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(50)
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Cal.SurfaceHi),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Cal.Line), shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, accent), shape = shape),
        ),
    ) {
        Text(label, color = Cal.Text, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
    }
}
