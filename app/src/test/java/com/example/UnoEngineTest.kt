package com.example

import com.example.game.UnoEngine
import com.example.model.CardColor
import com.example.model.CardValue
import com.example.model.PlayDirection
import com.example.model.UnoCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UnoEngineTest {

    @Test
    fun deck_hasStandard108Cards() {
        val deck = UnoEngine.createShuffledDeck(Random(42))
        assertEquals(108, deck.size)
        assertEquals(4, deck.count { it.value == CardValue.WILD })
        assertEquals(4, deck.count { it.value == CardValue.WILD_DRAW_FOUR })
        assertEquals(4, deck.count { it.value == CardValue.ZERO })
        assertEquals(8, deck.count { it.value == CardValue.SKIP })
    }

    @Test
    fun multiplicationProblem_isWithinOneToTenWithFourUniqueChoices() {
        repeat(50) {
            val problem = UnoEngine.generateMultiplicationProblem(Random(it))
            assertTrue(problem.a in 1..10)
            assertTrue(problem.b in 1..10)
            assertEquals(problem.a * problem.b, problem.answer)
            assertEquals(4, problem.choices.size)
            assertEquals(4, problem.choices.toSet().size)
            assertTrue(problem.choices.contains(problem.answer))
        }
    }

    @Test
    fun cardPlayability_respectsColorNumberAndWild() {
        val top = UnoCard("top", CardColor.RED, CardValue.SEVEN)
        assertTrue(UnoCard("1", CardColor.RED, CardValue.TWO).canPlayOn(top, CardColor.RED))
        assertTrue(UnoCard("2", CardColor.BLUE, CardValue.SEVEN).canPlayOn(top, CardColor.RED))
        assertTrue(UnoCard("3", CardColor.WILD, CardValue.WILD).canPlayOn(top, CardColor.RED))
        assertFalse(UnoCard("4", CardColor.GREEN, CardValue.THREE).canPlayOn(top, CardColor.RED))
    }

    @Test
    fun nextPlayerIndex_wrapsInBothDirections() {
        assertEquals(1, UnoEngine.nextPlayerIndex(0, 4, PlayDirection.CLOCKWISE, 1))
        assertEquals(3, UnoEngine.nextPlayerIndex(0, 4, PlayDirection.COUNTER_CLOCKWISE, 1))
        assertEquals(0, UnoEngine.nextPlayerIndex(0, 2, PlayDirection.CLOCKWISE, 2))
    }

    @Test
    fun normalizeDigits_handlesPersianAndEnglishNumerals() {
        assertEquals("56", UnoEngine.normalizeDigits("۵۶"))
        assertEquals("42", UnoEngine.normalizeDigits("42"))
        assertEquals("70", UnoEngine.normalizeDigits("٧۰"))
    }
}
