package com.example.model

enum class CardColor(val faName: String) {
    RED("قرمز"),
    BLUE("آبی"),
    GREEN("سبز"),
    YELLOW("زرد"),
    WILD("چندرنگ");

    companion object {
        val playableColors = listOf(RED, BLUE, GREEN, YELLOW)
    }
}

enum class CardValue(val symbol: String, val faName: String) {
    ZERO("0", "۰"),
    ONE("1", "۱"),
    TWO("2", "۲"),
    THREE("3", "۳"),
    FOUR("4", "۴"),
    FIVE("5", "۵"),
    SIX("6", "۶"),
    SEVEN("7", "۷"),
    EIGHT("8", "۸"),
    NINE("9", "۹"),
    SKIP("⊘", "رد نوبت"),
    REVERSE("⇄", "تغییر جهت"),
    DRAW_TWO("+2", "۲+ کارت"),
    WILD("★", "تغییر رنگ"),
    WILD_DRAW_FOUR("+4", "۴+ کارت");

    val isAction: Boolean
        get() = this == SKIP || this == REVERSE || this == DRAW_TWO || this == WILD || this == WILD_DRAW_FOUR
}

data class UnoCard(
    val id: String,
    val color: CardColor,
    val value: CardValue
) {
    val isWild: Boolean
        get() = value == CardValue.WILD || value == CardValue.WILD_DRAW_FOUR

    fun canPlayOn(topCard: UnoCard, activeColor: CardColor): Boolean {
        if (isWild) return true
        return color == activeColor || value == topCard.value
    }

    fun describeFa(): String {
        return if (isWild) {
            value.faName
        } else {
            "${value.faName} ${color.faName}"
        }
    }
}

data class MultiplicationProblem(
    val a: Int,
    val b: Int,
    val choices: List<Int>
) {
    val answer: Int get() = a * b
}

enum class PlayDirection(val faLabel: String) {
    CLOCKWISE("ساعت‌گرد"),
    COUNTER_CLOCKWISE("پادساعت‌گرد");

    fun flipped(): PlayDirection =
        if (this == CLOCKWISE) COUNTER_CLOCKWISE else CLOCKWISE
}

data class Player(
    val id: String,
    val name: String,
    val isHuman: Boolean,
    val botAccuracy: Double,
    val hand: List<UnoCard>,
    val hasCalledUno: Boolean = false,
    val lastAction: String = ""
)

enum class GamePhase {
    SETUP,
    PLAYING,
    GAME_OVER
}

data class PendingMultiplication(
    val card: UnoCard,
    val problem: MultiplicationProblem,
    val fromDrawnCard: Boolean
)

data class PendingWildColor(
    val card: UnoCard
)

data class DrawnCardPrompt(
    val card: UnoCard
)

data class GameBanner(
    val message: String,
    val isError: Boolean = false,
    val isSuccess: Boolean = false,
    val id: Long = System.nanoTime()
)

data class GameUiState(
    val phase: GamePhase = GamePhase.SETUP,
    val selectedBotCount: Int = 3,
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val direction: PlayDirection = PlayDirection.CLOCKWISE,
    val drawPile: List<UnoCard> = emptyList(),
    val discardPile: List<UnoCard> = emptyList(),
    val activeColor: CardColor = CardColor.RED,
    val pendingMultiplication: PendingMultiplication? = null,
    val pendingWildColor: PendingWildColor? = null,
    val drawnCardPrompt: DrawnCardPrompt? = null,
    val hasDrawnThisTurn: Boolean = false,
    val unoPenaltyActive: Boolean = false,
    val winner: Player? = null,
    val isBotThinking: Boolean = false,
    val isMuted: Boolean = false,
    val totalQuestionsAnswered: Int = 0,
    val correctAnswersCount: Int = 0,
    val turnsPlayed: Int = 0,
    val banner: GameBanner? = null,
    val showRulesDialog: Boolean = false
) {
    val topDiscard: UnoCard? get() = discardPile.lastOrNull()
    val humanPlayer: Player? get() = players.firstOrNull { it.isHuman }
    val isHumanTurn: Boolean
        get() = phase == GamePhase.PLAYING && players.getOrNull(currentPlayerIndex)?.isHuman == true
}
