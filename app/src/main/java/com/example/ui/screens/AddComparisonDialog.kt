package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.WhiteCapsuleButton
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalMezoColors

@Composable
fun AddComparisonDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        conceptOneName: String,
        conceptOneTraits: List<String>,
        conceptTwoName: String,
        conceptTwoTraits: List<String>,
        essentialDifference: String,
    ) -> Unit,
) {
    val palette = LocalMezoColors.current
    val categories = remember { listOf("مناخ", "تضاريس", "موقع", "مياه") }

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("مناخ") }

    var conceptOneName by remember { mutableStateOf("") }
    var conceptOneTraitsText by remember { mutableStateOf("") }

    var conceptTwoName by remember { mutableStateOf("") }
    var conceptTwoTraitsText by remember { mutableStateOf("") }

    var essentialDifference by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = palette.bg,
        unfocusedContainerColor = palette.bg,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = palette.card,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 640.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircle,
                        contentDescription = null,
                        tint = BrandLilac,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "مقارنة جديدة",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "اكتب خاصيتين أو ثلاثًا لكل مفهوم (كل خاصية في سطر).",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mute,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "العنوان (اختياري)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    TextField(
                        value = title,
                        onValueChange = { title = it; errorMessage = null },
                        placeholder = { Text("مثال: الجبال والهضاب") },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_comparison_title"),
                    )

                    Text(
                        text = "التصنيف",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        categories.forEach { cat ->
                            val selected = cat == category
                            Surface(
                                shape = CircleShape,
                                color = if (selected) BrandLilac else palette.bg,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { category = cat },
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) BrandCharcoal else palette.ink,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "المفهوم الأول",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.ink,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            TextField(
                                value = conceptOneName,
                                onValueChange = { conceptOneName = it; errorMessage = null },
                                placeholder = { Text("الاسم") },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_concept_one_name"),
                            )
                            TextField(
                                value = conceptOneTraitsText,
                                onValueChange = { conceptOneTraitsText = it; errorMessage = null },
                                placeholder = { Text("خاصية 1\nخاصية 2\nخاصية 3") },
                                minLines = 4,
                                shape = RoundedCornerShape(22.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_c1_traits"),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "المفهوم الثاني",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.ink,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            TextField(
                                value = conceptTwoName,
                                onValueChange = { conceptTwoName = it; errorMessage = null },
                                placeholder = { Text("الاسم") },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_concept_two_name"),
                            )
                            TextField(
                                value = conceptTwoTraitsText,
                                onValueChange = { conceptTwoTraitsText = it; errorMessage = null },
                                placeholder = { Text("خاصية 1\nخاصية 2\nخاصية 3") },
                                minLines = 4,
                                shape = RoundedCornerShape(22.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_c2_traits"),
                            )
                        }
                    }

                    Text(
                        text = "الفارق الجوهري",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    TextField(
                        value = essentialDifference,
                        onValueChange = { essentialDifference = it; errorMessage = null },
                        placeholder = { Text("جملة واضحة تلخّص الفرق الأساسي") },
                        minLines = 2,
                        shape = RoundedCornerShape(22.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_essential_difference"),
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WhiteCapsuleButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_add_comparison"),
                    ) {
                        Text("إلغاء", fontWeight = FontWeight.ExtraBold)
                    }
                    MezoCapsuleButton(
                        onClick = {
                            val oneTraits = conceptOneTraitsText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .take(3)
                            val twoTraits = conceptTwoTraitsText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .take(3)

                            when {
                                conceptOneName.isBlank() || conceptTwoName.isBlank() -> {
                                    errorMessage = "يرجى إدخال اسمي المفهومين أولًا."
                                }
                                oneTraits.size < 2 || twoTraits.size < 2 -> {
                                    errorMessage = "اكتب خاصيتين على الأقل لكل مفهوم."
                                }
                                essentialDifference.isBlank() -> {
                                    errorMessage = "يرجى كتابة الفارق الجوهري."
                                }
                                else -> {
                                    onSave(
                                        title.trim(),
                                        category,
                                        conceptOneName.trim(),
                                        oneTraits,
                                        conceptTwoName.trim(),
                                        twoTraits,
                                        essentialDifference.trim(),
                                    )
                                }
                            }
                        },
                        containerColor = BrandLilac,
                        contentColor = BrandCharcoal,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_custom_comparison"),
                    ) {
                        Text("حفظ", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
