package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComparisonItem
import com.example.model.QuizResult
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoSpeechBubble
import com.example.ui.components.WhiteCapsuleButton
import com.example.ui.components.YellowCapsuleButton
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors

@Composable
fun ResultScreen(
    result: QuizResult?,
    comparison: ComparisonItem?,
    studentName: String,
    onRetryQuiz: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    val context = LocalContext.current

    if (result == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.bg),
            contentAlignment = Alignment.Center,
        ) {
            MezoCapsuleButton(onClick = onBackToHome) {
                Text(stringResource(id = R.string.back_to_home), fontWeight = FontWeight.ExtraBold)
            }
        }
        return
    }

    val mood = when {
        result.isFullMastery -> MezoMood.HAPPY
        result.mistakes.size > 2 -> MezoMood.SAD
        else -> MezoMood.WOW
    }
    val bubbleText = if (result.isFullMastery) {
        val prefix = if (studentName.isNotBlank()) "$studentName، " else ""
        "${prefix}ميّزت كل حاجة صح! جامد!"
    } else {
        "قريب! بص على الغلطات وجرّب تاني."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MezoSpeechBubble(
                mood = mood,
                text = bubbleText,
            )

            // 2-Column Score & Points Card
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = palette.card,
                shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "النتيجة",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mute,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${result.correctCount}/${result.totalCards}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                            color = palette.ink,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("earned_points_text"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "نقاط",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mute,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "+${result.totalEarnedPoints}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                            color = palette.ink,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            // Mistakes Review Box (.bad)
            if (result.mistakes.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = palette.yellowSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "انتبه:",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.ink,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        result.mistakes.forEach { mistake ->
                            Text(
                                text = buildAnnotatedString {
                                    append("• «${mistake.cardText}» بتتبع ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                                        append(mistake.correctConceptName)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Horizontal Side-by-Side Concept Review Columns (.two .col)
            if (comparison != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ReviewConceptColumn(
                        title = comparison.conceptOneName,
                        traits = comparison.conceptOneTraits,
                        headerColor = BrandLilac,
                        bodyColor = palette.lilacSoft,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    ReviewConceptColumn(
                        title = comparison.conceptTwoName,
                        traits = comparison.conceptTwoTraits,
                        headerColor = BrandYellow,
                        bodyColor = palette.yellowSoft,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }

            // Bottom 2-Column Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (result.isFullMastery) {
                    WhiteCapsuleButton(
                        onClick = {
                            val shareText = "جبت ${result.correctCount}/${result.totalCards} في «${result.comparisonTitle}» على تطبيق ميزو!"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "شارك إنجازك"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_achievement_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(id = R.string.share_achievement),
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                } else {
                    YellowCapsuleButton(
                        onClick = onRetryQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("retry_quiz_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(id = R.string.retry_quiz),
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                MezoCapsuleButton(
                    onClick = onBackToHome,
                    containerColor = BrandLilac,
                    contentColor = BrandCharcoal,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(id = R.string.back_to_home),
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewConceptColumn(
    title: String,
    traits: List<String>,
    headerColor: Color,
    bodyColor: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = bodyColor,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrandCharcoal,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                traits.forEach { trait ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.card,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = trait,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }
    }
}
