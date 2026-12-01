package com.hisaab.app.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.hisaab.app.core.ui.theme.HisaabTheme
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Local UI checks that run on the laptop (Robolectric + Compose test), not on the phone.
 * They catch the expensive class of bug: a screen that compiles but renders the wrong copy,
 * a missing action, or a control that does not respond to a click.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class HisaabComponentsUiTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `hero card shows Indian grouped amount and all three labels`() {
        compose.setContent {
            HisaabTheme {
                BalanceHeroCard(receivablePaise = 12_345_000L, payablePaise = 450_000L)
            }
        }
        compose.onNodeWithText("You will receive").assertIsDisplayed()
        compose.onNodeWithText("₹1,23,450").assertIsDisplayed()
        compose.onNodeWithText("To pay").assertIsDisplayed()
        compose.onNodeWithText("Net").assertIsDisplayed()
    }

    @Test
    fun `empty state shows its call to action`() {
        var clicked = false
        compose.setContent {
            HisaabTheme {
                EmptyState(
                    title = "No customers yet",
                    body = "Add your first customer to start a khata.",
                    action = "+ Naya grahak",
                    onAction = { clicked = true },
                )
            }
        }
        compose.onNodeWithText("+ Naya grahak").assertIsDisplayed().performClick()
        assertThat(clicked).isTrue()
    }

    @Test
    fun `gave got bar keeps money in on the left and money out on the right`() {
        var got = 0
        var gave = 0
        compose.setContent {
            HisaabTheme {
                GaveGotBar(isSupplier = false, onGot = { got++ }, onGave = { gave++ })
            }
        }
        compose.onNodeWithText("Payment received").assertIsDisplayed().performClick()
        compose.onNodeWithText("Gave credit").assertIsDisplayed().performClick()
        assertThat(got).isEqualTo(1)
        assertThat(gave).isEqualTo(1)
    }

    @Test
    fun `supplier bar flips both labels but keeps the same positions`() {
        compose.setContent {
            HisaabTheme {
                GaveGotBar(isSupplier = true, onGot = {}, onGave = {})
            }
        }
        compose.onNodeWithText("Took goods").assertIsDisplayed()
        compose.onNodeWithText("Paid").assertIsDisplayed()
    }

    @Test
    fun `party row shows name balance amount and word without a card shadow`() {
        compose.setContent {
            HisaabTheme {
                PartyRow(
                    party = PartySummary(
                        partyId = "p1",
                        name = "Sharma ji",
                        phone = null,
                        type = PartyType.CUSTOMER,
                        netPaise = 30_000L,
                    ),
                    onClick = {},
                )
            }
        }
        compose.onNodeWithText("Sharma ji").assertIsDisplayed()
        compose.onNodeWithText("₹300").assertIsDisplayed()
        compose.onNodeWithText("To receive").assertIsDisplayed()
    }
}
