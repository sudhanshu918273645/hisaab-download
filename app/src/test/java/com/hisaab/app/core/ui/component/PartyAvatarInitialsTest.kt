package com.hisaab.app.core.ui.component

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Avatar initials must never split a Devanagari cluster — a dangling virama renders as a
 * broken box on the device, which looks like a bug to a shopkeeper.
 */
class PartyAvatarInitialsTest {

    @Test
    fun `english two words take first letter of each`() {
        assertThat(initialsOf("Sharma Kirana Store")).isEqualTo("SK")
        assertThat(initialsOf("Mohan Lal Gupta")).isEqualTo("ML")
    }

    @Test
    fun `single word takes one letter`() {
        assertThat(initialsOf("Anita")).isEqualTo("A")
        assertThat(initialsOf("ramesh")).isEqualTo("R")
    }

    @Test
    fun `extra whitespace is ignored`() {
        assertThat(initialsOf("   Sharma    Kirana  ")).isEqualTo("SK")
        assertThat(initialsOf("\tRavi\tKumar")).isEqualTo("RK")
    }

    @Test
    fun `blank name falls back to a question mark`() {
        assertThat(initialsOf("")).isEqualTo("?")
        assertThat(initialsOf("    ")).isEqualTo("?")
    }

    @Test
    fun `hindi words keep their vowel sign with the consonant`() {
        // "राम" -> "रा" (letter + aa-matra), not a bare "र"
        assertThat(initialsOf("राम किशन")).isEqualTo("राकि")
    }

    @Test
    fun `hindi consonant with virama keeps the joined consonant`() {
        // "क्या" = क + ् + य + ा — cutting at the virama leaves a dead consonant.
        assertThat(firstGrapheme("क्या")).isEqualTo("क्या")
    }

    @Test
    fun `single hindi word keeps its full first cluster`() {
        assertThat(firstGrapheme("सीता")).isEqualTo("सी")
        assertThat(firstGrapheme("मोहन")).isEqualTo("मो")
        assertThat(firstGrapheme("अनिता")).isEqualTo("अ")
    }

    @Test
    fun `conjunct consonant and matra stay attached`() {
        // क्षे = क + ् + ष + े — cutting at the virama leaves a dead consonant.
        assertThat(firstGrapheme("क्षेत्र")).isEqualTo("क्षे")
        // The aa-matra must travel with its consonant.
        assertThat(firstGrapheme("राम")).isEqualTo("रा")
        assertThat(firstGrapheme("टीम")).isEqualTo("टी")
    }

    @Test
    fun `digits and symbols pass through`() {
        assertThat(initialsOf("7 Eleven")).isEqualTo("7E")
        assertThat(firstGrapheme("!shop")).isEqualTo("!")
    }
}
