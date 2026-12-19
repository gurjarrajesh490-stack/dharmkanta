package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.printing.SlipPrintHelper
import com.example.ui.screens.CompaniesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PrintSetupScreen
import com.example.ui.screens.SlipFormScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KantaParchiTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.UiEvent
import com.example.viewmodel.WeighbridgeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KantaParchiTheme {
                KantaParchiApp()
            }
        }
    }
}

private data class NavTabItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTabItem(
        destination = AppDestination.NEW_SLIP,
        labelRes = R.string.nav_new_slip,
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_tab_new_slip"
    ),
    NavTabItem(
        destination = AppDestination.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history"
    ),
    NavTabItem(
        destination = AppDestination.COMPANIES,
        labelRes = R.string.nav_companies,
        selectedIcon = Icons.Filled.Business,
        unselectedIcon = Icons.Outlined.Business,
        testTag = "nav_tab_companies"
    ),
    NavTabItem(
        destination = AppDestination.PRINT_SETUP,
        labelRes = R.string.nav_print_setup,
        selectedIcon = Icons.Filled.Print,
        unselectedIcon = Icons.Outlined.Print,
        testTag = "nav_tab_print_setup"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KantaParchiApp(
    viewModel: WeighbridgeViewModel = viewModel()
) {
    val context = LocalContext.current
    val printHelper = remember { SlipPrintHelper() }
    val snackbarHostState = remember { SnackbarHostState() }

    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val companies by viewModel.companies.collectAsStateWithLifecycle()
    val allSlips by viewModel.allSlips.collectAsStateWithLifecycle()
    val pendingSlips by viewModel.pendingSlips.collectAsStateWithLifecycle()
    val filteredSlips by viewModel.filteredSlips.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val printConfig by viewModel.printConfig.collectAsStateWithLifecycle()

    val selectedCompany = remember(companies, formState.selectedCompanyId) {
        companies.firstOrNull { it.id == formState.selectedCompanyId } ?: companies.firstOrNull()
    }

    val livePreviewSlip = remember(formState, selectedCompany) {
        viewModel.buildLivePreviewSlip()
    }

    // Handle system Back on secondary tabs by returning to primary New Slip screen
    BackHandler(enabled = currentDestination != AppDestination.NEW_SLIP) {
        viewModel.navigateTo(AppDestination.NEW_SLIP)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.TriggerPrint -> {
                    printHelper.printSlip(
                        context = context,
                        slip = event.slip,
                        config = event.config,
                        onError = { _ ->
                            snackbarHostState.currentSnackbarData?.dismiss()
                        }
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!useNavRail) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_kanta_logo_1797059849705),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column {
                                Text(
                                    text = when (currentDestination) {
                                        AppDestination.NEW_SLIP -> "Kanta Parchi"
                                        AppDestination.HISTORY -> "Slip History"
                                        AppDestination.COMPANIES -> "Manage Companies"
                                        AppDestination.PRINT_SETUP -> "Half-Page Calibration"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (useNavRail && selectedCompany != null) {
                                    Text(
                                        text = "Active Firm: ${selectedCompany.name} • Next RST: ${selectedCompany.formattedNextRst()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            if (useNavRail) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "DESKTOP MODE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { viewModel.navigateTo(AppDestination.PRINT_SETUP) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.testTag("topbar_paper_size_badge")
                            ) {
                                Text(
                                    text = "${printConfig.activeWidthInches.toInt()}\"×${printConfig.activeHeightInches.toInt()}\" HALF",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        NAV_TABS.forEach { tab ->
                            val selected = currentDestination == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        pendingCount = pendingSlips.size
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_kanta_logo_1797059849705),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentDestination == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        pendingCount = pendingSlips.size
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentDestination) {
                        AppDestination.NEW_SLIP -> {
                            SlipFormScreen(
                                companies = companies,
                                selectedCompany = selectedCompany,
                                formState = formState,
                                livePreviewSlip = livePreviewSlip,
                                pendingSlips = pendingSlips,
                                printConfig = printConfig,
                                onSelectCompany = viewModel::selectCompany,
                                onManageCompaniesClick = { viewModel.navigateTo(AppDestination.COMPANIES) },
                                onRstChange = viewModel::updateRstNo,
                                onResetRstAuto = viewModel::resetRstToAuto,
                                onPartyChange = viewModel::updatePartyName,
                                onVehicleChange = viewModel::updateVehicleNo,
                                onMaterialChange = viewModel::updateMaterial,
                                onGrossWeightChange = viewModel::updateGrossWeight,
                                onTareWeightChange = viewModel::updateTareWeight,
                                onStampGrossNow = viewModel::stampGrossNow,
                                onStampTareNow = viewModel::stampTareNow,
                                onSetGrossDateTime = viewModel::setGrossDateTime,
                                onSetTareDateTime = viewModel::setTareDateTime,
                                onChargesChange = viewModel::updateCharges,
                                onResetForm = viewModel::clearFormForNewSlip,
                                onLoadPendingSlip = viewModel::loadSlipIntoForm,
                                onSavePending = { viewModel.saveSlip(asPending = true, triggerPrintAfterSave = false) },
                                onSaveCompleted = { viewModel.saveSlip(asPending = false, triggerPrintAfterSave = false) },
                                onSaveAndPrint = {
                                    val savePendingOnly = !formState.canSaveAsCompleted && formState.canSaveAsPending
                                    viewModel.saveSlip(asPending = savePendingOnly, triggerPrintAfterSave = true)
                                },
                                onPrintLivePreview = {
                                    printHelper.printSlip(context, livePreviewSlip, printConfig)
                                },
                                onShareLivePreview = {
                                    printHelper.shareSlipImage(context, livePreviewSlip, printConfig)
                                }
                            )
                        }

                        AppDestination.HISTORY -> {
                            HistoryScreen(
                                companies = companies,
                                filteredSlips = filteredSlips,
                                totalPendingCount = pendingSlips.size,
                                filterState = historyFilter,
                                printConfig = printConfig,
                                onSearchQueryChange = viewModel::setHistorySearchQuery,
                                onCompanyFilterChange = viewModel::setHistoryCompanyFilter,
                                onStatusFilterChange = viewModel::setHistoryStatusFilter,
                                onDateFilterChange = viewModel::setHistoryDateFilter,
                                onClearFilters = viewModel::clearHistoryFilters,
                                onCompletePendingSlip = viewModel::loadSlipIntoForm,
                                onEditSlip = viewModel::loadSlipIntoForm,
                                onReprintSlip = viewModel::requestReprint,
                                onShareSlip = { slip ->
                                    printHelper.shareSlipImage(context, slip, printConfig)
                                },
                                onDeleteSlip = viewModel::deleteSlip,
                                onCreateFirstSlipClick = { viewModel.navigateTo(AppDestination.NEW_SLIP) }
                            )
                        }

                        AppDestination.COMPANIES -> {
                            CompaniesScreen(
                                companies = companies,
                                selectedCompanyId = selectedCompany?.id ?: -1L,
                                allSlips = allSlips,
                                onSelectAndUseCompany = { company ->
                                    viewModel.selectCompany(company)
                                    viewModel.navigateTo(AppDestination.NEW_SLIP)
                                },
                                onAddCompany = viewModel::addCompany,
                                onUpdateCompany = viewModel::updateCompany,
                                onDeleteCompany = viewModel::deleteCompany
                            )
                        }

                        AppDestination.PRINT_SETUP -> {
                            PrintSetupScreen(
                                config = printConfig,
                                onSelectPreset = viewModel::setPaperPreset,
                                onSelectUnit = viewModel::setPaperUnit,
                                onSelectOrientation = viewModel::setPrintOrientation,
                                onSelectInkShade = viewModel::setPrintInkShade,
                                onApplyCustomDimensions = viewModel::setCustomDimensions,
                                onSelectMargin = viewModel::setMarginInches,
                                onChangeFontSize = viewModel::setFontSizePt,
                                onToggleTearLine = viewModel::setShowTearLine,
                                onPrintTestSlip = viewModel::requestTestCalibrationPrint
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: NavTabItem,
    selected: Boolean,
    pendingCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.destination == AppDestination.HISTORY && pendingCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(if (pendingCount > 99) "99+" else pendingCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(tab.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(tab.labelRes))
    }
}
