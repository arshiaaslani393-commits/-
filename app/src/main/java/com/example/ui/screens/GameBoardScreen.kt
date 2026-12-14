package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.UnoEngine
import com.example.model.GameUiState
import com.example.model.PlayDirection
import com.example.model.Player
import com.example.model.UnoCard
import com.example.ui.components.UnoCardBackView
import com.example.ui.components.UnoCardView
import com.example.ui.components.toPrimaryColor
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.TableEmeraldDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnLight
import com.example.ui.theme.TextSecondaryOnDark
import com.example.ui.theme.UnoRed

@Composable
fun GameBoardScreen(
    uiState: GameUiState,
    onCardTapped: (UnoCard) -> Unit,
    onDrawCard: () -> Unit,
    onCallUno: () -> Unit,
    onShowRules: () -> Unit,
    onToggleMute: () -> Unit,
    onBackToSetup: () -> Unit
) {
    val human = uiState.humanPlayer
    val bots = uiState.players.filter { !it.isHuman }
    val topDiscard = uiState.topDiscard
    val previousDiscard = uiState.discardPile.dropLast(1).lastOrNull()
    val hasPlayableCard = topDiscard != null && human != null &&
        human.hand.any { it.canPlayOn(topDiscard, uiState.activeColor) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TableEmeraldDark)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_table_felt_1796661147881),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.75f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TableEmeraldDark.copy(alpha = 0.65f),
                            Color.Transparent,
                            TableEmeraldDark.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompactHeight = maxHeight < 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top App Bar
                TopGameBar(
                    isMuted = uiState.isMuted,
                    correctCount = uiState.correctAnswersCount,
                    totalCount = uiState.totalQuestionsAnswered,
                    onBack = onBackToSetup,
                    onToggleMute = onToggleMute,
                    onShowRules = onShowRules
                )

                // Opponent Bots Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    bots.forEach { bot ->
                        val isBotTurn = uiState.players.getOrNull(uiState.currentPlayerIndex)?.id == bot.id
                        OpponentSeatCard(
                            player = bot,
                            isCurrentTurn = isBotTurn,
                            isThinking = isBotTurn && uiState.isBotThinking,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Live Game Banner
                AnimatedVisibility(visible = uiState.banner != null) {
                    uiState.banner?.let { banner ->
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                banner.isError -> ErrorCoral.copy(alpha = 0.22f)
                                banner.isSuccess -> SuccessGreen.copy(alpha = 0.22f)
                                else -> SurfaceCardDark.copy(alpha = 0.88f)
                            },
                            label = "banner_bg"
                        )
                        val borderColor = when {
                            banner.isError -> ErrorCoral.copy(alpha = 0.8f)
                            banner.isSuccess -> SuccessGreen.copy(alpha = 0.8f)
                            else -> GoldAccent.copy(alpha = 0.4f)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("game_status_banner")
                        ) {
                            Text(
                                text = banner.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnDark,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Center Table Arena: Active Color + Direction + Draw/Discard Piles
                CenterTableArena(
                    uiState = uiState,
                    previousDiscard = previousDiscard,
                    shouldPulseDraw = uiState.isHumanTurn && !hasPlayableCard && !uiState.hasDrawnThisTurn,
                    compact = isCompactHeight,
                    onDrawClick = onDrawCard
                )

                // Human Turn Controls + Hand
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HumanActionRow(
                        uiState = uiState,
                        hasPlayableCard = hasPlayableCard,
                        onDrawCard = onDrawCard,
                        onCallUno = onCallUno
                    )

                    if (human != null) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 130.dp else 144.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy((-14).dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            items(items = human.hand, key = { it.id }) { card ->
                                val canPlay = uiState.isHumanTurn &&
                                    topDiscard != null &&
                                    card.canPlayOn(topDiscard, uiState.activeColor)
                                UnoCardView(
                                    card = card,
                                    cardWidth = if (isCompactHeight) 74.dp else 82.dp,
                                    cardHeight = if (isCompactHeight) 108.dp else 120.dp,
                                    isPlayable = canPlay,
                                    dimUnplayable = uiState.isHumanTurn,
                                    elevatedWhenPlayable = uiState.isHumanTurn,
                                    onClick = { onCardTapped(card) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopGameBar(
    isMuted: Boolean,
    correctCount: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(SurfaceCardDark.copy(alpha = 0.8f))
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "بازگشت به منو",
                tint = TextOnDark
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = SurfaceCardDark.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اونو ضرب",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldAccent
                )
                if (totalCount > 0) {
                    Text(
                        text = "• ضرب درست: ${UnoEngine.toPersianDigits(correctCount)}/${UnoEngine.toPersianDigits(totalCount)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondaryOnDark
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onShowRules,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SurfaceCardDark.copy(alpha = 0.8f))
                    .testTag("board_rules_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "قوانین بازی",
                    tint = TextOnDark
                )
            }
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SurfaceCardDark.copy(alpha = 0.8f))
                    .testTag("mute_toggle_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "وصل صدا" else "قطع صدا",
                    tint = TextOnDark
                )
            }
        }
    }
}

@Composable
private fun OpponentSeatCard(
    player: Player,
    isCurrentTurn: Boolean,
    isThinking: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isCurrentTurn) GoldAccent else Color.White.copy(alpha = 0.14f),
        label = "opponent_border"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrentTurn) SurfaceElevatedDark else SurfaceCardDark.copy(alpha = 0.88f),
        border = BorderStroke(if (isCurrentTurn) 2.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SmartToy,
                    contentDescription = null,
                    tint = if (isCurrentTurn) GoldAccent else TextSecondaryOnDark,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCurrentTurn) GoldAccent else TextOnDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = "${UnoEngine.toPersianDigits(player.hand.size)} کارت",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextOnDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (player.hand.size == 1) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = UnoRed
                    ) {
                        Text(
                            text = "UNO!",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            val statusText = when {
                isThinking -> "در حال حل ضرب..."
                player.lastAction.isNotBlank() -> player.lastAction
                else -> "آماده"
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isThinking) GoldAccent else TextSecondaryOnDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CenterTableArena(
    uiState: GameUiState,
    previousDiscard: UnoCard?,
    shouldPulseDraw: Boolean,
    compact: Boolean,
    onDrawClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "draw_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (shouldPulseDraw) 1.07f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active Color & Direction Pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceCardDark.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, uiState.activeColor.toPrimaryColor())
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(uiState.activeColor.toPrimaryColor())
                            .border(1.dp, Color.White, CircleShape)
                    )
                    Text(
                        text = "رنگ فعال: ${uiState.activeColor.faName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextOnDark
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceCardDark.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.direction == PlayDirection.CLOCKWISE)
                            Icons.Rounded.RotateRight else Icons.Rounded.RotateLeft,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiState.direction.faLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent
                    )
                }
            }
        }

        // Draw Pile + Discard Pile
        Row(
            horizontalArrangement = Arrangement.spacedBy(26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    UnoCardBackView(
                        cardWidth = if (compact) 72.dp else 82.dp,
                        cardHeight = if (compact) 104.dp else 118.dp,
                        modifier = Modifier
                            .offset(x = (-3).dp, y = 3.dp)
                            .alpha(0.7f)
                    )
                    UnoCardBackView(
                        cardWidth = if (compact) 72.dp else 82.dp,
                        cardHeight = if (compact) 104.dp else 118.dp,
                        label = "+۱",
                        onClick = if (uiState.isHumanTurn) onDrawClick else null,
                        modifier = Modifier
                            .scale(pulseScale)
                            .testTag("draw_pile_button")
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "دسته (${UnoEngine.toPersianDigits(uiState.drawPile.size)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (shouldPulseDraw) GoldAccent else TextSecondaryOnDark
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    if (previousDiscard != null) {
                        UnoCardView(
                            card = previousDiscard,
                            cardWidth = if (compact) 74.dp else 84.dp,
                            cardHeight = if (compact) 108.dp else 122.dp,
                            modifier = Modifier
                                .rotate(-9f)
                                .alpha(0.75f)
                        )
                    }
                    uiState.topDiscard?.let { top ->
                        AnimatedContent(targetState = top, label = "discard_anim") { card ->
                            UnoCardView(
                                card = card,
                                cardWidth = if (compact) 78.dp else 88.dp,
                                cardHeight = if (compact) 114.dp else 128.dp,
                                modifier = Modifier.rotate(3f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "کارت روی میز",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryOnDark
                )
            }
        }
    }
}

@Composable
private fun HumanActionRow(
    uiState: GameUiState,
    hasPlayableCard: Boolean,
    onDrawCard: () -> Unit,
    onCallUno: () -> Unit
) {
    val human = uiState.humanPlayer
    val handSize = human?.hand?.size ?: 0
    val canCallUno = handSize in 1..2 && human?.hasCalledUno == false
    val urgentUno = uiState.unoPenaltyActive || (handSize == 1 && human?.hasCalledUno == false)

    val infinite = rememberInfiniteTransition(label = "uno_pulse")
    val unoScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (urgentUno) 1.09f else 1f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "uno_scale"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Turn badge
        Surface(
            shape = RoundedCornerShape(50),
            color = if (uiState.isHumanTurn) GoldAccent.copy(alpha = 0.2f) else SurfaceCardDark.copy(alpha = 0.85f),
            border = BorderStroke(
                1.dp,
                if (uiState.isHumanTurn) GoldAccent else Color.White.copy(alpha = 0.15f)
            )
        ) {
            Text(
                text = if (uiState.isHumanTurn) {
                    if (hasPlayableCard) "نوبت شما: یک کارت انتخاب کنید" else "نوبت شما: کارت بکشید"
                } else {
                    "نوبت ${uiState.players.getOrNull(uiState.currentPlayerIndex)?.name ?: "..."}"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (uiState.isHumanTurn) GoldAccent else TextSecondaryOnDark,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onDrawCard,
                enabled = uiState.isHumanTurn && !uiState.hasDrawnThisTurn,
                border = BorderStroke(
                    1.dp,
                    if (uiState.isHumanTurn && !hasPlayableCard) GoldAccent else Color.White.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("draw_card_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Style,
                    contentDescription = null,
                    tint = if (uiState.isHumanTurn) GoldAccent else TextSecondaryOnDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "کشیدن کارت",
                    color = if (uiState.isHumanTurn) TextOnDark else TextSecondaryOnDark,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = onCallUno,
                enabled = canCallUno,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (urgentUno) UnoRed else GoldAccent,
                    contentColor = if (urgentUno) Color.White else TextOnLight,
                    disabledContainerColor = SurfaceCardDark.copy(alpha = 0.6f),
                    disabledContentColor = TextSecondaryOnDark.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .scale(unoScale)
                    .height(48.dp)
                    .testTag("uno_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (human?.hasCalledUno == true && handSize <= 2) "UNO!" else "UNO!",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
