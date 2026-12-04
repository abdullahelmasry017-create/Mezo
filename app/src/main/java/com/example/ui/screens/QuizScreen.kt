package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.QuizCard
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoSpeechBubble
import com.example.ui.components.MezoTile
import com.example.ui.components.MezoTopHeader
import com.example.ui.components.YellowCapsuleButton
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors
import com.example.ui.viewmodel.QuizSessionState
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    session: QuizSessionState,
    onBack: () -> Unit,
    onSelectCard: (String) -> Unit,
    onAssignCardToBox: (String, Int) -> Unit,
    onAssignSelectedToBox: (Int) -> Unit,
    onUnassignCard: (String) -> Unit,
    onToggleHint: () -> Unit,
    onVerifyQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    val comparison = session.comparison
    val density = LocalDensity.current

    val unassignedCards = remember(session.cards, session.assignments) {
        session.cards.filter { session.assignments[it.id] == null }
    }
    val boxOneCards = remember(session.cards, session.assignments) {
        session.cards.filter { session.assignments[it.id] == 1 }
    }
    val boxTwoCards = remember(session.cards, session.assignments) {
        session.cards.filter { session.assignments[it.id] == 2 }
    }
    val allPlaced = session.cards.isNotEmpty() && unassignedCards.isEmpty()

    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var boxOneBounds by remember { mutableStateOf(Rect.Zero) }
    var boxTwoBounds by remember { mutableStateOf(Rect.Zero) }
    var draggingCard by remember { mutableStateOf<QuizCard?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredBoxIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
            .onGloballyPositioned { rootOriginInRoot = it.positionInRoot() },
    ) {
        if (comparison == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا يوجد اختبار نشط حاليًا.", color = palette.ink)
            }
            return@Box
        }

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
            MezoTopHeader(
                startIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                startContentDescription = "رجوع",
                onStartClick = onBack,
                endIcon = Icons.Rounded.Lightbulb,
                endContentDescription = stringResource(id = R.string.hint),
                onEndClick = onToggleHint,
                startTestTag = "quiz_back_button",
                endTestTag = "hint_button",
            )

            MezoSpeechBubble(
                mood = if (session.selectedCardId != null) MezoMood.WOW else MezoMood.HAPPY,
                text = if (session.selectedCardId != null) {
                    "حلو! دوس على الصندوق المناسب."
                } else {
                    "اسحب كل بطاقة للمفهوم بتاعها، أو دوس عليها وبعدين على الصندوق."
                },
            )

            // 2-Column Chip Bank matching .chips in HTML
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = palette.card,
                shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp),
            ) {
                if (unassignedCards.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = BrandLilac,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "خلصت التوزيع، دوس «تحقق»",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        unassignedCards.chunked(2).forEachIndexed { rowIdx, rowCards ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowCards.forEachIndexed { colIdx, card ->
                                    val globalIdx = rowIdx * 2 + colIdx
                                    val useYellowTint = globalIdx % 2 == 1
                                    val isSelected = session.selectedCardId == card.id
                                    val isBeingDragged = draggingCard?.id == card.id
                                    var cardOriginInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }

                                    DraggableQuizChip(
                                        card = card,
                                        chipColor = if (useYellowTint) palette.yellowSoft else palette.lilacSoft,
                                        isSelected = isSelected,
                                        isDimmed = isBeingDragged,
                                        onClick = { onSelectCard(card.id) },
                                        onPositioned = { pos -> cardOriginInRoot = pos },
                                        onDragStart = { localOffset ->
                                            draggingCard = card
                                            dragPointerInRoot = cardOriginInRoot + localOffset
                                            hoveredBoxIndex = when {
                                                boxOneBounds.contains(dragPointerInRoot) -> 1
                                                boxTwoBounds.contains(dragPointerInRoot) -> 2
                                                else -> null
                                            }
                                        },
                                        onDrag = { dragAmount ->
                                            dragPointerInRoot += dragAmount
                                            hoveredBoxIndex = when {
                                                boxOneBounds.contains(dragPointerInRoot) -> 1
                                                boxTwoBounds.contains(dragPointerInRoot) -> 2
                                                else -> null
                                            }
                                        },
                                        onDragEnd = {
                                            val target = hoveredBoxIndex
                                            if (target != null) {
                                                onAssignCardToBox(card.id, target)
                                            }
                                            draggingCard = null
                                            hoveredBoxIndex = null
                                        },
                                        onDragCancel = {
                                            draggingCard = null
                                            hoveredBoxIndex = null
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                }
                                if (rowCards.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Two Horizontal Side-by-Side Concept Drop Zones (.two .col.zone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClassificationDropZone(
                    boxTitle = comparison.conceptOneName,
                    cards = boxOneCards,
                    headerColor = BrandLilac,
                    bodyColor = palette.lilacSoft,
                    isHovered = hoveredBoxIndex == 1,
                    hasSelectedCard = session.selectedCardId != null,
                    onBoxClick = { onAssignSelectedToBox(1) },
                    onRemoveCard = { cardId -> onUnassignCard(cardId) },
                    onBoundsChanged = { rect -> boxOneBounds = rect },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 190.dp)
                        .testTag("classification_box_1"),
                )

                ClassificationDropZone(
                    boxTitle = comparison.conceptTwoName,
                    cards = boxTwoCards,
                    headerColor = BrandYellow,
                    bodyColor = palette.yellowSoft,
                    isHovered = hoveredBoxIndex == 2,
                    hasSelectedCard = session.selectedCardId != null,
                    onBoxClick = { onAssignSelectedToBox(2) },
                    onRemoveCard = { cardId -> onUnassignCard(cardId) },
                    onBoundsChanged = { rect -> boxTwoBounds = rect },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 190.dp)
                        .testTag("classification_box_2"),
                )
            }

            YellowCapsuleButton(
                onClick = onVerifyQuiz,
                enabled = allPlaced,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verify_classification_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (allPlaced) {
                        stringResource(id = R.string.check_classification)
                    } else {
                        "لسه ${unassignedCards.size} بطاقات مصنفتهاش!"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        // Tilted Floating Drag Ghost matching .ghost in HTML
        val activeDragged = draggingCard
        if (activeDragged != null) {
            val halfWidthPx = with(density) { 80.dp.toPx() }
            val halfHeightPx = with(density) { 24.dp.toPx() }
            val localOffset = dragPointerInRoot - rootOriginInRoot
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.lilacSoft,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localOffset.x - halfWidthPx).roundToInt(),
                            y = (localOffset.y - halfHeightPx).roundToInt(),
                        )
                    }
                    .graphicsLayer {
                        rotationZ = -3f
                        alpha = 0.95f
                    }
                    .width(160.dp),
            ) {
                Text(
                    text = activeDragged.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                )
            }
        }
    }

    // Mezo Hint Modal matching hint() in HTML
    if (session.isHintVisible && comparison != null) {
        AlertDialog(
            onDismissRequest = onToggleHint,
            containerColor = palette.card,
            shape = RoundedCornerShape(32.dp),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MezoTile(mood = MezoMood.THINK, size = 84.dp)
                    Text(
                        text = "ميزو بيلمّح",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BrandYellow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_hint_banner"),
                ) {
                    Text(
                        text = comparison.essentialDifference,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandCharcoal,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            },
            confirmButton = {
                MezoCapsuleButton(
                    onClick = onToggleHint,
                    containerColor = BrandLilac,
                    contentColor = BrandCharcoal,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("فهمت", fontWeight = FontWeight.ExtraBold)
                }
            },
        )
    }
}

