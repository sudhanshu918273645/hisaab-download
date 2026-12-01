package com.hisaab.app.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.db.dao.EntryDao
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Exercises the real SQL against a real (in-memory) Room database.
 *
 * These are JVM tests via Robolectric — no device needed — so a broken balance query fails
 * in CI rather than in a shopkeeper's hand.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class EntryDaoTest {

    private lateinit var db: HisaabDatabase
    private lateinit var dao: EntryDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<android.content.Context>(),
            HisaabDatabase::class.java,
        )
            .allowMainThreadQueries()
            .build()
        dao = db.entryDao()
        // Balance queries join the parent party so a deleted party's udhaar never
        // leaks into the dashboard totals. Real installs always have these rows.
        runBlocking {
            listOf("p1", "a", "b").forEach { id ->
                db.partyDao().upsert(
                    PartyEntity(
                        id = id,
                        name = id,
                        phone = null,
                        type = PartyType.CUSTOMER,
                        note = null,
                        createdAt = 0L,
                        updatedAt = 0L,
                    ),
                )
            }
        }
    }

    @After
    fun tearDown() = db.close()

    private fun entry(
        id: String,
        amount: Long,
        gave: Boolean = true,
        partyId: String = "p1",
        date: Long = 0L,
    ) = EntryEntity(
        id = id,
        partyId = partyId,
        amountPaise = amount,
        type = if (gave) EntryType.GAVE else EntryType.GOT,
        note = null,
        entryDate = date,
        photoFile = null,
        createdAt = date,
        updatedAt = date,
    )

    @Test
    fun `balance query subtracts GOT from GAVE`() = runTest {
        dao.upsert(entry("1", 1_000L))
        dao.upsert(entry("2", 400L, gave = false))
        dao.upsert(entry("3", 200L))

        dao.observeBalance("p1").test {
            assertThat(awaitItem()).isEqualTo(800L)
            cancel()
        }
    }

    @Test
    fun `empty party has zero balance, never null`() = runTest {
        dao.observeBalance("missing").test {
            assertThat(awaitItem()).isEqualTo(0L)
            cancel()
        }
    }

    @Test
    fun `soft delete removes an entry from balance and list`() = runTest {
        dao.upsert(entry("1", 1_000L))
        dao.upsert(entry("2", 400L, gave = false))

        dao.softDelete("2", 99L)

        dao.observeBalance("p1").test {
            assertThat(awaitItem()).isEqualTo(1_000L)
            cancel()
        }
        dao.observeEntries("p1").test {
            assertThat(awaitItem().map { it.id }).containsExactly("1")
            cancel()
        }
    }

    @Test
    fun `undo restores a deleted entry and its balance`() = runTest {
        dao.upsert(entry("1", 1_000L))
        dao.upsert(entry("2", 400L, gave = false))
        dao.softDelete("2", 99L)
        dao.restore("2", 100L)

        dao.observeBalance("p1").test {
            assertThat(awaitItem()).isEqualTo(600L)
            cancel()
        }
        dao.observeEntries("p1").test {
            assertThat(awaitItem().map { it.id }).containsExactly("1", "2").inOrder()
            cancel()
        }
    }

    @Test
    fun `entries come back in chronological order`() = runTest {
        dao.upsert(entry("later", 300L, date = 20L))
        dao.upsert(entry("first", 100L, date = 10L))
        dao.upsert(entry("middle", 200L, date = 15L))

        dao.observeEntries("p1").test {
            assertThat(awaitItem().map { it.id }).containsExactly("first", "middle", "later").inOrder()
            cancel()
        }
    }

    @Test
    fun `all balances are grouped by party in one query`() = runTest {
        dao.upsert(entry("1", 1_000L, partyId = "a"))
        dao.upsert(entry("2", 300L, gave = false, partyId = "b"))
        dao.upsert(entry("3", 500L, partyId = "a"))

        dao.observeAllBalances().test {
            val rows = awaitItem().associate { it.partyId to it.net }
            assertThat(rows).isEqualTo(mapOf("a" to 1_500L, "b" to -300L))
            cancel()
        }
    }

    @Test
    fun `a deleted party's entries no longer count in balances`() = runTest {
        dao.upsert(entry("1", 1_000L, partyId = "a"))
        db.partyDao().softDelete("a", 1L)

        dao.observeAllBalances().test {
            assertThat(awaitItem()).isEmpty()
            cancel()
        }
        dao.observeBalance("a").test {
            assertThat(awaitItem()).isEqualTo(0L)
            cancel()
        }
    }

    @Test
    fun `totals keep gave and got separate`() = runTest {
        dao.upsert(entry("1", 1_000L))
        dao.upsert(entry("2", 300L, gave = false))
        dao.upsert(entry("3", 500L).copy(isDeleted = true))

        dao.observeTotals().test {
            val totals = awaitItem()
            assertThat(totals.lenaPaise).isEqualTo(1_000L)
            assertThat(totals.denaPaise).isEqualTo(300L)
            cancel()
        }
    }

    @Test
    fun `date range filter is inclusive`() = runTest {
        dao.upsert(entry("1", 100L, date = 10L))
        dao.upsert(entry("2", 200L, date = 20L))
        dao.upsert(entry("3", 300L, date = 30L))

        dao.observeEntriesBetween("p1", 10L, 20L).test {
            assertThat(awaitItem().map { it.id }).containsExactly("1", "2").inOrder()
            cancel()
        }
    }
}
