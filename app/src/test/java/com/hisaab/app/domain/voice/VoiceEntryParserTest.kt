package com.hisaab.app.domain.voice

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.domain.model.EntryType
import org.junit.Test

/** Voice never writes on its own: the parser only produces a draft for review. */
class VoiceEntryParserTest {

    @Test
    fun `a spoken digit becomes paise`() {
        val draft = VoiceEntryParser.parse("Ram ko 500 diya")
        assertThat(draft).isNotNull()
        assertThat(draft!!.amountPaise).isEqualTo(50_000L)
    }

    @Test
    fun `diya means money went out`() {
        val draft = VoiceEntryParser.parse("Anita ko 250 udhaar diya")
        assertThat(draft!!.type).isEqualTo(EntryType.GAVE)
    }

    @Test
    fun `payment received defaults to got`() {
        val draft = VoiceEntryParser.parse("Vikram se 1200 payment mila")
        assertThat(draft!!.type).isEqualTo(EntryType.GOT)
    }

    @Test
    fun `an Indian grouped amount with decimals is exact`() {
        val draft = VoiceEntryParser.parse("1,250.50 jama")
        assertThat(draft!!.amountPaise).isEqualTo(125_050L)
    }

    @Test
    fun `spoken Hindi hundreds are multiplied not added`() {
        val draft = VoiceEntryParser.parse("श्याम को पाँच सौ पचास दिया")
        assertThat(draft!!.amountPaise).isEqualTo(55_000L)
    }

    @Test
    fun `empty or numberless speech returns null`() {
        assertThat(VoiceEntryParser.parse("   ")).isNull()
        assertThat(VoiceEntryParser.parse("kal milenge")).isNull()
    }

    @Test
    fun `zero is never a valid amount`() {
        assertThat(VoiceEntryParser.parse("0 diya")).isNull()
    }

    @Test
    fun `the spoken name survives filler words and the amount`() {
        assertThat(VoiceEntryParser.parse("Sharma ji ke 500 udhaar")!!.partyName)
            .isEqualTo("Sharma ji")
        assertThat(VoiceEntryParser.parse("1,250.50 jama")!!.partyName).isNull()
    }

    @Test
    fun `a heard name reuses the existing party when it matches`() {
        val names = listOf("Manoj Bansal", "Sharma ji Kirana")
        assertThat(VoiceEntryParser.matchParty("sharma ji", names)).isEqualTo("Sharma ji Kirana")
        assertThat(VoiceEntryParser.matchParty("Manoj", names)).isEqualTo("Manoj Bansal")
        assertThat(VoiceEntryParser.matchParty("Sharma ji", listOf("Manoj Bansal"))).isNull()
    }
}
