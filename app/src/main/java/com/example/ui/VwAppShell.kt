package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BranchSelectorSheet
import com.example.ui.components.LeadInquirySheet
import com.example.ui.components.VwTopBar
import com.example.ui.screens.CareersScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.NewsListScreen
import com.example.ui.screens.ProfileAndGarageScreen
import com.example.ui.screens.RoadsideScreen
import com.example.ui.screens.ServiceScreen
import com.example.ui.screens.ShowroomScreen
import com.example.ui.screens.SpecialsScreen
import com.example.ui.screens.SpotterScreen
import com.example.ui.screens.VehicleDetailScreen
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSurfaceOffWhite

object Routes {
    const val HOME = "home"
    const val SHOWROOM = "showroom"
    const val SPECIALS = "specials"
    const val SERVICE = "service"
    const val MORE = "more"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val ROADSIDE = "roadside"
    const val SPOTTER = "spotter"
    const val FINANCE = "finance"
    const val NEWS = "news"
    const val NEWS_DETAIL = "news_detail/{articleId}"
    const val CAREERS = "careers"
    const val CONTACT = "contact"
    const val PROFILE = "profile"

    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
    fun newsDetail(articleId: String) = "news_detail/$articleId"
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topTabs = listOf(
    TopTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab(Routes.SHOWROOM, "Showroom", Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar),
    TopTab(Routes.SPECIALS, "Specials", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
    TopTab(Routes.SERVICE, "Service", Icons.Filled.Build, Icons.Outlined.Build),
    TopTab(Routes.MORE, "More", Icons.Filled.Menu, Icons.Outlined.Menu)
)

@Composable
fun VwAppShell(
    viewModel: VwViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerState by viewModel.customerState.collectAsStateWithLifecycle()
    val pendingServiceVehicle by viewModel.pendingServiceVehicle.collectAsStateWithLifecycle()
    val leadState by viewModel.leadState.collectAsStateWithLifecycle()
    val licenceScanState by viewModel.licenceScanState.collectAsStateWithLifecycle()
    val jobAppState by viewModel.jobAppState.collectAsStateWithLifecycle()

    val memberInitials = remember(customerState.profile, customerState.displayName, customerState.email) {
        val raw = customerState.profile?.fullName?.takeIf { it.isNotBlank() }
            ?: customerState.displayName.takeIf { it.isNotBlank() }
            ?: customerState.email.substringBefore("@")
        raw.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { null }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    var showBranchSheet by remember { mutableStateOf(false) }
    var activeLeadDraft by remember { mutableStateOf<LeadDraft?>(null) }

    val isTopLevelRoute = topTabs.any { it.route == currentRoute }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openLeadSheet: (LeadDraft) -> Unit = { draft ->
        viewModel.resetLeadState()
        activeLeadDraft = draft
    }

    if (showBranchSheet) {
        BranchSelectorSheet(
            dealerships = uiState.dealerships,
            selectedBranchId = uiState.selectedBranch?.id,
            onSelectBranch = { branch -> viewModel.selectBranch(branch.id) },
            onDismiss = { showBranchSheet = false }
        )
    }

    activeLeadDraft?.let { draft ->
        LeadInquirySheet(
            draft = draft,
            dealerships = uiState.dealerships,
            selectedBranch = uiState.selectedBranch,
            leadState = leadState,
            onSubmit = { fullName, phone, email, subject, details, branchId ->
                viewModel.submitLead(
                    leadType = draft.leadType,
                    fullName = fullName,
                    phone = phone,
                    email = email,
                    subject = subject,
                    details = details,
                    submittedAtDealershipId = branchId,
                    homeDealershipId = draft.homeDealershipId
                )
            },
            onDismiss = {
                activeLeadDraft = null
                viewModel.resetLeadState()
            },
            prefillName = if (customerState.isSignedIn) {
                customerState.profile?.fullName?.takeIf { it.isNotBlank() } ?: customerState.displayName
            } else "",
            prefillPhone = if (customerState.isSignedIn) customerState.profile?.phone.orEmpty() else "",
            prefillEmail = if (customerState.isSignedIn) {
                customerState.profile?.email?.takeIf { it.isNotBlank() } ?: customerState.email
            } else ""
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        val useRail = maxWidth >= 640.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && isTopLevelRoute) {
                NavigationRail(
                    containerColor = VwCanvasWhite,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    topTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = VwNavy,
                                selectedTextColor = VwNavy,
                                indicatorColor = VwSkyLight,
                                unselectedIconColor = VwSlateMuted,
                                unselectedTextColor = VwSlateMuted
                            ),
                            modifier = Modifier.testTag("nav_rail_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                containerColor = VwSurfaceOffWhite,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (isTopLevelRoute) {
                        VwTopBar(
                            groupSettings = uiState.groupSettings,
                            selectedBranch = uiState.selectedBranch,
                            onOpenBranchSelector = { showBranchSheet = true },
                            isSignedIn = customerState.isSignedIn,
                            memberInitials = memberInitials,
                            onOpenProfile = {
                                viewModel.clearCustomerMessage()
                                navController.navigate(Routes.PROFILE)
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && isTopLevelRoute) {
                        Column {
                            HorizontalDivider(thickness = 1.dp, color = VwHairlineBorder)
                            NavigationBar(
                                containerColor = VwCanvasWhite,
                                tonalElevation = 0.dp
                            ) {
                                topTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = VwNavy,
                                            selectedTextColor = VwNavy,
                                            indicatorColor = VwSkyLight,
                                            unselectedIconColor = VwSlateMuted,
                                            unselectedTextColor = VwSlateMuted
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            customerState = customerState,
                            getBranchName = viewModel::getBranchDisplayName,
                            onNavigateShowroom = { navigateToTab(Routes.SHOWROOM) },
                            onNavigateSpecials = { navigateToTab(Routes.SPECIALS) },
                            onNavigateService = { navigateToTab(Routes.SERVICE) },
                            onNavigateRoadside = { navController.navigate(Routes.ROADSIDE) },
                            onOpenProfile = {
                                viewModel.clearCustomerMessage()
                                navController.navigate(Routes.PROFILE)
                            },
                            onOpenVehicle = { vehicleId ->
                                navController.navigate(Routes.vehicleDetail(vehicleId))
                            },
                            onOpenLeadSheet = openLeadSheet
                        )
                    }

                    composable(Routes.SHOWROOM) {
                        ShowroomScreen(
                            uiState = uiState,
                            getBranchName = viewModel::getBranchDisplayName,
                            onOpenVehicle = { vehicleId ->
                                navController.navigate(Routes.vehicleDetail(vehicleId))
                            }
                        )
                    }

                    composable(Routes.SPECIALS) {
                        SpecialsScreen(
                            uiState = uiState,
                            getBranchName = viewModel::getBranchDisplayName,
                            onOpenLeadSheet = openLeadSheet
                        )
                    }

                    composable(Routes.SERVICE) {
                        ServiceScreen(
                            uiState = uiState,
                            customerState = customerState,
                            pendingVehicle = pendingServiceVehicle,
                            onConsumePendingVehicle = viewModel::consumePendingServiceVehicle,
                            onSaveVehicleToGarage = { vehicle ->
                                viewModel.saveGarageVehicle(vehicle) {}
                            },
                            licenceScanState = licenceScanState,
                            leadState = leadState,
                            onScanLicenceDisc = viewModel::scanLicenceDisc,
                            onResetScan = viewModel::resetLicenceScanState,
                            onSubmitLead = { leadType, fullName, phone, email, subject, details, branchId ->
                                viewModel.submitLead(
                                    leadType = leadType,
                                    fullName = fullName,
                                    phone = phone,
                                    email = email,
                                    subject = subject,
                                    details = details,
                                    submittedAtDealershipId = branchId,
                                    homeDealershipId = null,
                                    successMessage = "Your service/parts request has been sent to our workshop team."
                                )
                            },
                            onResetLead = viewModel::resetLeadState
                        )
                    }

                    composable(Routes.MORE) {
                        MoreScreen(
                            uiState = uiState,
                            customerState = customerState,
                            onNavigateProfile = {
                                viewModel.clearCustomerMessage()
                                navController.navigate(Routes.PROFILE)
                            },
                            onNavigateRoadside = { navController.navigate(Routes.ROADSIDE) },
                            onNavigateSpotter = {
                                viewModel.resetLeadState()
                                navController.navigate(Routes.SPOTTER)
                            },
                            onNavigateFinance = { navController.navigate(Routes.FINANCE) },
                            onNavigateNews = { navController.navigate(Routes.NEWS) },
                            onNavigateCareers = { navController.navigate(Routes.CAREERS) },
                            onNavigateContact = {
                                viewModel.resetLeadState()
                                navController.navigate(Routes.CONTACT)
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileAndGarageScreen(
                            uiState = uiState,
                            customerState = customerState,
                            licenceScanState = licenceScanState,
                            onRefresh = viewModel::refreshCustomerData,
                            onSaveProfile = viewModel::saveCustomerProfile,
                            onSaveVehicle = viewModel::saveGarageVehicle,
                            onDeleteVehicle = viewModel::deleteGarageVehicle,
                            onSetPrimaryVehicle = viewModel::setPrimaryGarageVehicle,
                            onBookServiceForVehicle = { car ->
                                viewModel.selectVehicleForService(car)
                                navigateToTab(Routes.SERVICE)
                            },
                            onScanLicenceDisc = viewModel::scanLicenceDisc,
                            onResetScan = viewModel::resetLicenceScanState,
                            onDeleteAllData = viewModel::deleteCustomerAccountData,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.VEHICLE_DETAIL,
                        arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
                    ) { entry ->
                        val vehicleId = entry.arguments?.getString("vehicleId").orEmpty()
                        val vehicle = uiState.vehicles.firstOrNull { it.id == vehicleId }
                        VehicleDetailScreen(
                            vehicle = vehicle,
                            homeBranchName = vehicle?.let { viewModel.getBranchDisplayName(it.homeDealershipId) }.orEmpty(),
                            onBack = { navController.popBackStack() },
                            onOpenLeadSheet = openLeadSheet
                        )
                    }

                    composable(Routes.ROADSIDE) {
                        RoadsideScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.SPOTTER) {
                        SpotterScreen(
                            uiState = uiState,
                            leadState = leadState,
                            onSubmitSpotterLead = { fullName, phone, email, subject, details, branchId ->
                                viewModel.submitLead(
                                    leadType = com.example.data.LeadTypes.SPOTTER,
                                    fullName = fullName,
                                    phone = phone,
                                    email = email,
                                    subject = subject,
                                    details = details,
                                    submittedAtDealershipId = branchId,
                                    homeDealershipId = null,
                                    successMessage = "Your Spotter referral has been logged with the dealership."
                                )
                            },
                            onResetLead = viewModel::resetLeadState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.FINANCE) {
                        FinanceScreen(
                            uiState = uiState,
                            onOpenLeadSheet = openLeadSheet,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.NEWS) {
                        NewsListScreen(
                            uiState = uiState,
                            onOpenArticle = { articleId ->
                                navController.navigate(Routes.newsDetail(articleId))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.NEWS_DETAIL,
                        arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                    ) { entry ->
                        val articleId = entry.arguments?.getString("articleId").orEmpty()
                        val article = uiState.news.firstOrNull { it.id == articleId }
                        NewsDetailScreen(
                            article = article,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.CAREERS) {
                        CareersScreen(
                            uiState = uiState,
                            jobAppState = jobAppState,
                            getBranchName = viewModel::getBranchDisplayName,
                            onSubmitJobApplication = viewModel::submitJobApplication,
                            onResetJobApp = viewModel::resetJobApplicationState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.CONTACT) {
                        ContactScreen(
                            uiState = uiState,
                            leadState = leadState,
                            onSubmitContactLead = { fullName, phone, email, subject, details, branchId ->
                                viewModel.submitLead(
                                    leadType = com.example.data.LeadTypes.CONTACT,
                                    fullName = fullName,
                                    phone = phone,
                                    email = email,
                                    subject = subject,
                                    details = details,
                                    submittedAtDealershipId = branchId,
                                    homeDealershipId = null,
                                    successMessage = "Thank you for contacting us. A dealership representative will reply shortly."
                                )
                            },
                            onResetLead = viewModel::resetLeadState,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
