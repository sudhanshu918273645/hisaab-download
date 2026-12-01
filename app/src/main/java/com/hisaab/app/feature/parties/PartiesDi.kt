package com.hisaab.app.feature.parties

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
 * Bridge from a Compose screen to Hilt.
 *
 * This module deliberately does not add `hilt-navigation-compose`: both repositories are
 * `@Singleton` bindings, so an [EntryPoint] on [SingletonComponent] is enough. The factory
 * is created once per owner, then `viewModel()` scopes the instance to the composable as
 * usual (survives recomposition and configuration change).
 *
 * Note for preview authors: previews render [PartiesListContent] / [PartyFormContent]
 * directly. These helpers need a Hilt `Application` and must never be called from a preview.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface PartiesRepositoriesEntryPoint {
    fun partyRepository(): PartyRepository
    fun entryRepository(): EntryRepository
    fun shopRepository(): ShopRepository
}

private class InstanceFactory<T : ViewModel>(
    private val create: () -> T,
) : ViewModelProvider.Factory {
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
        @Suppress("UNCHECKED_CAST")
        return create() as VM
    }
}

@Composable
internal fun rememberPartiesViewModel(): PartiesViewModel {
    val context = LocalContext.current
    val factory = remember(context.applicationContext) {
        val deps = EntryPointAccessors.fromApplication(
            context.applicationContext,
            PartiesRepositoriesEntryPoint::class.java,
        )
        InstanceFactory {
            PartiesViewModel(deps.partyRepository(), deps.entryRepository(), deps.shopRepository())
        }
    }
    return viewModel(factory = factory)
}

@Composable
internal fun rememberPartyFormViewModel(): PartyFormViewModel {
    val context = LocalContext.current
    val factory = remember(context.applicationContext) {
        val deps = EntryPointAccessors.fromApplication(
            context.applicationContext,
            PartiesRepositoriesEntryPoint::class.java,
        )
        InstanceFactory { PartyFormViewModel(deps.partyRepository()) }
    }
    return viewModel(factory = factory)
}
