package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.UnoEngine
import com.example.model.CardColor
import com.example.model.CardValue
import com.example.model.UnoCard
import com.example.ui.components.UnoCardView
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.TableEmeraldDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnLight
import com.example.ui.theme.TextSecondaryOnDark

@Composable
fun SetupScreen(
    selectedBotCount: Int,
    isMuted: Boolean,
    onSelectBotCount: (Int) -> Unit,
    onStartGame: () -> Unit,
    onShowRules: () -> Unit,
    onToggleMute: () -> Unit
) {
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
                .alpha(0.65f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TableEmeraldDark.copy(alpha = 0.72f),
                            Color.Transparent,
                            TableEmeraldDark.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceCardDark.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "جدول ضرب ۱ تا ۱۰",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceCardDark.copy(alpha = 0.8f))
                        .testTag("setup_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) "فعال کردن صدا" else "بی‌صدا کردن",
                        tint = TextOnDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fanned decorative UNO cards hero
            Box(
                modifier = Modifier
                    .height(145.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                UnoCardView(
                    card = UnoCard("hero_1", CardColor.BLUE, CardValue.SEVEN),
                    cardWidth = 74.dp,
                    cardHeight = 108.dp,
                    modifier = Modifier
                        .offset(x = (-54).dp, y = 10.dp)
                        .rotate(-14f)
                )
                UnoCardView(
                    card = UnoCard("hero_2", CardColor.YELLOW, CardValue.DRAW_TWO),
                    cardWidth = 74.dp,
                    cardHeight = 108.dp,
                    modifier = Modifier
                        .offset(x = 54.dp, y = 10.dp)
                        .rotate(14f)
                )
                UnoCardView(
                    card = UnoCard("hero_3", CardColor.RED, CardValue.WILD),
                    cardWidth = 82.dp,
                    cardHeight = 120.dp,
                    isPlayable = true,
                    elevatedWhenPlayable = false
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "اونو ضرب",
                style = MaterialTheme.typography.displaySmall,
                color = GoldAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "هر کارت را با حل یک ضرب ۱ تا ۱۰ بازی کن و ربات‌ها را شکست بده!",
                style = MaterialTheme.typography.bodyLarge,
                color = TextOnDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Opponent count selector panel
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceCardDark.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تعداد حریف‌های ربات را انتخاب کنید",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextOnDark
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val options = listOf(
                        Triple(1, "۱ ربات", "دو نفره (۱ در برابر ۱)"),
                        Triple(2, "۲ ربات", "میز ۳ نفره"),
                        Triple(3, "۳ ربات", "میز ۴ نفره کلاسیک")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.forEach { (count, title, subtitle) ->
                            val selected = selectedBotCount == count
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectBotCount(count) }
                                    .testTag("bot_count_$count"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) GoldAccent.copy(alpha = 0.16f) else SurfaceElevatedDark,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) GoldAccent else Color.White.copy(alpha = 0.1f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SmartToy,
                                            contentDescription = null,
                                            tint = if (selected) GoldAccent else TextSecondaryOnDark
                                        )
                                        Column {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) GoldAccent else TextOnDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondaryOnDark
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${UnoEngine.toPersianDigits(count + 1)} بازیکن",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) GoldAccent else TextSecondaryOnDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onStartGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = TextOnLight
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_game_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "شروع بازی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onShowRules,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "آموزش قوانین و چالش ضرب",
                            color = GoldAccent,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
