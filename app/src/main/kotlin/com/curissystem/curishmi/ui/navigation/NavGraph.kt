package com.curissystem.curishmi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.curissystem.curishmi.ui.screen.*

object Routes {
    const val LANDING = "landing"
    const val DECON = "decon"
    const val JOB_REPORTS = "job_reports"
    const val SETTINGS = "settings"
    const val USER_ADMIN = "user_admin"
    const val AUDIT_LOG = "audit_log"
    const val SYSTEM = "system"
    const val SECRET = "secret"
    const val DISPLAY_FORMATS = "display_formats"
}

@Composable
fun CurisNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.LANDING) {
        composable(Routes.LANDING) {
            LandingScreen(navController = navController)
        }
        composable(Routes.DECON) {
            DeconScreen(navController = navController)
        }
        composable(Routes.JOB_REPORTS) {
            JobReportScreen(navController = navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }
        composable(Routes.USER_ADMIN) {
            UserAdministrationScreen(navController = navController)
        }
        composable(Routes.AUDIT_LOG) {
            AuditLogScreen(navController = navController)
        }
        composable(Routes.SYSTEM) {
            SystemScreen(navController = navController)
        }
        composable(Routes.SECRET) {
            SecretScreen(navController = navController)
        }
        composable(Routes.DISPLAY_FORMATS) {
            DisplayFormatsScreen(navController = navController)
        }
    }
}
