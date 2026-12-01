package com.hisaab.app.data.db

import androidx.room.TypeConverter
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.model.ReminderStatus

/** Enums are stored by name (not ordinal) so adding a value never renumbers existing rows. */
class Converters {

    @TypeConverter
    fun partyTypeToString(value: PartyType): String = value.name

    @TypeConverter
    fun stringToPartyType(value: String): PartyType =
        runCatching { PartyType.valueOf(value) }.getOrDefault(PartyType.CUSTOMER)

    @TypeConverter
    fun entryTypeToString(value: EntryType): String = value.name

    @TypeConverter
    fun stringToEntryType(value: String): EntryType =
        runCatching { EntryType.valueOf(value) }.getOrDefault(EntryType.GAVE)

    @TypeConverter
    fun reminderStatusToString(value: ReminderStatus): String = value.name

    @TypeConverter
    fun stringToReminderStatus(value: String): ReminderStatus =
        runCatching { ReminderStatus.valueOf(value) }.getOrDefault(ReminderStatus.PENDING)
}
