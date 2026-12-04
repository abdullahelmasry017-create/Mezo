package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMascot
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoWordmark
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors

@Composable
fun OnboardingScreen(
    onStartExploring: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandLilac),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Centered Logo (Mezo Mascot + Wordmark) right in the middle of the lilac hero area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    MezoMascot(
                        mood = MezoMood.HAPPY,
                        bodyColor = BrandCharcoal,
                        faceColor = BrandLilac,
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .fillMaxWidth(0.68f),
                    )
                    MezoWordmark(
                        height = 46.dp,
                        color = BrandCharcoal,
                    )
                }
            }

            // Rounded Bottom Sheet
            Surface(
                shape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp),
                color = palette.bg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "اتعلم الفرق بين المفاهيم الجغرافية",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 26.sp,
                                lineHeight = 38.sp,
                            ),
                            color = palette.ink,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = stringResource(id = R.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mute,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        MezoCapsuleButton(
                            onClick = onStartExploring,
                            containerColor = BrandYellow,
                            contentColor = BrandCharcoal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("start_exploring_button"),
                        ) {
                            Text(
                                text = stringResource(id = R.string.start_exploring),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
