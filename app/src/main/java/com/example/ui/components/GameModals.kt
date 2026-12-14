package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.UnoEngine
import com.example.model.CardColor
import com.example.model.DrawnCardPrompt
import com.example.model.PendingMultiplication
import com.example.model.Player
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnLight
import com.example.ui.theme.TextSecondaryOnDark

@Composable
fun MultiplicationChallengeDialog(
    pending: PendingMultiplication,
    onSubmitAnswer: (String) -> Unit,
    onCancel: () -> Unit
) {
    var answerText by remember(pending.problem) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(pending.problem) {
        runCatching { focusRequester.requestFocus() }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardDark,
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.65f)),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = null,
                        tint = GoldAccent
                    )
                    Text(
                        text = "چالش ضرب برای بازی کارت",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldAccent
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevatedDark)
                        .padding(12.dp)
                ) {
                    UnoCardView(
                        card = pending.card,
                        cardWidth = 54.dp,
                        cardHeight = 78.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "کارت انتخابی: ${pending.card.describeFa()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextOnDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "پاسخ درست را بنویسید یا از گزینه‌ها انتخاب کنید تا کارت بازی شود.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryOnDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Math equation forced LTR so "7 × 8 = ?" stays properly ordered
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A1B16))
                            .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${pending.problem.a} × ${pending.problem.b} = ?",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextOnDark,
                            modifier = Modifier.testTag("multiplication_question_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = answerText,
                    onValueChange = { input ->
                        if (input.length <= 4) answerText = input
                    },
                    singleLine = true,
                    label = { Text("پاسخ شما (با کلید Enter هم ثبت می‌شود)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (answerText.isNotBlank()) onSubmitAnswer(answerText)
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = TextSecondaryOnDark.copy(alpha = 0.5f),
                        focusedTextColor = TextOnDark,
                        unfocusedTextColor = TextOnDark,
                        focusedLabelColor = GoldAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("multiplication_answer_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Optional quick-tap choices (2x2 grid)
                Text(
                    text = "یا انتخاب سریع:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondaryOnDark,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val chunkedChoices = pending.problem.choices.chunked(2)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    chunkedChoices.forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { option ->
                                OutlinedButton(
                                    onClick = { onSubmitAnswer(option.toString()) },
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("quick_choice_$option")
                                ) {
                                    Text(
                                        text = UnoEngine.toPersianDigits(option),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_multiplication_button")
                    ) {
                        Text(
                            text = "انصراف (رد نوبت)",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = { onSubmitAnswer(answerText) },
                        enabled = answerText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = TextOnLight
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("submit_answer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت پاسخ", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun WildColorPickerDialog(
    onSelectColor: (CardColor) -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardDark,
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = GoldAccent)
                    Text(
                        text = "انتخاب رنگ میز",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldAccent
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "رنگ بعدی بازی را مشخص کنید:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryOnDark
                )
                Spacer(modifier = Modifier.height(16.dp))

                val rows = CardColor.playableColors.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowColors ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowColors.forEach { color ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectColor(color) }
                                        .testTag("pick_color_${color.name.lowercase()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = color.toPrimaryColor(),
                                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = color.faName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawnCardActionDialog(
    prompt: DrawnCardPrompt,
    onPlayCard: () -> Unit,
    onPass: () -> Unit
) {
    Dialog(
        onDismissRequest = onPass,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardDark,
            border = BorderStroke(1.5.dp, SuccessGreen.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "کارت قابل بازی کشیدید!",
                    style = MaterialTheme.typography.titleLarge,
                    color = SuccessGreen
                )
                Spacer(modifier = Modifier.height(12.dp))
                UnoCardView(card = prompt.card)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "می‌خواهید کارت ${prompt.card.describeFa()} را بازی کنید (نیازمند حل ضرب) یا نوبت را پاس بدهید؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryOnDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onPass,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pass_turn_button")
                    ) {
                        Text("پاس دادن نوبت", color = TextOnDark)
                    }
                    Button(
                        onClick = onPlayCard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = TextOnLight
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("play_drawn_card_button")
                    ) {
                        Text("بازی کردن کارت", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardDark,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "قوانین بازی اونو ضرب",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldAccent
                )
                Spacer(modifier = Modifier.height(12.dp))

                val rules = listOf(
                    "۱. شروع بازی: هر بازیکن ۷ کارت می‌گیرد و یک کارت روی میز قرار می‌گیرد.",
                    "۲. هماهنگی کارت‌ها: کارت شما باید با رنگ یا عدد/نماد کارت روی میز یکی باشد (یا کارت چندرنگ بازی کنید).",
                    "۳. قانون جدول ضرب: هر بار که کارتی انتخاب می‌کنید، یک سؤال ضرب از ۱ تا ۱۰ نمایش داده می‌شود. اگر درست جواب دهید کارت بازی می‌شود؛ اگر اشتباه کنید یا انصراف دهید کارت در دست شما می‌ماند و نوبت به نفر بعدی می‌رسد!",
                    "۴. کارت‌های ویژه: رد نوبت (⊘)، تغییر جهت (⇄ — در بازی ۲ نفره مثل رد نوبت عمل می‌کند)، کارت +۲، تغییر رنگ (★) و کارت +۴.",
                    "۵. کشیدن کارت: اگر کارت مناسبی ندارید یک کارت از دسته بکشید. اگر قابل بازی باشد می‌توانید با حل ضرب همان لحظه بازی کنید یا نوبت را رد کنید.",
                    "۶. اعلام UNO!: وقتی فقط ۱ کارت برایتان می‌ماند (یا هنگام داشتن ۲ کارت قبل از بازی)، سریع دکمه UNO! را بزنید؛ وگرنه ۲ کارت جریمه می‌شوید!"
                )
                rules.forEach { rule ->
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextOnDark,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = TextOnLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("متوجه شدم", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameOverDialog(
    winner: Player,
    totalQuestions: Int,
    correctAnswers: Int,
    turnsPlayed: Int,
    onPlayAgain: () -> Unit,
    onBackToSetup: () -> Unit
) {
    val accuracy = if (totalQuestions > 0) (correctAnswers * 100) / totalQuestions else 100
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = SurfaceCardDark,
            border = BorderStroke(2.dp, if (winner.isHuman) GoldAccent else MaterialTheme.colorScheme.error)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            if (winner.isHuman) GoldAccent.copy(alpha = 0.18f)
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (winner.isHuman) GoldAccent else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (winner.isHuman) "شما برنده شدید!" else "${winner.name} برنده این دور شد!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (winner.isHuman) GoldAccent else TextOnDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (winner.isHuman) "عالی بود! هم مهارت کارت‌بازی و هم جدول ضربت فوق‌العاده بود."
                    else "دست خیلی خوبی بود! برای دور بعدی آماده‌اید؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryOnDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevatedDark)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatCell(
                        label = "پاسخ درست",
                        value = "${UnoEngine.toPersianDigits(correctAnswers)} از ${UnoEngine.toPersianDigits(totalQuestions)}"
                    )
                    StatCell(
                        label = "دقت ضرب",
                        value = "${UnoEngine.toPersianDigits(accuracy)}٪"
                    )
                    StatCell(
                        label = "تعداد حرکت",
                        value = UnoEngine.toPersianDigits(turnsPlayed)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = TextOnLight),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("play_again_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("بازی دوباره", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onBackToSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("back_to_setup_button")
                ) {
                    Text("تغییر تعداد ربات‌ها", color = TextSecondaryOnDark)
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = GoldAccent,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryOnDark
        )
    }
}