@Composable
private fun DraggableQuizChip(
    card: QuizCard,
    chipColor: Color,
    isSelected: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit,
    onPositioned: (Offset) -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    val shiftY by animateFloatAsState(
        targetValue = if (isSelected) -3f else 0f,
        label = "chipSelectLift",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = chipColor,
        modifier = modifier
            .graphicsLayer {
                alpha = if (isDimmed) 0.25f else 1f
                translationY = shiftY
            }
            .onGloballyPositioned { coords -> onPositioned(coords.positionInRoot()) }
            .pointerInput(card.id) {
                detectDragGestures(
                    onDragStart = { offset -> onDragStart(offset) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                )
            }
            .then(
                if (isSelected) Modifier.border(3.dp, BrandLilac, RoundedCornerShape(24.dp))
                else Modifier,
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("quiz_card_${card.id}"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
        ) {
            Text(
                text = card.text,
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClassificationDropZone(
    boxTitle: String,
    cards: List<QuizCard>,
    headerColor: Color,
    bodyColor: Color,
    isHovered: Boolean,
    hasSelectedCard: Boolean,
    onBoxClick: () -> Unit,
    onRemoveCard: (String) -> Unit,
    onBoundsChanged: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    val scale by animateFloatAsState(
        targetValue = if (isHovered) 1.03f else 1f,
        animationSpec = spring(),
        label = "zoneScale",
    )
    val dashColor = if (palette.isDark) Color.White.copy(alpha = 0.22f) else BrandCharcoal.copy(alpha = 0.18f)

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = bodyColor,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                val size = coords.size
                onBoundsChanged(Rect(pos.x, pos.y, pos.x + size.width, pos.y + size.height))
            }
            .clip(RoundedCornerShape(32.dp))
            .clickable(enabled = hasSelectedCard, onClick = onBoxClick),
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
                    text = boxTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrandCharcoal,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(10.dp)
                    .drawBehind {
                        drawRoundRect(
                            color = dashColor,
                            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                            ),
                        )
                    }
                    .padding(8.dp),
            ) {
                if (cards.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (hasSelectedCard) "دوس هنا" else "سيب بطاقات «$boxTitle» هنا",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink.copy(alpha = 0.6f),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cards.forEach { card ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.card,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onRemoveCard(card.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = card.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إزالة",
                                        tint = palette.mute,
                                        modifier = Modifier.size(16.dp),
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
