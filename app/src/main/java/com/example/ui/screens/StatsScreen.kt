package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdsClick
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AchievementBadge
import com.example.model.BadgeTier
import com.example.model.StudentStats
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoSpeechBubble
import com.example.ui.components.MezoTopHeader
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.LocalMezoColors
import com.example.ui.theme.SilverMedal

@Composable
fun StatsScreen(
    stats: StudentStats,
    badges: List<AchievementBadge>,
    isDarkTheme: Boolean,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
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
                )
            }

            item {
                MezoSpeechBubble(
                    mood = MezoMood.THINK,
                    text = "أرقامك لحد دلوقتي…",
                )
            }

            // 2x2 Stat Grid matching HTML stats tab
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MezoStatSquare(
                            icon = Icons.Rounded.Star,
                            value = "${stats.totalPoints}",
                            label = "نقاط",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_total_points"),
                        )
                        MezoStatSquare(
                            icon = Icons.Rounded.TaskAlt,
                            value = "${stats.masteredCount}/${stats.totalComparisonsCount}",
                            label = "مجتاز",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_mastered_count"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MezoStatSquare(
                            icon = Icons.Rounded.AdsClick,
                            value = "${stats.masteryAccuracyPercent}%",
                            label = "دقة الإتقان",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_accuracy"),
                        )
                        MezoStatSquare(
                            icon = Icons.Rounded.Extension,
                            value = "${stats.totalAttempts}",
                            label = "محاولات",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_attempts"),
                        )
                    }
                }
            }

            if (badges.isNotEmpty()) {
                item {
                    Text(
                        text = "الأوسمة والرتب",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(badges, key = { it.tier.name }) { badge ->
                    val medalTint = when (badge.tier) {
                        BadgeTier.BRONZE -> BronzeMedal
                        BadgeTier.SILVER -> SilverMedal
                        BadgeTier.GOLD -> GoldMedal
                    }
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = palette.card,
                        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("badge_card_${badge.tier.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (badge.isUnlocked) palette.yellowSoft else palette.lilacSoft,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (badge.isUnlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (badge.isUnlocked) medalTint else palette.mute,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.ink,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        if (badge.isUnlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "مفتوح",
                                                tint = BrandLilac,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = badge.requirementText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mute,
                                    )
                                }

                                Text(
                                    text = "${badge.currentProgress}/${badge.targetProgress}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.ink,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }

                            LinearProgressIndicator(
                                progress = {
                                    badge.currentProgress.toFloat() / badge.targetProgress.coerceAtLeast(1).toFloat()
                                },
                                color = BrandLilac,
                                trackColor = palette.lilacSoft,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MezoStatSquare(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    Surface(
        shape = RoundedCornerShape(34.dp),
        color = palette.card,
        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = palette.lilacSoft,
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (palette.isDark) BrandLilac else BrandCharcoal,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                color = palette.ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.mute,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
