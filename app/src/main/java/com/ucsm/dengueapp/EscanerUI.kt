package com.ucsm.dengueapp

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ucsm.dengueapp.ui.theme.AlertaRoja
import com.ucsm.dengueapp.ui.theme.LocalModoOscuro

/*
 * Piezas visuales de la pantalla "Identificar mosquito".
 *
 * El marco de la foto siempre tiene el mismo tamaño (proporción 4:3 y ancho máximo), sin importar
 * si la imagen es pequeña o enorme: la foto se ve completa dentro del marco y el espacio sobrante
 * se rellena con una versión oscurecida de la misma foto.
 */

private val FondoMarco = Color(0xFF0B2347)

@Composable
private fun InsigniaEstado(
    texto: String,
    fondo: Color,
    modifier: Modifier = Modifier,
    cargando: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        }
        Text(
            texto,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Marco de la foto: vacío con una guía antes de elegir imagen; con la foto y una insignia después. */
@Composable
fun MarcoFoto(bitmap: Bitmap?, analizando: Boolean, resultado: Prediccion?) {
    val c = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(24.dp)

    val seguro = resultado != null && resultado.confianza >= UMBRAL
    val colorBorde: Color? = when {
        resultado == null -> null
        esAlertaAedes(resultado) -> AlertaRoja
        esLarva(resultado) -> Color(0xFFD98A00)
        seguro && resultado.etiqueta == "OtroMosquito" -> Color(0xFFD98A00)
        else -> null
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (bitmap == null) {
            val colorLinea = c.primary.copy(alpha = 0.55f)
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(forma)
                    .background(c.primary.copy(alpha = 0.06f))
                    .drawBehind {
                        drawRoundRect(
                            color = colorLinea,
                            cornerRadius = CornerRadius(24.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 16f))
                            )
                        )
                    }
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(c.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = c.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    "Aquí aparecerá tu foto",
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onBackground
                )
                Text(
                    "Toma una foto del mosquito o elige una de tu galería",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val imagen = remember(bitmap) { bitmap.asImageBitmap() }
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .shadow(8.dp, forma)
                    .clip(forma)
                    .background(FondoMarco)
                    .then(if (colorBorde != null) Modifier.border(4.dp, colorBorde, forma) else Modifier)
            ) {
                // Fondo: la misma foto ampliada y oscurecida, para que no queden barras vacías
                Image(
                    bitmap = imagen,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.30f)
                )
                // Frente: la foto completa
                Image(
                    bitmap = imagen,
                    contentDescription = "Foto analizada",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .ampliableContenido("Foto analizada", activo = !analizando) {
                            Image(
                                bitmap = imagen,
                                contentDescription = "Foto analizada",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                )
                if (analizando) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x66000000))
                    )
                    InsigniaEstado(
                        "Analizando…",
                        Color(0xFF1565C0),
                        Modifier
                            .align(Alignment.Center),
                        cargando = true
                    )
                } else if (resultado != null) {
                    val (texto, fondo) = when {
                        esAlertaAedes(resultado) -> "Probable Aedes" to AlertaRoja
                        esLarva(resultado) -> "Larvas detectadas" to Color(0xFFB26A00)
                        seguro && resultado.etiqueta == "OtroMosquito" -> "Otro mosquito" to Color(0xFFB26A00)
                        seguro && resultado.etiqueta == "Otro" -> "No es un mosquito" to Color(0xFF5B6B7F)
                        else -> "Sin resultado claro" to Color(0xFF5B6B7F)
                    }
                    InsigniaEstado(
                        texto,
                        fondo,
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OpcionFoto(
    titulo: String,
    detalle: String,
    icono: ImageVector,
    destacada: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val oscuro = LocalModoOscuro.current
    val forma = RoundedCornerShape(22.dp)
    val colorTexto = if (destacada) Color.White else c.primary
    val colorDetalle = if (destacada) Color.White.copy(alpha = 0.88f) else c.onSurfaceVariant

    val base = modifier
        .height(112.dp)
        .alpha(if (habilitado) 1f else 0.5f)
        .clip(forma)
    val fondo = if (destacada) {
        base.background(degradadoAzul(oscuro)).burbujas()
    } else {
        base
            .background(c.surface)
            .border(2.dp, c.primary.copy(alpha = 0.45f), forma)
    }

    Column(
        modifier = fondo
            .clickable(enabled = habilitado, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icono, contentDescription = null, tint = colorTexto, modifier = Modifier.size(32.dp))
        Text(
            titulo,
            modifier = Modifier.padding(top = 6.dp),
            color = colorTexto,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(detalle, color = colorDetalle, style = MaterialTheme.typography.bodySmall)
    }
}

/** Dos botones grandes: tomar una foto o elegirla de la galería. */
@Composable
fun OpcionesFoto(habilitado: Boolean, onTomar: () -> Unit, onGaleria: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OpcionFoto(
            "Tomar foto", "Con la cámara", Icons.Filled.CameraAlt,
            destacada = true, habilitado = habilitado, onClick = onTomar,
            modifier = Modifier.weight(1f)
        )
        OpcionFoto(
            "Galería", "Elegir una foto", Icons.Filled.PhotoLibrary,
            destacada = false, habilitado = habilitado, onClick = onGaleria,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Consejo(icono: ImageVector, titulo: String, detalle: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(c.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = c.primary)
        }
        Text(
            titulo,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = c.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            detalle,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** Recomendaciones para tomar una buena foto. */
@Composable
fun ConsejosFoto() {
    val c = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Para una mejor foto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Consejo(Icons.Filled.ZoomIn, "Acércate", "Que el mosquito se vea grande", Modifier.weight(1f))
                Consejo(Icons.Filled.WbSunny, "Buena luz", "Evita sombras y contraluz", Modifier.weight(1f))
                Consejo(Icons.Filled.Contrast, "Fondo claro", "Una pared o papel liso", Modifier.weight(1f))
            }
        }
    }
}
