package com.example.seruido.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.seruido.ui.theme.SeruidoColores

/** Renderiza directamente flujo_xhtml.xhtml (XHTML-MP) con el motor web moderno. */
@Composable
fun XhtmlWebScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "XHTML-MP en WebView",
            color = SeruidoColores.Blanco,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Archivo: file:///android_asset/flujo_xhtml.xhtml",
            color = SeruidoColores.Gris,
            fontSize = 12.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            factory = { contexto ->
                WebView(contexto).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = false
                    setBackgroundColor(android.graphics.Color.WHITE)
                    loadUrl("file:///android_asset/flujo_xhtml.xhtml")
                }
            },
            onRelease = { it.destroy() }
        )
    }
}
