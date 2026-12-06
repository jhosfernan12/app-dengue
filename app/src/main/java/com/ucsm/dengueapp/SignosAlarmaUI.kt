package com.ucsm.dengueapp

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ucsm.dengueapp.ui.theme.AlertaRoja

/** Tarjeta destacada: cuándo empiezan los signos de alarma (24 a 48 horas después de la fiebre). */
@Composable
fun TarjetaTiempoAlarma() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AlertaRoja)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                Icons.Filled.Schedule,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Atento después de la fiebre",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Los signos de alarma suelen empezar entre 24 y 48 horas después de que desaparece la fiebre. " +
                            "Que la fiebre se vaya no significa que ya estés recuperado.",
                    color = Color.White
                )
            }
        }
    }
}

private class SignoAlarma(
    @DrawableRes val imagen: Int,
    val titulo: String,
    val detalle: String
)

// Los 6 signos de alarma del dengue grave según el CDC. Cada imagen es un recorte de su infografía.
private val signosCdc = listOf(
    SignoAlarma(R.drawable.alarma_sangrado_nariz, "Sangrado por la nariz o las encías", "Sangre que sale sin golpe o que no para."),
    SignoAlarma(R.drawable.alarma_dolor_abdomen, "Dolor o sensibilidad en el abdomen", "Dolor de estómago que molesta al tocar."),
    SignoAlarma(R.drawable.alarma_vomitos, "Vómitos frecuentes", "3 veces o más en 24 horas."),
    SignoAlarma(R.drawable.alarma_vomito_sangre, "Vómitos con sangre", "Vómito rojo o como \"café molido\"."),
    SignoAlarma(R.drawable.alarma_sangre_heces, "Sangre en las heces", "Heces con sangre o muy oscuras."),
    SignoAlarma(R.drawable.alarma_cansancio, "Cansancio, inquietud o irritabilidad", "Muy decaído, intranquilo o irritable.")
)

/** Cuadrícula de 2 columnas con una tarjeta cuadrada por cada signo de alarma. */
@Composable
fun CuadriculaSignosAlarma() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Los 6 signos de alarma",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        signosCdc.chunked(2).forEachIndexed { fila, par ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                par.forEachIndexed { col, signo ->
                    TarjetaSigno(
                        numero = fila * 2 + col + 1,
                        signo = signo,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSigno(numero: Int, signo: SignoAlarma, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        border = BorderStroke(1.5.dp, AlertaRoja.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(signo.imagen),
                    contentDescription = "Dibujo del signo de alarma: ${signo.titulo}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(Color(0xFFF8E0BE))
                        .ampliable(signo.imagen, signo.titulo, "Dibujo recortado de la infografía del CDC (cdc.gov/dengue/es)")
                )
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(AlertaRoja),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        numero.toString(),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    signo.titulo,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    signo.detalle,
                    color = c.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/** Infografía completa del CDC, plegable (los dibujos ya se muestran arriba, uno por uno). */
@Composable
fun InfografiaSignosAlarma() {
    Desplegable(titulo = "Ver la infografía completa del CDC") {
        Image(
            painter = painterResource(R.drawable.signos_alarma_cdc),
            contentDescription = "Infografía del CDC con los signos de alarma del dengue grave: " +
                    "sangrado por la nariz o las encías, dolor o sensibilidad en el abdomen, " +
                    "vómitos al menos 3 veces en 24 horas, vómitos con sangre, sangre en las heces " +
                    "y sensación de cansancio, inquietud o irritabilidad.",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF8E0BE))
                .ampliable(R.drawable.signos_alarma_cdc, "Signos de alarma del dengue grave", "Infografía: CDC (cdc.gov/dengue/es)")
        )
        Text(
            "Infografía: CDC (cdc.gov/dengue/es)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
