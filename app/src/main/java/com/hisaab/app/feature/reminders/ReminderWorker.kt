package com.hisaab.app.feature.reminders

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.domain.model.ReminderStatus
import com.hisaab.app.domain.reminder.ReminderMessageBuilder
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import kotlinx.coroutines.flow.firstOrNull

/**
 * The actual due-date work. Re-reads live data when it runs: a party deleted in the meantime,
 * or a balance that is now settled / owed the other way, produces no notification.
 */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val parties: PartyRepository,
    private val entries: EntryRepository,
    private val reminders: ReminderDao,
    private val notifier: ReminderNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val partyId = inputData.getString(KEY_PARTY_ID) ?: return Result.failure()

        val party = parties.get(partyId) ?: return Result.success() // deleted since scheduling
        if (party.isDeleted) return Result.success()

        // A reminder marked done (or removed) must never notify later.
        val active = reminders.observeForParty(partyId).firstOrNull()
            ?.firstOrNull { it.status == ReminderStatus.PENDING }
            ?: return Result.success()
        if (active.dueDate > LocalDate.now().toEpochDay()) return Result.success()

        val net = entries.observeBalance(partyId).firstOrNull() ?: 0L
        if (!ReminderMessageBuilder.shouldRemind(net)) return Result.success()

        notifier.showDueReminder(party, net)
        return Result.success()
    }

    companion object {
        const val KEY_PARTY_ID = "party_id"
    }
}
