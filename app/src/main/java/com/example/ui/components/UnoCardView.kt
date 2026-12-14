package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardColor
import com.example.model.CardValue
import com.example.model.UnoCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.UnoBlue
import com.example.ui.theme.UnoBlueDark
import com.example.ui.theme.UnoGreen
import com.example.ui.theme.UnoGreenDark
import com.example.ui.theme.UnoRed
import com.example.ui.theme.UnoRedDark
import com.example.ui.theme.UnoWildAccent
import com.example.ui.theme.UnoWildDark
import com.example.ui.theme.UnoYellow
import com.example.ui.theme.UnoYellowDark

fun CardColor.toPrimaryColor(): Color = when (this) {
    CardColor.RED -> UnoRed
    CardColor.BLUE -> UnoBlue
    CardColor.GREEN -> UnoGreen
    CardColor.YELLOW -> UnoYellow
    CardColor.WILD -> UnoWildDark
}

fun CardColor.toDeepColor(): Color = when (this) {
    CardColor.RED -> UnoRedDark
    CardColor.BLUE -> UnoBlueDark
    CardColor.GREEN -> UnoGreenDark
    CardColor.YELLOW -> UnoYellowDark
    CardColor.WILD -> UnoWildAccent
}

@Composable
fun UnoCardView(
    card: UnoCard,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 84.dp,
    cardHeight: Dp = 122.dp,
    isPlayable: Boolean = false,
    dimUnplayable: Boolean = false,
    elevatedWhenPlayable: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val liftOffset by animateDpAsState(
        targetValue = if (elevatedWhenPlayable && isPlayable) (-12).dp else 0.dp,
        animationSpec = spring(),
        label = "card_lift"
    )
    val borderColor by animateColorAsState(
        targetValue = if (elevatedWhenPlayable && isPlayable) GoldAccent else Color.White,
        label = "card_border"
    )
    val contentAlpha = if (dimUnplayable && !isPlayable) 0.56f else 1f
    val cornerSymbol = card.value.symbol
    val primaryColor = card.color.toPrimaryColor()
    val deepColor = card.color.toDeepColor()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            modifier = modifier
                .offset(y = liftOffset)
                .width(cardWidth)
                .height(cardHeight)
                .shadow(
                    elevation = if (isPlayable && elevatedWhenPlayable) 12.dp else 6.dp,
                    shape = RoundedCornerShape(14.dp)
                )
                .alpha(contentAlpha)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(onClick = onClick)
                    } else Modifier
                )
                .testTag("card_${card.id}")
                .semantics { contentDescription = card.describeFa() },
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(
                width = if (elevatedWhenPlayable && isPlayable) 2.5.dp else 1.5.dp,
                color = borderColor
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(primaryColor, deepColor),
                            start = Offset.Zero,
                            end = Offset(220f, 320f)
                        )
                    )
            ) {
                // Tilted decorative center oval
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = cardWidth * 0.72f, height = cardHeight * 0.54f)
                        .rotate(-22f)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.White.copy(alpha = if (card.isWild) 0.14f else 0.22f))
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                )

                // Top-left corner index
                Text(
                    text = cornerSymbol,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (cardWidth < 72.dp) 12.sp else 14.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )

                // Bottom-right corner index
                Text(
                    text = cornerSymbol,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (cardWidth < 72.dp) 12.sp else 14.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .rotate(180f)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )

                // Center graphic or symbol
                if (card.isWild) {
                    WildCenterEmblem(
                        isPlusFour = card.value == CardValue.WILD_DRAW_FOUR,
                        size = cardWidth * 0.56f,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = cornerSymbol,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (cardWidth < 72.dp) 22.sp else 30.sp
                        )
                        if (card.value == CardValue.SIX || card.value == CardValue.NINE) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(2.5.dp)
                                    .background(Color.White, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WildCenterEmblem(
    isPlusFour: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcSize = Size(this.size.width, this.size.height)
            drawArc(color = UnoRed, startAngle = 180f, sweepAngle = 90f, useCenter = true, size = arcSize)
            drawArc(color = UnoBlue, startAngle = 270f, sweepAngle = 90f, useCenter = true, size = arcSize)
            drawArc(color = UnoYellow, startAngle = 0f, sweepAngle = 90f, useCenter = true, size = arcSize)
            drawArc(color = UnoGreen, startAngle = 90f, sweepAngle = 90f, useCenter = true, size = arcSize)
            drawCircle(color = Color.White, style = Stroke(width = 3.dp.toPx()))
        }
        if (isPlusFour) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "+4",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun UnoCardBackView(
    modifier: Modifier = Modifier,
    cardWidth: Dp = 76.dp,
    cardHeight: Dp = 110.dp,
    label: String? = "×",
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .shadow(8.dp, RoundedCornerShape(14.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF192436), Color(0xFF0D131F))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = cardWidth * 0.7f, height = cardHeight * 0.5f)
                    .rotate(-22f)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(UnoRed)
                    .border(2.dp, GoldAccent, RoundedCornerShape(percent = 50))
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
