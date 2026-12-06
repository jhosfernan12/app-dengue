package com.ucsm.dengueapp

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage

// Zoom de imágenes como en la galería del celular:
//  - Toca cualquier imagen con `.ampliable(...)` para verla a pantalla completa.
//  - Pellizca con dos dedos para acercar o alejar, arrastra para mover y toca dos veces para acercar o volver.

private const val ZOOM_MAX = 6f
private const val ZOOM_DOBLE_TOQUE = 2.5f

/**
 * Contenedor con zoom. Con un dedo y sin zoom NO consume el gesto, así un HorizontalPager
 * (como la galería) sigue pudiendo pasar de foto con el dedo.
 */
@Composable
fun ZoomBox(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }

    BoxWithConstraints(modifier = modifier) {
        val ancho = constraints.maxWidth.toFloat()
        val alto = constraints.maxHeight.toFloat()
        val centro = Offset(ancho / 2f, alto / 2f)

        fun limitar(o: Offset, s: Float): Offset {
            val mx = ancho * (s - 1f) / 2f
            val my = alto * (s - 1f) / 2f
            return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(ancho, alto) {
                    detectTapGestures(
                        onDoubleTap = { punto ->
                            if (escala > 1.01f) {
                                escala = 1f
                                desplazamiento = Offset.Zero
                            } else {
                                val nueva = ZOOM_DOBLE_TOQUE
                                val r = nueva / escala
                                desplazamiento = limitar((punto - centro) * (1f - r) + desplazamiento * r, nueva)
                                escala = nueva
                            }
                        }
                    )
                }
                .pointerInput(ancho, alto) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val evento = awaitPointerEvent()
                            val varios = evento.changes.count { it.pressed } > 1
                            if (varios || escala > 1.01f) {
                                val zoom = evento.calculateZoom()
                                val pan = evento.calculatePan()
                                val punto = evento.calculateCentroid(useCurrent = false)
                                val nueva = (escala * zoom).coerceIn(1f, ZOOM_MAX)
                                val r = nueva / escala
                                val o = if (punto.isSpecified) {
                                    (punto - centro) * (1f - r) + desplazamiento * r + pan
                                } else {
                                    desplazamiento + pan
                                }
                                escala = nueva
                                desplazamiento = if (nueva <= 1.01f) Offset.Zero else limitar(o, nueva)
                                evento.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } while (evento.changes.any { it.pressed })
                    }
                }
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                    translationX = desplazamiento.x
                    translationY = desplazamiento.y
                },
            contentAlignment = Alignment.Center
        ) {
            contenido()
        }
    }
}

/** Pantalla completa con la imagen, título opcional, crédito opcional y botón de cerrar. */
@Composable
fun VisorZoom(
    titulo: String,
    credito: String?,
    onCerrar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2071226))
                .systemBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Pellizca para ampliar · toca dos veces para acercar",
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(onClick = onCerrar) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White)
                }
            }
            ZoomBox(modifier = Modifier.weight(1f).fillMaxWidth()) { contenido() }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                if (titulo.isNotBlank()) {
                    Text(
                        titulo,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                if (!credito.isNullOrBlank()) {
                    Text(
                        credito,
                        color = Color.White.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/** Hace que cualquier elemento se pueda tocar para ver su imagen ampliada (contenido libre). */
@Composable
fun Modifier.ampliableContenido(
    titulo: String,
    credito: String? = null,
    activo: Boolean = true,
    contenido: @Composable () -> Unit
): Modifier {
    var abierto by rememberSaveable { mutableStateOf(false) }
    if (abierto && activo) {
        VisorZoom(titulo, credito, onCerrar = { abierto = false }, contenido = contenido)
    }
    return if (activo) this.clickable(onClickLabel = "Ampliar imagen") { abierto = true } else this
}

/** Imagen de `res/drawable` ampliable. Uso: `Modifier.ampliable(R.drawable.foto, "Título")`. */
@Composable
fun Modifier.ampliable(
    @DrawableRes recurso: Int,
    titulo: String,
    credito: String? = null,
    activo: Boolean = true
): Modifier = ampliableContenido(titulo, credito, activo) {
    Image(
        painter = painterResource(recurso),
        contentDescription = titulo,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
    )
}

/** Imagen de internet (Coil) ampliable. */
@Composable
fun Modifier.ampliableUrl(
    url: String,
    titulo: String,
    credito: String? = null,
    activo: Boolean = true
): Modifier = ampliableContenido(titulo, credito, activo) {
    AsyncImage(
        model = url,
        contentDescription = titulo,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
    )
}
