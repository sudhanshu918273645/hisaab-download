package com.hisaab.app.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.ShopRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Compose-to-Hilt bridge for the dashboard.
 *
 * This app does not depend on `hilt-navigation-compose`, so `viewModel()` inside a NavHost
 * destination cannot see the Activity's Hilt factory. All three repositories are `@Singleton`
 * bindings, so a [SingletonComponent] entry point is enough and keeps the screen testable and
 * preview-safe (previews use [DashboardContent], never this helper).
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface DashboardRepositoriesEntryPoint {
    fun shopRepository(): ShopRepository
    fun partyRepository(): PartyRepository
    fun entryRepository(): EntryRepository
}

@Composable
internal fun rememberDashboardViewModel(): DashboardViewModel {
    val context = LocalContext.current
    val factory = remember(context.applicationContext) {
        val deps = EntryPointAccessors.fromApplication(
            context.applicationContext,
            DashboardRepositoriesEntryPoint::class.java,
        )
        object : ViewModelProvider.Factory {
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel(
                    shops = deps.shopRepository(),
                    parties = deps.partyRepository(),
                    entries = deps.entryRepository(),
                ) as VM
            }
        }
    }
    return viewModel(factory = factory)
}
