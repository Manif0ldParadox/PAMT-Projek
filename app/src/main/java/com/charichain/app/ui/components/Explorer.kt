package com.charichain.app.ui.components

import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun ExplorerButton(chainTxHash: String, chainNetwork: String? = "polygon-amoy") {
    val ctx = LocalContext.current
    val base = when (chainNetwork) {
        "polygon-amoy" -> "https://amoy.polygonscan.com/tx/"
        else -> "https://amoy.polygonscan.com/tx/"
    }
    TextButton(onClick = {
        CustomTabsIntent.Builder().build().launchUrl(ctx, Uri.parse(base + chainTxHash))
    }) { Text("Lihat di Explorer") }
}
