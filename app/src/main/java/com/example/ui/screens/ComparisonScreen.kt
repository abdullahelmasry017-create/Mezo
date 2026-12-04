package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComparisonItem
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoCircleIconButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoTile
import com.example.ui.components.MezoWordmark
import com.example.ui.components.WhiteCapsuleButton
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors

private enum class FlashcardDeckMode {
    CONCEPT_ONE,
    CONCEPT_TWO,
    ESSENTIAL_KEY,
}

private data class FlashcardItem(
    val conceptName: String,
    val bodyText: String,
    val topLabel: String,
    val isEssentialKey: Boolean,
    val bgColor: Color,
    val contentColor: Color,
)

@Composable
fun ComparisonScreen(
    comparison: ComparisonItem?,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
    onStartQuiz: (ComparisonItem) -> Unit,
    onDeleteComparison: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    val density = LocalDensity.current

    if (comparison == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.bg),
            contentAlignment = Alignment.Center,
        ) {
            Text("لم يتم العثور على المقارنة المطلوبة.", color = palette.ink)
        }
        return
    }

    var activeMode by remember(comparison.id) { mutableStateOf(FlashcardDeckMode.CONCEPT_ONE) }
    var currentIndex by remember(comparison.id) { mutableIntStateOf(0) }
    var isFlipped by remember(comparison.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val deckCards = remember(
        comparison.id,
        comparison.conceptOneTraits,
        comparison.conceptTwoTraits,
        comparison.essentialDifference,
        activeMode,
    ) {
        when (activeMode) {
            FlashcardDeckMode.CONCEPT_ONE -> comparison.conceptOneTraits.mapIndexed { idx, trait ->
                FlashcardItem(
                    conceptName = comparison.conceptOneName,
                    bodyText = trait,
                    topLabel = "التعريف الأول · ${idx + 1}/${comparison.conceptOneTraits.size}",
                    isEssentialKey = false,
                    bgColor = BrandLilac,
                    contentColor = BrandCharcoal,
                )
            }
            FlashcardDeckMode.CONCEPT_TWO -> comparison.conceptTwoTraits.mapIndexed { idx, trait ->
                FlashcardItem(
                    conceptName = comparison.conceptTwoName,
                    bodyText = trait,
                    topLabel = "التعريف الثاني · ${idx + 1}/${comparison.conceptTwoTraits.size}",
                    isEssentialKey = false,
                    bgColor = BrandYellow,
                    contentColor = BrandCharcoal,
                )
            }
            FlashcardDeckMode.ESSENTIAL_KEY -> listOf(
                FlashcardItem(
                    conceptName = "الفارق الجوهري",
                    bodyText = comparison.essentialDifference,
                    topLabel = "الفارق الجوهري",
                    isEssentialKey = true,
                    bgColor = BrandCharcoal,
                    contentColor = BrandYellow,
                ),
            )
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (deckCards.size - 1).coerceAtLeast(0))
    val currentCard = deckCards[safeIndex]
    val hasPrev = safeIndex > 0
    val hasNext = safeIndex < deckCards.size - 1

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "flashcardFlip",
    )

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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header: Back | MezoWordmark | Delete + Home inside the comparison screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MezoCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    onClick = onBack,
                    testTag = "comparison_back_button",
                )

                MezoWordmark(height = 28.dp, color = palette.ink)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MezoCircleIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = "حذف المقارنة",
                        onClick = { showDeleteConfirm = true },
                        testTag = "delete_comparison_${comparison.id}",
                    )
                    MezoCircleIconButton(
                        icon = Icons.Rounded.Home,
                        contentDescription = "الرئيسية",
                        onClick = onBackToHome,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = comparison.title,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.ink,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Dedicated buttons: Concept 1 cards, Concept 2 cards, and Essential Difference button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DeckSelectorButton(
                    label = comparison.conceptOneName,
                    icon = Icons.Rounded.Style,
                    selected = activeMode == FlashcardDeckMode.CONCEPT_ONE,
                    selectedColor = BrandLilac,
                    selectedContentColor = BrandCharcoal,
                    onClick = {
                        activeMode = FlashcardDeckMode.CONCEPT_ONE
                        currentIndex = 0
                        isFlipped = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deck_concept_one_button"),
                )
                DeckSelectorButton(
                    label = comparison.conceptTwoName,
                    icon = Icons.Rounded.Style,
                    selected = activeMode == FlashcardDeckMode.CONCEPT_TWO,
                    selectedColor = BrandYellow,
                    selectedContentColor = BrandCharcoal,
                    onClick = {
                        activeMode = FlashcardDeckMode.CONCEPT_TWO
                        currentIndex = 0
                        isFlipped = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deck_concept_two_button"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            DeckSelectorButton(
                label = stringResource(id = R.string.essential_difference),
                icon = Icons.Rounded.Key,
                selected = activeMode == FlashcardDeckMode.ESSENTIAL_KEY,
                selectedColor = BrandCharcoal,
                selectedContentColor = BrandYellow,
                onClick = {
                    activeMode = FlashcardDeckMode.ESSENTIAL_KEY
                    currentIndex = 0
                    isFlipped = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deck_essential_diff_button"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive 3D Flipping Flashcard
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = currentCard.bgColor,
                shadowElevation = if (palette.isDark) 0.dp else 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density.density
                    }
                    .clip(RoundedCornerShape(36.dp))
                    .clickable { isFlipped = !isFlipped }
                    .testTag("flashcard_container"),
            ) {
                if (rotation <= 90f) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (currentCard.isEssentialKey) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = currentCard.contentColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = currentCard.topLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = currentCard.contentColor.copy(alpha = 0.72f),
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val titleFontSize = when {
                            currentCard.conceptName.length >= 16 -> 22.sp
                            currentCard.conceptName.length >= 11 -> 25.sp
                            else -> 28.sp
                        }
                        Text(
                            text = currentCard.conceptName,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = titleFontSize,
                                lineHeight = titleFontSize * 1.35f,
                                letterSpacing = 0.sp,
                            ),
                            color = currentCard.contentColor,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = currentCard.contentColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = "اضغط لقلب البطاقة",
                                style = MaterialTheme.typography.labelMedium,
                                color = currentCard.contentColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = currentCard.conceptName,
                            style = MaterialTheme.typography.labelMedium,
                            color = currentCard.contentColor.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Bold,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentCard.bodyText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                lineHeight = 34.sp,
                            ),
                            color = currentCard.contentColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            if (deckCards.size > 1) {
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MezoCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "السابق",
                        enabled = hasPrev,
                        onClick = {
                            if (hasPrev) {
                                currentIndex = safeIndex - 1
                                isFlipped = false
                            }
                        },
                        testTag = "flashcard_prev_button",
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        deckCards.indices.forEach { idx ->
                            val active = idx == safeIndex
                            val dotWidth by animateDpAsState(
                                targetValue = if (active) 22.dp else 8.dp,
                                label = "dotWidth",
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (active) BrandLilac else palette.mute.copy(alpha = 0.35f),
                                label = "dotColor",
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                        }
                    }

                    MezoCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "التالي",
                        enabled = hasNext,
                        onClick = {
                            if (hasNext) {
                                currentIndex = safeIndex + 1
                                isFlipped = false
                            }
                        },
                        testTag = "flashcard_next_button",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            MezoCapsuleButton(
                onClick = { onStartQuiz(comparison) },
                containerColor = BrandLilac,
                contentColor = BrandCharcoal,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_quiz_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Extension,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(id = R.string.test_yourself_now),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = palette.card,
            shape = RoundedCornerShape(32.dp),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MezoTile(mood = MezoMood.HAPPY, size = 72.dp)
                    Text(
                        text = "حذف المقارنة؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            text = {
                Text(
                    text = "«${comparison.title}» هتتشال من التطبيق. لو عايز ترجّعها استخدم «إعادة ضبط كل حاجة» من الإعدادات (بتصفّر التقدم كمان).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mute,
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WhiteCapsuleButton(
                        onClick = { showDeleteConfirm = false },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("إلغاء", fontWeight = FontWeight.ExtraBold)
                    }
                    MezoCapsuleButton(
                        onClick = {
                            showDeleteConfirm = false
                            onDeleteComparison(comparison.id)
                        },
                        containerColor = BrandLilac,
                        contentColor = BrandCharcoal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_delete_comparison"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("حذف", fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
        )
    }
}

@Composable
private fun DeckSelectorButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    selectedColor: Color,
    selectedContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    Surface(
        shape = CircleShape,
        color = if (selected) selectedColor else palette.card,
        shadowElevation = if (palette.isDark || selected) 0.dp else 4.dp,
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) selectedContentColor else palette.ink,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (label.length >= 14) 12.sp else 13.sp,
                    letterSpacing = 0.sp,
                ),
                color = if (selected) selectedContentColor else palette.ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
