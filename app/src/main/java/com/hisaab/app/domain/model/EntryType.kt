package com.hisaab.app.domain.model

/**
 * Direction of money from the **shop's** point of view.
 *
 * GAVE = shop gave goods/money on credit → customer owes us → positive in the balance.
 * GOT  = shop received money/goods     → we owe them  → negative in the balance.
 */
enum class EntryType { GAVE, GOT }
