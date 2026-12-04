package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoSpeechBubble
import com.example.ui.components.MezoTopHeader
import com.example.ui.components.WhiteCapsuleButton
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalMezoColors

@Composable
fun InfoSettingsScreen(
    isDarkTheme: Boolean,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    var showResetConfirmation by remember { mutableStateOf(false) }
    var didResetNotice by remember { mutableStateOf(false) }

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
                    mood = MezoMood.HAPPY,
                    text = "أنا ميزو، شغلتي أساعدك!",
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = palette.card,
                    shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "تطبيق بيساعدك تفهم المفاهيم الجغرافية المتشابهة وتعرف الفرق بينها. اقرا كل مفهوم في بطاقات صغيرة، وبعدين اختبر نفسك بالتصنيف.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            lineHeight = 26.sp,
                        ),
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = palette.yellowSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.yellow,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    tint = BrandCharcoal,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الحفظ التلقائي مفعّل",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "تقدمك، نقاطك، اسمك، والمقارنات الجديدة بتتحفظ تلقائيًا على جهازك.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mute,
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = palette.card,
                    shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "إدارة البيانات",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (didResetNotice) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "اتعمل ريسيت لكل البيانات بنجاح.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        MezoCapsuleButton(
                            onClick = { showResetConfirmation = true },
                            containerColor = palette.bg,
                            contentColor = palette.ink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_data_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(id = R.string.reset_data),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            containerColor = palette.card,
            shape = RoundedCornerShape(32.dp),
            title = {
                Text(
                    text = "إعادة ضبط كل حاجة؟",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Text(
                    text = "هيتصفّر التقدم والنقاط وتترجع المقارنات الافتراضية الخمسة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mute,
                )
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WhiteCapsuleButton(
                        onClick = { showResetConfirmation = false },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("إلغاء", fontWeight = FontWeight.ExtraBold)
                    }
                    MezoCapsuleButton(
                        onClick = {
                            onResetAllData()
                            showResetConfirmation = false
                            didResetNotice = true
                        },
                        containerColor = BrandLilac,
                        contentColor = BrandCharcoal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_reset_button"),
                    ) {
                        Text("تأكيد", fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
        )
    }
}
