package com.hisaab.app.feature.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.hisaab.app.R
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.feature.backup.BackupScreen
import com.hisaab.app.feature.entry.EntryScreen
import com.hisaab.app.feature.home.DashboardScreen
import com.hisaab.app.feature.ledger.PartyLedgerScreen
import com.hisaab.app.feature.parties.PartiesListScreen
import com.hisaab.app.feature.parties.PartyFormScreen
import com.hisaab.app.feature.profile.ProfileScreen
import com.hisaab.app.feature.reminders.RemindersScreen
import com.hisaab.app.feature.reports.ReportsScreen

private object Routes {
    const val HOME = "home"
    const val PARTIES = "parties"
    const val REMINDERS = "reminders"
    const val REPORTS = "reports"
    const val PROFILE = "profile"
    const val BACKUP = "backup"
    const val LEDGER = "ledger/{partyId}"
    const val ENTRY = "entry/{partyId}/{kind}"
    const val ENTRY_EDIT = "entry_edit/{partyId}/{kind}/{entryId}"
    const val PARTY_FORM = "party_form/{type}"
    const val PARTY_FORM_EDIT = "party_form/{type}/{partyId}"

    fun ledger(id: String) = "ledger/$id"
    fun entry(id: String, kind: EntryType) = "entry/$id/${kind.name}"
    fun entryEdit(entry: LedgerEntry) =
        "entry_edit/${entry.partyId}/${entry.type.name}/${entry.id}"
    fun partyForm(type: PartyType, id: String? = null) =
        if (id == null) "party_form/${type.name}" else "party_form/${type.name}/$id"

    val topLevel = setOf(HOME, PARTIES, REMINDERS, REPORTS, PROFILE)
}

