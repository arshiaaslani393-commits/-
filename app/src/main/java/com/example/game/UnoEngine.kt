package com.example.game

import com.example.model.CardColor
import com.example.model.CardValue
import com.example.model.MultiplicationProblem
import com.example.model.PlayDirection
import com.example.model.UnoCard
import kotlin.random.Random

object UnoEngine {

    fun createShuffledDeck(random: Random = Random.Default): MutableList<UnoCard> {
        val cards = mutableListOf<UnoCard>()
        var idx = 0

        val numberValues = listOf(
            CardValue.ONE, CardValue.TWO, CardValue.THREE,
            CardValue.FOUR, CardValue.FIVE, CardValue.SIX,
            CardValue.SEVEN, CardValue.EIGHT, CardValue.NINE
        )
        val actionValues = listOf(CardValue.SKIP, CardValue.REVERSE, CardValue.DRAW_TWO)

        for (color in CardColor.playableColors) {
            cards.add(UnoCard(id = "c_${idx++}", color = color, value = CardValue.ZERO))
            for (value in numberValues) {
                repeat(2) {
                    cards.add(UnoCard(id = "c_${idx++}", color = color, value = value))
                }
            }
            for (action in actionValues) {
                repeat(2) {
                    cards.add(UnoCard(id = "c_${idx++}", color = color, value = action))
                }
            }
        }

        repeat(4) {
            cards.add(UnoCard(id = "c_${idx++}", color = CardColor.WILD, value = CardValue.WILD))
            cards.add(UnoCard(id = "c_${idx++}", color = CardColor.WILD, value = CardValue.WILD_DRAW_FOUR))
        }

        cards.shuffle(random)
        return cards
    }

    fun generateMultiplicationProblem(random: Random = Random.Default): MultiplicationProblem {
        val a = random.nextInt(1, 11)
        val b = random.nextInt(1, 11)
        val correct = a * b

        val candidates = linkedSetOf<Int>()
        val offsets = listOf(
            (a + 1).coerceAtMost(10) * b,
            (a - 1).coerceAtLeast(1) * b,
            a * (b + 1).coerceAtMost(10),
            a * (b - 1).coerceAtLeast(1),
            correct + 2,
            correct - 2,
            correct + 4,
            correct - 4,
            correct + 10,
            correct - 10,
            correct + 1,
            correct - 1
        ).shuffled(random)

        for (candidate in offsets) {
            if (candidate in 1..100 && candidate != correct) {
                candidates.add(candidate)
            }
            if (candidates.size == 3) break
        }

        while (candidates.size < 3) {
            val fallback = random.nextInt(1, 101)
            if (fallback != correct) {
                candidates.add(fallback)
            }
        }

        val allChoices = (candidates.toList() + correct).shuffled(random)
        return MultiplicationProblem(a = a, b = b, choices = allChoices)
    }

    fun nextPlayerIndex(
        currentIndex: Int,
        playerCount: Int,
        direction: PlayDirection,
        steps: Int = 1
    ): Int {
        if (playerCount <= 0) return 0
        val delta = if (direction == PlayDirection.CLOCKWISE) steps else -steps
        return ((currentIndex + delta) % playerCount + playerCount) % playerCount
    }

    fun chooseBotCard(
        hand: List<UnoCard>,
        topCard: UnoCard,
        activeColor: CardColor
    ): UnoCard? {
        val playable = hand.filter { it.canPlayOn(topCard, activeColor) }
        if (playable.isEmpty()) return null

        // Prefer non-wild colored cards first, prioritizing action cards (+2, skip, reverse) or highest numbers
        val nonWild = playable.filter { !it.isWild }
        if (nonWild.isNotEmpty()) {
            val action = nonWild.firstOrNull {
                it.value == CardValue.DRAW_TWO || it.value == CardValue.SKIP || it.value == CardValue.REVERSE
            }
            return action ?: nonWild.maxByOrNull { it.value.ordinal }
        }
        return playable.firstOrNull { it.value == CardValue.WILD } ?: playable.first()
    }

    fun chooseBotWildColor(hand: List<UnoCard>): CardColor {
        val counts = hand
            .filter { !it.isWild }
            .groupingBy { it.color }
            .eachCount()
        return counts.maxByOrNull { it.value }?.key ?: CardColor.playableColors.random()
    }

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '0'..'9' -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

    fun toPersianDigits(text: String): String {
        val persianZero = '۰'.code
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append((persianZero + (ch - '0')).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
