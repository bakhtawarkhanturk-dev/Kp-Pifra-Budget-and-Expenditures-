package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppPreferencesRepository
import com.example.ui.MainViewModel
import com.example.ui.navigation.Routes
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GmailRegistrationScreen
import com.example.ui.screens.PensionCalculatorScreen
import com.example.ui.screens.PortalWebViewScreen
import com.example.ui.screens.PositionCodeCheckScreen
import com.example.ui.theme.KpkPifraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KpkPifraTheme {
                KpkPifraApp()
            }
        }
    }
}

@Composable
fun KpkPifraApp(
    viewModel: MainViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val gmailState by viewModel.gmailState.collectAsStateWithLifecycle()
    val positionCodeState by viewModel.positionCodeState.collectAsStateWithLifecycle()
    val pensionState by viewModel.pensionState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.ROUTE_DASHBOARD,
    ) {
        composable(Routes.ROUTE_DASHBOARD) {
            DashboardScreen(
                isOnline = isOnline,
                onOpenMonthlyBudget = {
                    navController.navigate(Routes.ROUTE_MONTHLY_BUDGET)
                },
                onOpenGmailRegistration = {
                    navController.navigate(Routes.ROUTE_GMAIL_REGISTRATION)
                },
                onOpenPositionCodeCheck = {
                    navController.navigate(Routes.ROUTE_POSITION_CODE)
                },
                onOpenPensionCalculator = {
                    navController.navigate(Routes.ROUTE_PENSION_CALCULATOR)
                },
            )
        }

        composable(Routes.ROUTE_MONTHLY_BUDGET) {
            PortalWebViewScreen(
                initialUrl = AppPreferencesRepository.OFFICIAL_MONTHLY_BUDGET_URL,
                screenTitle = "Monthly Budget Details",
                isOnline = isOnline,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ROUTE_GMAIL_REGISTRATION) {
            GmailRegistrationScreen(
                uiState = gmailState,
                isOnline = isOnline,
                onPortalUrlChange = viewModel::updateGmailPortalUrlInput,
                onSavePortalUrl = viewModel::saveGmailPortalUrl,
                onOpenOfficialPortal = { url ->
                    navController.navigate(
                        Routes.portalWebViewRoute(
                            url = url,
                            title = "Gmail Registration Portal",
                        )
                    )
                },
                onValidateAndGetPortalUrl = viewModel::validateGmailPortalUrlForLaunch,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ROUTE_POSITION_CODE) {
            PositionCodeCheckScreen(
                uiState = positionCodeState,
                isOnline = isOnline,
                onPositionCodeChange = viewModel::updatePositionCodeInput,
                onServiceUrlChange = viewModel::updatePositionServiceUrlInput,
                onServiceModeChange = viewModel::updatePositionServiceMode,
                onSaveServiceConfig = viewModel::savePositionServiceConfig,
                onBuildWebPortalUrl = viewModel::buildPositionWebPortalUrl,
                onOpenInWebView = { targetUrl ->
                    navController.navigate(
                        Routes.portalWebViewRoute(
                            url = targetUrl,
                            title = "Position Code Check",
                        )
                    )
                },
                onCheckViaApi = viewModel::checkPositionCodeViaApi,
                onClearResult = viewModel::clearPositionResult,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ROUTE_PENSION_CALCULATOR) {
            PensionCalculatorScreen(
                uiState = pensionState,
                onLastBasicPayChange = viewModel::updateLastBasicPay,
                onServiceYearsChange = viewModel::updateServiceYears,
                onServiceMonthsChange = viewModel::updateServiceMonths,
                onRetirementDateChange = viewModel::updateRetirementDate,
                onCommutationPercentChange = viewModel::updateCommutationPercent,
                onFormulaModeChange = viewModel::updateFormulaMode,
                onAccrualRatePercentChange = viewModel::updateAccrualRatePercent,
                onFractionNumeratorChange = viewModel::updateFractionNumerator,
                onFractionDenominatorChange = viewModel::updateFractionDenominator,
                onMaxQualifyingYearsChange = viewModel::updateMaxQualifyingYears,
                onMaxGrossPensionPercentChange = viewModel::updateMaxGrossPensionPercent,
                onMaxCommutationPercentChange = viewModel::updateMaxCommutationPercent,
                onCommutationFactorChange = viewModel::updateCommutationFactor,
                onMinimumMonthlyPensionChange = viewModel::updateMinimumMonthlyPension,
                onRoundSixMonthsUpChange = viewModel::updateRoundSixMonthsUp,
                onSaveRules = viewModel::savePensionRules,
                onClearRules = viewModel::clearPensionRules,
                onResetInputs = viewModel::resetPensionInputs,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.ROUTE_PORTAL_WEBVIEW,
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    defaultValue = AppPreferencesRepository.OFFICIAL_MONTHLY_BUDGET_URL
                },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = "Official Portal"
                },
            ),
        ) { backStackEntry ->
            val rawUrl = Uri.decode(backStackEntry.arguments?.getString("url").orEmpty())
            val title = Uri.decode(backStackEntry.arguments?.getString("title").orEmpty())
            PortalWebViewScreen(
                initialUrl = rawUrl.ifBlank { AppPreferencesRepository.OFFICIAL_MONTHLY_BUDGET_URL },
                screenTitle = title.ifBlank { "Official Portal" },
                isOnline = isOnline,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
