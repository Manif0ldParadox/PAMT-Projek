package com.charichain.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.charichain.app.ui.home.HomeScreen
import com.charichain.app.ui.screens.*

object Routes {
    const val Splash = "splash"
    const val Login = "login"
    const val Register = "register"
    const val Home = "home"
    const val Profile = "profile"

    const val CampaignDetail = "campaign/{id}"
    const val Donate = "donate/{id}"

    const val CampaignForm = "campaign_form?edit={edit}&id={id}"
    const val MyDonations = "my_donations"
}

@Composable
fun AppNavHost(nav: NavHostController) {
    NavHost(navController = nav, startDestination = Routes.Splash) {

        composable(Routes.Splash)   { SplashScreen(nav) }
        composable(Routes.Login)    { LoginScreen(nav) }
        composable(Routes.Register) { RegisterScreen(nav) }
        composable(Routes.Home)     { HomeScreen(nav) }
        composable(Routes.Profile)  { ProfileScreen(nav) }

        composable(
            Routes.CampaignDetail,
            arguments = listOf(navArgument("id"){ type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("id") ?: 0
            CampaignDetailScreen(nav, id.toString())
        }

        composable(
            Routes.Donate,
            arguments = listOf(navArgument("id"){ type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("id") ?: 0
            DonateScreen(nav, id.toString())
        }

        composable(
            Routes.CampaignForm,
            arguments = listOf(
                navArgument("edit"){ defaultValue = false; type = NavType.BoolType },
                navArgument("id"){ defaultValue = -1; type = NavType.IntType }
            )
        ) { back ->
            val isEdit = back.arguments?.getBoolean("edit") ?: false
            val id = back.arguments?.getInt("id")?.takeIf { it > 0 }
            CampaignFormScreen(nav, isEdit = isEdit, editingId = id)
        }

        composable(Routes.MyDonations) { MyDonationsScreen(nav) }
    }
}
