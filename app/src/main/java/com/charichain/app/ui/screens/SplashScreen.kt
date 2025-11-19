package com.charichain.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.navigation.Routes
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(nav: NavHostController, context: Context = LocalContext.current) {
    val store = remember { TokenDataStore(context) }

    LaunchedEffect(Unit) {
        val token = store.token.first()
        if (!token.isNullOrBlank()) {
            nav.navigate(Routes.Home) { popUpTo(Routes.Splash) { inclusive = true } }
        } else {
            nav.navigate(Routes.Login) { popUpTo(Routes.Splash) { inclusive = true } }
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