/**
 * Single navigation owner for the app. Screen owners only implement their composable contract;
 * they never touch the graph, AppRoot or each other's features.
 */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val showBottomBar = backStack?.destination?.route in Routes.topLevel
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Scaffold(
        // Content stays above the keyboard; the nav bar hides while the keyboard is up so it
        // never rides over the IME.
        modifier = modifier.fillMaxSize().imePadding(),
        bottomBar = {
            if (showBottomBar && !keyboardVisible) {
                HisaabBottomNav(nav = nav, current = backStack?.destination)
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) {
                DashboardScreen(
                    onOpenParty = { nav.navigate(Routes.ledger(it)) },
                    onAddCustomer = { nav.navigate(Routes.partyForm(PartyType.CUSTOMER)) },
                    onTab = { nav.switchTab(it) },
                    currentTab = AppTab.HOME,
                )
            }
            composable(Routes.PARTIES) {
                PartiesListScreen(
                    onOpenParty = { nav.navigate(Routes.ledger(it)) },
                    onAddParty = { nav.navigate(Routes.partyForm(it)) },
                    onTab = { nav.switchTab(it) },
                    currentTab = AppTab.PARTIES,
                )
            }
            composable(Routes.REMINDERS) {
                RemindersScreen()
            }
            composable(Routes.REPORTS) {
                ReportsScreen(
                    onOpenParty = { nav.navigate(Routes.ledger(it)) },
                    onViewAll = { nav.switchTab(AppTab.PARTIES) },
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(onBackup = { nav.navigate(Routes.BACKUP) })
            }
            composable(Routes.BACKUP) {
                BackupScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.LEDGER,
                arguments = listOf(navArgument("partyId") { type = NavType.StringType }),
                deepLinks = listOf(navDeepLink { uriPattern = "hisaab://party/{partyId}" }),
            ) { back ->
                val id = back.arguments?.getString("partyId").orEmpty()
                PartyLedgerScreen(
                    partyId = id,
                    onBack = { nav.popBackStack() },
                    onAddEntry = { nav.navigate(Routes.entry(id, it)) },
                    onEditEntry = { nav.navigate(Routes.entryEdit(it)) },
                    onEditParty = { nav.navigate(Routes.partyForm(it.type, it.id)) },
                )
            }
            composable(
                Routes.ENTRY,
                arguments = listOf(
                    navArgument("partyId") { type = NavType.StringType },
                    navArgument("kind") { type = NavType.StringType },
                ),
            ) { back ->
                val id = back.arguments?.getString("partyId").orEmpty()
                val kind = runCatching { EntryType.valueOf(back.arguments?.getString("kind").orEmpty()) }
                    .getOrDefault(EntryType.GOT)
                EntryScreen(
                    partyId = id,
                    kind = kind,
                    onDone = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                Routes.ENTRY_EDIT,
                arguments = listOf(
                    navArgument("partyId") { type = NavType.StringType },
                    navArgument("kind") { type = NavType.StringType },
                    navArgument("entryId") { type = NavType.StringType },
                ),
            ) { back ->
                val id = back.arguments?.getString("partyId").orEmpty()
                val kind = runCatching { EntryType.valueOf(back.arguments?.getString("kind").orEmpty()) }
                    .getOrDefault(EntryType.GOT)
                EntryScreen(
                    partyId = id,
                    kind = kind,
                    entryId = back.arguments?.getString("entryId"),
                    onDone = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                Routes.PARTY_FORM,
                arguments = listOf(navArgument("type") { type = NavType.StringType }),
            ) { back ->
                PartyFormScreen(
                    type = runCatching { PartyType.valueOf(back.arguments?.getString("type").orEmpty()) }
                        .getOrDefault(PartyType.CUSTOMER),
                    partyId = null,
                    onDone = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                Routes.PARTY_FORM_EDIT,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("partyId") { type = NavType.StringType },
                ),
            ) { back ->
                PartyFormScreen(
                    type = runCatching { PartyType.valueOf(back.arguments?.getString("type").orEmpty()) }
                        .getOrDefault(PartyType.CUSTOMER),
                    partyId = back.arguments?.getString("partyId"),
                    onDone = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}

private fun NavHostController.switchTab(tab: AppTab) {
    val route = when (tab) {
        AppTab.HOME -> Routes.HOME
        AppTab.PARTIES -> Routes.PARTIES
        AppTab.REMINDERS -> Routes.REMINDERS
        AppTab.REPORTS -> Routes.REPORTS
        AppTab.PROFILE -> Routes.PROFILE
    }
    navigate(route) {
        // Do not restore a saved tab state: a previous search session must never come back
        // when the shopkeeper returns to this tab.
        popUpTo(graph.findStartDestination().id) { saveState = false }
        launchSingleTop = true
        restoreState = false
    }
}

@Composable
private fun HisaabBottomNav(
    nav: NavHostController,
    current: androidx.navigation.NavDestination?,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val items = listOf(
        AppTab.HOME to Icons.Rounded.Home,
        AppTab.PARTIES to Icons.Rounded.Groups,
        AppTab.REMINDERS to Icons.Rounded.NotificationsNone,
        AppTab.REPORTS to Icons.Rounded.BarChart,
        AppTab.PROFILE to Icons.Rounded.Person,
    )
    // Custom bar instead of M3's narrow indicator: the selected mint pill is 60x40dp and
    // fits inside a full-height 64dp item, so it can never be clipped. Master §9.11.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.navBar),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (tab, icon) ->
                val isSelected = current?.hierarchy?.any { it.route == tab.name.lowercase() } == true
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(spacing.navBar)
                        .clip(RoundedCornerShape(spacing.m))
                        .clickable { nav.switchTab(tab) }
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = spacing.x5 + spacing.xs, height = spacing.x4)
                            .clip(RoundedCornerShape(spacing.l))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            modifier = Modifier.size(spacing.xl),
                            tint = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = rememberTabLabel(tab),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** New key needed: tab_profile = "Profile". Falls back to an existing key until copy lands. */
@Composable
private fun rememberTabLabel(tab: AppTab): String {
    val context = LocalContext.current
    val profileId = remember {
        context.resources.getIdentifier("tab_profile", "string", context.packageName)
    }
    return when (tab) {
        AppTab.HOME -> stringResource(R.string.tab_home)
        AppTab.PARTIES -> stringResource(R.string.tab_parties)
        AppTab.REMINDERS -> stringResource(R.string.tab_reminders)
        AppTab.REPORTS -> stringResource(R.string.tab_reports)
        AppTab.PROFILE -> stringResource(if (profileId == 0) R.string.cd_settings else profileId)
    }
}
