package com.grameenlight.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.grameenlight.ui.screens.complaintsuccess.ComplaintSuccessScreen
import com.grameenlight.ui.screens.complainttracking.ComplaintTrackingScreen
import com.grameenlight.ui.screens.energyanalytics.EnergyAnalyticsScreen
import com.grameenlight.ui.screens.home.HomeScreen
import com.grameenlight.ui.screens.login.LoginScreen
import com.grameenlight.ui.screens.onboarding.OnboardingScreen
import com.grameenlight.ui.screens.poledetail.PoleDetailScreen
import com.grameenlight.ui.screens.polemap.PoleMapScreen
import com.grameenlight.ui.screens.polelist.PoleListScreen
import com.grameenlight.ui.screens.reportissue.ReportIssueScreen
import com.grameenlight.ui.screens.settings.SettingsScreen
import com.grameenlight.ui.screens.splash.SplashScreen
import com.grameenlight.viewmodel.SplashDestination

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val POLE_LIST = "pole_list"
    const val POLE_MAP = "pole_map"
    const val POLE_DETAIL = "pole_detail/{poleId}"
    const val REPORT_ISSUE = "report_issue/{poleId}"
    const val COMPLAINT_SUCCESS = "complaint_success/{complaintId}"
    const val COMPLAINT_TRACKING = "complaint_tracking"
    const val ENERGY_ANALYTICS = "energy_analytics"
    const val SETTINGS = "settings"

    fun poleDetail(poleId: Int) = "pole_detail/$poleId"
    fun reportIssue(poleId: Int) = "report_issue/$poleId"
    fun complaintSuccess(id: String) = "complaint_success/$id"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onNavigate = { dest ->
                val target = when (dest) {
                    SplashDestination.Onboarding -> Routes.ONBOARDING
                    SplashDestination.Login -> Routes.LOGIN
                    SplashDestination.Home -> Routes.HOME
                    else -> Routes.ONBOARDING
                }
                navController.navigate(target) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinish = {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            })
        }

        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(Routes.HOME) {
            HomeScreen(
                onViewPoles = { navController.navigate(Routes.POLE_LIST) },
                onViewPoleMap = { navController.navigate(Routes.POLE_MAP) },
                onTrackComplaints = { navController.navigate(Routes.COMPLAINT_TRACKING) },
                onViewAnalytics = { navController.navigate(Routes.ENERGY_ANALYTICS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.POLE_MAP) {
            PoleMapScreen(
                onPoleClick = { id -> navController.navigate(Routes.poleDetail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.POLE_LIST) {
            PoleListScreen(
                onPoleClick = { id -> navController.navigate(Routes.poleDetail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.POLE_DETAIL,
            arguments = listOf(navArgument("poleId") { type = NavType.IntType })
        ) { backStack ->
            val poleId = backStack.arguments!!.getInt("poleId")
            PoleDetailScreen(
                poleId = poleId,
                onReportIssue = { id -> navController.navigate(Routes.reportIssue(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.REPORT_ISSUE,
            arguments = listOf(navArgument("poleId") { type = NavType.IntType })
        ) { backStack ->
            val poleId = backStack.arguments!!.getInt("poleId")
            ReportIssueScreen(
                poleId = poleId,
                onSubmitted = { complaintId ->
                    navController.navigate(Routes.complaintSuccess(complaintId)) {
                        popUpTo(Routes.POLE_DETAIL.replace("{poleId}", poleId.toString()))
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.COMPLAINT_SUCCESS,
            arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
        ) { backStack ->
            val complaintId = backStack.arguments!!.getString("complaintId")!!
            ComplaintSuccessScreen(
                complaintId = complaintId,
                onTrackComplaint = {
                    navController.navigate(Routes.COMPLAINT_TRACKING) {
                        popUpTo(Routes.HOME)
                    }
                },
                onGoHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.COMPLAINT_TRACKING) {
            ComplaintTrackingScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ENERGY_ANALYTICS) {
            EnergyAnalyticsScreen(onBack = { navController.popBackStack() })
        }
    }
}
