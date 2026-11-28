package com.ucsm.dengueapp

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.ucsm.dengueapp.ui.theme.AlertaRoja
import kotlinx.coroutines.delay

/*
 * Reproductor de YouTube dentro de la app.
 *
 * Los modos de "video embebido" (iframe) se veían negros en el celular de pruebas, aunque el
 * reproductor avisaba que estaba listo. Lo que sí funciona es abrir la página de YouTube para
 * celulares (m.youtube.com) dentro de un WebView, así que se usa ese modo.
 *
 * Si la página no carga (sin internet, por ejemplo), en vez de un recuadro negro se muestra la
 * miniatura del video con un botón para abrirlo en YouTube.
 */

private enum class EstadoReproductor { CARGANDO, LISTO, FALLO }

private fun Context.actividad(): Activity? {
    var c = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/** Maneja la pantalla completa del reproductor (botón de ampliar de YouTube). */
private class ClientePantallaCompleta(private val contexto: Context) : WebChromeClient() {
    private var vista: View? = null
    private var aviso: CustomViewCallback? = null

    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
        val decor = contexto.actividad()?.window?.decorView as? FrameLayout
        if (decor == null) {
            callback.onCustomViewHidden()
            return
        }
        vista = view
        aviso = callback
        decor.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    override fun onHideCustomView() {
        val v = vista ?: return
        (v.parent as? ViewGroup)?.removeView(v)
        vista = null
        aviso?.onCustomViewHidden()
        aviso = null
    }
}

private fun abrirEnYouTube(context: Context, youtubeId: String) {
    context.startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$youtubeId"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

@Composable
fun ReproductorYouTube(youtubeId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var estado by remember(youtubeId) { mutableStateOf(EstadoReproductor.CARGANDO) }

    // Si la página no carga en 15 segundos, se muestra la miniatura con el botón de YouTube.
    LaunchedEffect(youtubeId) {
        delay(15_000)
        if (estado == EstadoReproductor.CARGANDO) estado = EstadoReproductor.FALLO
    }

    Box(modifier = modifier.background(Color.Black)) {
        if (estado != EstadoReproductor.FALLO) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val principal = Handler(Looper.getMainLooper())
                    val cliente = ClientePantallaCompleta(ctx)
                    WebView(ctx).apply {
                        tag = cliente
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webChromeClient = cliente
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView, url: String) {
                                principal.post {
                                    if (estado == EstadoReproductor.CARGANDO) estado = EstadoReproductor.LISTO
                                }
                            }

                            override fun onReceivedError(
                                view: WebView,
                                request: WebResourceRequest,
                                error: WebResourceError
                            ) {
                                if (request.isForMainFrame) {
                                    principal.post { estado = EstadoReproductor.FALLO }
                                }
                            }
                        }
                        loadUrl("https://m.youtube.com/watch?v=$youtubeId")
                    }
                },
                onRelease = {
                    (it.tag as? WebChromeClient)?.onHideCustomView()
                    it.destroy()
                }
            )
        }

        if (estado == EstadoReproductor.CARGANDO) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp),
                color = Color.White
            )
        }

        if (estado == EstadoReproductor.FALLO) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { abrirEnYouTube(context, youtubeId) }
            ) {
                AsyncImage(
                    model = "https://img.youtube.com/vi/$youtubeId/hqdefault.jpg",
                    contentDescription = "Miniatura del video",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(Color(0x99000000)))
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AlertaRoja),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        "Toca para ver el video en YouTube",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaVideo(video: Video, onVolver: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(video.id) { UsageLog.registrarVideo(context, video.id) }
    Pagina(video.titulo, onVolver) {
        ReproductorYouTube(
            video.youtubeId,
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        OutlinedButton(
            onClick = { abrirEnYouTube(context, video.youtubeId) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("¿No se ve el video? Abrir en YouTube") }
        Text("Fuente: ${video.fuente}", style = MaterialTheme.typography.bodySmall)
    }
}
