package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComparisonItem
import com.example.model.StudentStats
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoTile
import com.example.ui.components.MezoTopHeader
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalMezoColors

private data class BentoCardStyle(
    val cardBg: Color,
    val iconBg: Color,
    val iconTint: Color,
    val pillBg: Color,
    val pillInk: Color,
    val textInk: Color,
    val muteInk: Color,
)

@Composable
private fun bentoStyleForIndex(index: Int): BentoCardStyle {
    return BentoCardStyle(
        cardBg = BrandYellow,
        iconBg = BrandLilac,
        iconTint = BrandCharcoal,
        pillBg = Color.White,
        pillInk = BrandCharcoal,
        textInk = BrandCharcoal,
        muteInk = BrandCharcoal.copy(alpha = 0.72f),
    )
}

@Composable
fun HomeScreen(
    comparisons: List<ComparisonItem>,
    stats: StudentStats,
    studentName: String,
    isDarkTheme: Boolean,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onComparisonClick: (Long) -> Unit,
    onAddComparison: (
        title: String,
        category: String,
        conceptOneName: String,
        conceptOneTraits: List<String>,
        conceptTwoName: String,
        conceptTwoTraits: List<String>,
        essentialDifference: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    var showAddDialog by remember { mutableStateOf(false) }

    val bentoRows = remember(comparisons) { comparisons.chunked(2) }

    val masteredCount = stats.masteredCount
    val totalCount = stats.totalComparisonsCount.coerceAtLeast(1)
    val progressRatio = (masteredCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val rankTitle = when {
        masteredCount >= 5 -> "خبير التمييز"
        masteredCount >= 2 -> "مستكشف الخرائط"
        else -> "مميّز مبتدئ"
    }
    val greetingText = when {
        studentName.isNotBlank() -> "أهلًا، $studentName"
        masteredCount > 0 -> "برافو، كمّل!"
        else -> "أنا ميزو، شغلتي أساعدك"
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                MezoTopHeader(
                    startIcon = Icons.Rounded.Settings,
                    startContentDescription = "الإعدادات",
                    onStartClick = onOpenSettings,
                    endIcon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    endContentDescription = "تغيير المظهر",
                    onEndClick = onToggleTheme,
                    startTestTag = "settings_button",
                    endTestTag = "theme_toggle_button",
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = BrandLilac,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MezoTile(mood = MezoMood.HAPPY, size = 64.dp)

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = greetingText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandCharcoal.copy(alpha = 0.78f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = rankTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                    color = BrandCharcoal,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = BrandYellow,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = BrandCharcoal,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${stats.totalPoints}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandCharcoal,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.55f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressRatio)
                                    .clip(CircleShape)
                                    .background(BrandCharcoal),
                            )
                        }

                        Text(
                            text = "ميّزت $masteredCount من ${stats.totalComparisonsCount} مقارنات",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandCharcoal,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Add Comparison CTA placed right above the Bento Grid
            item {
                MezoCapsuleButton(
                    onClick = { showAddDialog = true },
                    containerColor = if (palette.isDark) BrandYellow else BrandCharcoal,
                    contentColor = if (palette.isDark) BrandCharcoal else Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_comparison_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(id = R.string.add_comparison),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            if (bentoRows.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(34.dp),
                        color = palette.card,
                        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "مفيش مقارنات. أضف مقارنة جديدة",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.ink,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = bentoRows,
                    key = { _, row -> row.joinToString("_") { it.id.toString() } },
                ) { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEachIndexed { colIndex, item ->
                            val itemColorIndex = rowIndex * 2 + colIndex
                            UniformBentoCard(
                                item = item,
                                cardStyle = bentoStyleForIndex(itemColorIndex),
                                onClick = { onComparisonClick(item.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddComparisonDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, category, c1Name, c1Traits, c2Name, c2Traits, essentialDiff ->
                onAddComparison(title, category, c1Name, c1Traits, c2Name, c2Traits, essentialDiff)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun UniformBentoCard(
    item: ComparisonItem,
    cardStyle: BentoCardStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current

    Surface(
        shape = RoundedCornerShape(34.dp),
        color = cardStyle.cardBg,
        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
        modifier = modifier
            .heightIn(min = 174.dp)
            .clip(RoundedCornerShape(34.dp))
            .clickable(onClick = onClick)
            .testTag("comparison_card_${item.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = cardStyle.iconBg,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIcon(item.category),
                            contentDescription = null,
                            tint = cardStyle.iconTint,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = cardStyle.pillBg,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (item.isMastered) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "مجتاز",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = "فتح",
                                tint = cardStyle.pillInk,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CircleShape,
                    color = cardStyle.pillBg,
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = cardStyle.pillInk,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                    ),
                    color = cardStyle.textInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = if (item.isMastered) "مجتاز ✓" else "لسه متميزتش",
                    style = MaterialTheme.typography.labelMedium,
                    color = cardStyle.muteInk,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun categoryIcon(category: String): ImageVector = when (category) {
    "مناخ", "عناصر المناخ", "الرياح اليومية", "أنواع الأمطار" -> Icons.Rounded.WbSunny
    "موقع" -> Icons.Rounded.LocationOn
    "تضاريس", "التضاريس والسهول" -> Icons.Rounded.Landscape
    "مياه" -> Icons.Rounded.WaterDrop
    else -> Icons.AutoMirrored.Rounded.CompareArrows
}
