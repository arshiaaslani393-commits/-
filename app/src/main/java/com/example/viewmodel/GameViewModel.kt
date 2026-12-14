package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffect
import com.example.audio.SoundEffectsManager
import com.example.game.UnoEngine
import com.example.model.CardColor
import com.example.model.CardValue
import com.example.model.DrawnCardPrompt
import com.example.model.GameBanner
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.model.PendingMultiplication
import com.example.model.PendingWildColor
import com.example.model.Player
import com.example.model.UnoCard
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {

    private val soundManager = SoundEffectsManager()
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var botTurnJob: Job? = null
    private var unoPenaltyJob: Job? = null

    private val botProfiles = listOf(
        Triple("bot_1", "ربات آلفا", 0.76),
        Triple("bot_2", "ربات بتا", 0.81),
        Triple("bot_3", "ربات گاما", 0.85)
    )

    fun selectBotCount(count: Int) {
        _uiState.update { it.copy(selectedBotCount = count.coerceIn(1, 3)) }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        soundManager.isMuted = nextMuted
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun setShowRules(show: Boolean) {
        _uiState.update { it.copy(showRulesDialog = show) }
    }

    fun backToSetup() {
        botTurnJob?.cancel()
        unoPenaltyJob?.cancel()
        _uiState.update {
            GameUiState(
                phase = GamePhase.SETUP,
                selectedBotCount = it.selectedBotCount,
                isMuted = it.isMuted
            )
        }
    }

    fun startNewGame(botCount: Int = _uiState.value.selectedBotCount) {
        botTurnJob?.cancel()
        unoPenaltyJob?.cancel()

        val clampedBots = botCount.coerceIn(1, 3)
        val deck = UnoEngine.createShuffledDeck()

        val players = mutableListOf<Player>()
        val humanHand = MutableList(7) { deck.removeAt(0) }
        players.add(
            Player(
                id = "human",
                name = "شما",
                isHuman = true,
                botAccuracy = 1.0,
                hand = sortHand(humanHand)
            )
        )

        for (i in 0 until clampedBots) {
            val (id, name, accuracy) = botProfiles[i]
            val botHand = MutableList(7) { deck.removeAt(0) }
            players.add(
                Player(
                    id = id,
                    name = name,
                    isHuman = false,
                    botAccuracy = accuracy,
                    hand = botHand
                )
            )
        }

        // Pick a clean starting number card (0..9) for the discard pile
        val startIndex = deck.indexOfFirst { !it.value.isAction }
        val firstDiscard = if (startIndex >= 0) deck.removeAt(startIndex) else deck.removeAt(0)

        soundManager.play(SoundEffect.CARD_FLIP)

        _uiState.update {
            GameUiState(
                phase = GamePhase.PLAYING,
                selectedBotCount = clampedBots,
                players = players,
                currentPlayerIndex = 0,
                drawPile = deck,
                discardPile = listOf(firstDiscard),
                activeColor = firstDiscard.color,
                isMuted = it.isMuted,
                banner = GameBanner("بازی شروع شد! نوبت شماست — یک کارت هم‌رنگ یا هم‌شماره انتخاب کنید.")
            )
        }
    }

    fun onHumanCardTapped(card: UnoCard) {
        val state = _uiState.value
        if (!state.isHumanTurn) return
        if (state.pendingMultiplication != null || state.pendingWildColor != null || state.drawnCardPrompt != null) return

        val top = state.topDiscard ?: return
        if (!card.canPlayOn(top, state.activeColor)) {
            _uiState.update {
                it.copy(banner = GameBanner("این کارت با رنگ یا عدد روی میز هماهنگ نیست!", isError = true))
            }
            return
        }

        val problem = UnoEngine.generateMultiplicationProblem()
        _uiState.update {
            it.copy(
                pendingMultiplication = PendingMultiplication(
                    card = card,
                    problem = problem,
                    fromDrawnCard = false
                )
            )
        }
    }

    fun onSubmitMultiplicationAnswer(rawInput: String) {
        val state = _uiState.value
        val pending = state.pendingMultiplication ?: return
        val normalized = UnoEngine.normalizeDigits(rawInput.trim())
        val parsed = normalized.toIntOrNull()

        if (parsed == null) {
            _uiState.update {
                it.copy(banner = GameBanner("لطفاً یک عدد معتبر وارد کنید.", isError = true))
            }
            return
        }

        handleMultiplicationResult(pending, parsed == pending.problem.answer)
    }

    fun onCancelMultiplication() {
        val state = _uiState.value
        val pending = state.pendingMultiplication ?: return
        handleMultiplicationResult(pending, isCorrect = false, cancelled = true)
    }

    private fun handleMultiplicationResult(
        pending: PendingMultiplication,
        isCorrect: Boolean,
        cancelled: Boolean = false
    ) {
        val state = _uiState.value
        val correctAnswerText = UnoEngine.toPersianDigits(pending.problem.answer)

        if (!isCorrect) {
            soundManager.play(SoundEffect.WRONG)
            val msg = if (cancelled) {
                "انصراف دادید! پاسخ درست $correctAnswerText بود. نوبت به نفر بعدی رسید."
            } else {
                "پاسخ درست $correctAnswerText بود! نوبت به نفر بعدی رسید."
            }
            _uiState.update {
                it.copy(
                    pendingMultiplication = null,
                    drawnCardPrompt = null,
                    totalQuestionsAnswered = it.totalQuestionsAnswered + 1,
                    banner = GameBanner(msg, isError = true)
                )
            }
            advanceTurn(steps = 1)
            return
        }

        soundManager.play(SoundEffect.CORRECT)
        _uiState.update {
            it.copy(
                pendingMultiplication = null,
                drawnCardPrompt = null,
                totalQuestionsAnswered = it.totalQuestionsAnswered + 1,
                correctAnswersCount = it.correctAnswersCount + 1
            )
        }

        if (pending.card.isWild) {
            _uiState.update {
                it.copy(pendingWildColor = PendingWildColor(pending.card))
            }
        } else {
            commitCardPlay(playerIndex = 0, card = pending.card, chosenWildColor = null)
        }
    }

    fun onWildColorSelected(color: CardColor) {
        val state = _uiState.value
        val pendingWild = state.pendingWildColor ?: return
        if (color == CardColor.WILD) return

        _uiState.update { it.copy(pendingWildColor = null) }
        commitCardPlay(playerIndex = 0, card = pendingWild.card, chosenWildColor = color)
    }

    fun onHumanDrawCard() {
        val state = _uiState.value
        if (!state.isHumanTurn) return
        if (state.hasDrawnThisTurn || state.pendingMultiplication != null || state.pendingWildColor != null || state.drawnCardPrompt != null) return

        val (drawnCards, updatedDrawPile, updatedDiscardPile) = drawCardsFromDeck(
            count = 1,
            drawPile = state.drawPile,
            discardPile = state.discardPile
        )
        if (drawnCards.isEmpty()) {
            _uiState.update { it.copy(banner = GameBanner("کارتی در دسته باقی نمانده است! نوبت رد شد.")) }
            advanceTurn(steps = 1)
            return
        }

        val drawnCard = drawnCards.first()
        soundManager.play(SoundEffect.CARD_FLIP)

        val updatedPlayers = state.players.mapIndexed { idx, player ->
            if (idx == 0) {
                player.copy(
                    hand = sortHand(player.hand + drawnCard),
                    hasCalledUno = false,
                    lastAction = "۱ کارت کشید"
                )
            } else {
                player
            }
        }

        val top = updatedDiscardPile.lastOrNull()
        val isPlayable = top != null && drawnCard.canPlayOn(top, state.activeColor)

        if (isPlayable) {
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    drawPile = updatedDrawPile,
                    discardPile = updatedDiscardPile,
                    hasDrawnThisTurn = true,
                    unoPenaltyActive = false,
                    drawnCardPrompt = DrawnCardPrompt(drawnCard),
                    banner = GameBanner("کارت ${drawnCard.describeFa()} را کشیدید! می‌توانید با حل ضرب آن را بازی کنید.")
                )
            }
            unoPenaltyJob?.cancel()
        } else {
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    drawPile = updatedDrawPile,
                    discardPile = updatedDiscardPile,
                    hasDrawnThisTurn = true,
                    unoPenaltyActive = false,
                    banner = GameBanner("کارت کشیده‌شده قابل بازی نیست؛ نوبت به نفر بعدی رسید.")
                )
            }
            unoPenaltyJob?.cancel()
            advanceTurn(steps = 1)
        }
    }

    fun onPlayDrawnCard() {
        val state = _uiState.value
        val prompt = state.drawnCardPrompt ?: return
        val problem = UnoEngine.generateMultiplicationProblem()
        _uiState.update {
            it.copy(
                drawnCardPrompt = null,
                pendingMultiplication = PendingMultiplication(
                    card = prompt.card,
                    problem = problem,
                    fromDrawnCard = true
                )
            )
        }
    }

    fun onPassAfterDraw() {
        val state = _uiState.value
        if (state.drawnCardPrompt == null) return
        _uiState.update {
            it.copy(
                drawnCardPrompt = null,
                banner = GameBanner("نوبت خود را رد کردید.")
            )
        }
        advanceTurn(steps = 1)
    }

    fun onHumanCallUno() {
        val state = _uiState.value
        val human = state.humanPlayer ?: return
        if (human.hand.size > 2 || state.phase != GamePhase.PLAYING) return

        unoPenaltyJob?.cancel()
        soundManager.play(SoundEffect.UNO_SHOUT)

        val updatedPlayers = state.players.map { player ->
            if (player.isHuman) player.copy(hasCalledUno = true) else player
        }
        _uiState.update {
            it.copy(
                players = updatedPlayers,
                unoPenaltyActive = false,
                banner = GameBanner("UNO! با موفقیت اعلام شد!", isSuccess = true)
            )
        }
    }

    private fun commitCardPlay(
        playerIndex: Int,
        card: UnoCard,
        chosenWildColor: CardColor?
    ) {
        val state = _uiState.value
        val actingPlayer = state.players.getOrNull(playerIndex) ?: return

        soundManager.play(SoundEffect.CARD_FLIP)

        val remainingHand = actingPlayer.hand.filterNot { it.id == card.id }
        val nextColor = if (card.isWild) (chosenWildColor ?: CardColor.RED) else card.color
        val newDiscardPile = state.discardPile + card

        var newDirection = state.direction
        var stepsToAdvance = 1
        var drawPenaltyCount = 0

        when (card.value) {
            CardValue.SKIP -> {
                stepsToAdvance = 2
            }
            CardValue.REVERSE -> {
                newDirection = state.direction.flipped()
                stepsToAdvance = if (state.players.size == 2) 2 else 1
            }
            CardValue.DRAW_TWO -> {
                drawPenaltyCount = 2
                stepsToAdvance = 2
            }
            CardValue.WILD_DRAW_FOUR -> {
                drawPenaltyCount = 4
                stepsToAdvance = 2
            }
            else -> Unit
        }

        val victimIndex = if (drawPenaltyCount > 0) {
            UnoEngine.nextPlayerIndex(playerIndex, state.players.size, newDirection, steps = 1)
        } else {
            -1
        }

        var workingDrawPile = state.drawPile
        var workingDiscardPile = newDiscardPile
        var penaltyCards = emptyList<UnoCard>()

        if (drawPenaltyCount > 0 && victimIndex >= 0) {
            val drawResult = drawCardsFromDeck(drawPenaltyCount, workingDrawPile, workingDiscardPile)
            penaltyCards = drawResult.first
            workingDrawPile = drawResult.second
            workingDiscardPile = drawResult.third
        }

        val actionSummary = buildActionSummary(actingPlayer, card, nextColor, state.players, victimIndex)

        val updatedPlayers = state.players.mapIndexed { idx, player ->
            when (idx) {
                playerIndex -> {
                    val sorted = if (player.isHuman) sortHand(remainingHand) else remainingHand
                    val keepUno = sorted.size == 1 && (player.hasCalledUno || !player.isHuman)
                    player.copy(
                        hand = sorted,
                        hasCalledUno = keepUno,
                        lastAction = card.describeFa()
                    )
                }
                victimIndex -> {
                    val newHand = player.hand + penaltyCards
                    player.copy(
                        hand = if (player.isHuman) sortHand(newHand) else newHand,
                        hasCalledUno = false,
                        lastAction = "+${UnoEngine.toPersianDigits(penaltyCards.size)} کارت جریمه"
                    )
                }
                else -> player
            }
        }

        val winner = updatedPlayers.firstOrNull { it.hand.isEmpty() }
        if (winner != null) {
            botTurnJob?.cancel()
            unoPenaltyJob?.cancel()
            soundManager.play(SoundEffect.WIN)
            _uiState.update {
                it.copy(
                    phase = GamePhase.GAME_OVER,
                    players = updatedPlayers,
                    drawPile = workingDrawPile,
                    discardPile = workingDiscardPile,
                    direction = newDirection,
                    activeColor = nextColor,
                    winner = winner,
                    unoPenaltyActive = false,
                    isBotThinking = false,
                    turnsPlayed = it.turnsPlayed + 1,
                    banner = GameBanner(
                        if (winner.isHuman) "تبریک! شما برنده بازی شدید!" else "${winner.name} برنده شد!",
                        isSuccess = winner.isHuman
                    )
                )
            }
            return
        }

        val humanNow = updatedPlayers.firstOrNull { it.isHuman }
        val shouldStartUnoTimer = playerIndex == 0 && humanNow != null && humanNow.hand.size == 1 && !humanNow.hasCalledUno

        if (humanNow != null && humanNow.hand.size == 1 && humanNow.hasCalledUno) {
            soundManager.play(SoundEffect.UNO_SHOUT)
        }

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                drawPile = workingDrawPile,
                discardPile = workingDiscardPile,
                direction = newDirection,
                activeColor = nextColor,
                unoPenaltyActive = shouldStartUnoTimer,
                turnsPlayed = it.turnsPlayed + 1,
                banner = GameBanner(actionSummary, isSuccess = playerIndex == 0)
            )
        }

        if (shouldStartUnoTimer) {
            startUnoPenaltyTimer()
        }

        val nextIdx = UnoEngine.nextPlayerIndex(playerIndex, updatedPlayers.size, newDirection, stepsToAdvance)
        setCurrentTurn(nextIdx)
    }

    private fun startUnoPenaltyTimer() {
        unoPenaltyJob?.cancel()
        unoPenaltyJob = viewModelScope.launch {
            delay(4000L)
            val state = _uiState.value
            if (state.phase != GamePhase.PLAYING) return@launch
            val human = state.humanPlayer ?: return@launch
            if (human.hand.size == 1 && !human.hasCalledUno) {
                val (penalty, updatedDraw, updatedDiscard) = drawCardsFromDeck(2, state.drawPile, state.discardPile)
                soundManager.play(SoundEffect.WRONG)
                val updatedPlayers = state.players.map { player ->
                    if (player.isHuman) {
                        player.copy(
                            hand = sortHand(player.hand + penalty),
                            hasCalledUno = false,
                            lastAction = "+۲ جریمه UNO"
                        )
                    } else player
                }
                _uiState.update {
                    it.copy(
                        players = updatedPlayers,
                        drawPile = updatedDraw,
                        discardPile = updatedDiscard,
                        unoPenaltyActive = false,
                        banner = GameBanner("فراموش کردید دکمه UNO را بزنید! ۲ کارت جریمه اضافه شد.", isError = true)
                    )
                }
            }
        }
    }

    private fun advanceTurn(steps: Int) {
        val state = _uiState.value
        val nextIdx = UnoEngine.nextPlayerIndex(
            currentIndex = state.currentPlayerIndex,
            playerCount = state.players.size,
            direction = state.direction,
            steps = steps
        )
        setCurrentTurn(nextIdx)
    }

    private fun setCurrentTurn(nextIndex: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING) return

        _uiState.update {
            it.copy(
                currentPlayerIndex = nextIndex,
                hasDrawnThisTurn = false,
                isBotThinking = state.players.getOrNull(nextIndex)?.isHuman == false
            )
        }

        val nextPlayer = _uiState.value.players.getOrNull(nextIndex)
        if (nextPlayer != null && !nextPlayer.isHuman) {
            scheduleBotTurn(nextIndex)
        }
    }

    private fun scheduleBotTurn(botIndex: Int) {
        botTurnJob?.cancel()
        botTurnJob = viewModelScope.launch {
            delay(1050L)
            val state = _uiState.value
            if (state.phase != GamePhase.PLAYING || state.currentPlayerIndex != botIndex) return@launch
            val bot = state.players.getOrNull(botIndex) ?: return@launch
            val top = state.topDiscard ?: return@launch

            var chosenCard = UnoEngine.chooseBotCard(bot.hand, top, state.activeColor)

            if (chosenCard == null) {
                val (drawn, updatedDraw, updatedDiscard) = drawCardsFromDeck(1, state.drawPile, state.discardPile)
                if (drawn.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isBotThinking = false,
                            banner = GameBanner("${bot.name} کارتی برای بازی نداشت و پاس داد.")
                        )
                    }
                    advanceTurn(steps = 1)
                    return@launch
                }

                val drawnCard = drawn.first()
                soundManager.play(SoundEffect.CARD_FLIP)
                val updatedPlayers = state.players.mapIndexed { idx, p ->
                    if (idx == botIndex) {
                        p.copy(hand = p.hand + drawnCard, hasCalledUno = false, lastAction = "۱ کارت کشید")
                    } else p
                }
                _uiState.update {
                    it.copy(
                        players = updatedPlayers,
                        drawPile = updatedDraw,
                        discardPile = updatedDiscard
                    )
                }

                if (drawnCard.canPlayOn(top, state.activeColor)) {
                    chosenCard = drawnCard
                    delay(550L)
                } else {
                    _uiState.update {
                        it.copy(
                            isBotThinking = false,
                            banner = GameBanner("${bot.name} یک کارت کشید اما نتوانست بازی کند.")
                        )
                    }
                    advanceTurn(steps = 1)
                    return@launch
                }
            }

            // Bot solves a multiplication problem with realistic accuracy (76%-85%)
            val solvedCorrectly = Random.nextDouble() < bot.botAccuracy
            if (!solvedCorrectly) {
                soundManager.play(SoundEffect.WRONG)
                val updatedPlayers = _uiState.value.players.mapIndexed { idx, p ->
                    if (idx == botIndex) p.copy(lastAction = "ضرب را اشتباه کرد") else p
                }
                _uiState.update {
                    it.copy(
                        players = updatedPlayers,
                        isBotThinking = false,
                        banner = GameBanner("${bot.name} در حل جدول ضرب اشتباه کرد و نوبتش سوخت!", isError = true)
                    )
                }
                advanceTurn(steps = 1)
                return@launch
            }

            val latestBot = _uiState.value.players.getOrNull(botIndex) ?: return@launch
            val wildColor = if (chosenCard.isWild) {
                UnoEngine.chooseBotWildColor(latestBot.hand.filterNot { it.id == chosenCard.id })
            } else {
                null
            }
            _uiState.update { it.copy(isBotThinking = false) }
            commitCardPlay(playerIndex = botIndex, card = chosenCard, chosenWildColor = wildColor)
        }
    }

    private fun drawCardsFromDeck(
        count: Int,
        drawPile: List<UnoCard>,
        discardPile: List<UnoCard>
    ): Triple<List<UnoCard>, List<UnoCard>, List<UnoCard>> {
        val currentDraw = drawPile.toMutableList()
        var currentDiscard = discardPile
        val drawn = mutableListOf<UnoCard>()

        repeat(count) {
            if (currentDraw.isEmpty() && currentDiscard.size > 1) {
                val top = currentDiscard.last()
                val recycled = currentDiscard.dropLast(1).shuffled()
                currentDraw.addAll(recycled)
                currentDiscard = listOf(top)
            }
            if (currentDraw.isNotEmpty()) {
                drawn.add(currentDraw.removeAt(0))
            }
        }
        return Triple(drawn, currentDraw, currentDiscard)
    }

    private fun buildActionSummary(
        actor: Player,
        card: UnoCard,
        nextColor: CardColor,
        players: List<Player>,
        victimIndex: Int
    ): String {
        val victimName = players.getOrNull(victimIndex)?.name ?: ""
        return when (card.value) {
            CardValue.SKIP -> "${actor.name} کارت رد نوبت (${card.color.faName}) بازی کرد!"
            CardValue.REVERSE -> "${actor.name} جهت بازی را تغییر داد!"
            CardValue.DRAW_TWO -> "${actor.name} کارت +۲ بازی کرد و $victimName ۲ کارت کشید!"
            CardValue.WILD -> "${actor.name} رنگ میز را به ${nextColor.faName} تغییر داد!"
            CardValue.WILD_DRAW_FOUR -> "${actor.name} کارت +۴ بازی کرد (رنگ ${nextColor.faName}) و $victimName ۴ کارت کشید!"
            else -> "${actor.name} کارت ${card.describeFa()} را بازی کرد."
        }
    }

    private fun sortHand(hand: List<UnoCard>): List<UnoCard> {
        return hand.sortedWith(compareBy<UnoCard> { it.color.ordinal }.thenBy { it.value.ordinal })
    }

    override fun onCleared() {
        super.onCleared()
        botTurnJob?.cancel()
        unoPenaltyJob?.cancel()
    }
}
