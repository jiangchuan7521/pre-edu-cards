package com.example.educards.ui.journey

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.educards.data.LearningStore
import com.example.educards.ui.ArrowButton
import com.example.educards.ui.BigButton
import com.example.educards.ui.Cream
import com.example.educards.ui.EduCardColors
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.ui.PagerDots
import com.example.educards.ui.Teal
import com.example.educards.ui.hanzi.HanziCard
import com.example.educards.ui.hanzi.HanziItems
import com.example.educards.util.rememberSpeaker
import kotlin.math.sin
import kotlinx.coroutines.launch

@Composable
fun JourneyScreen(onBack: () -> Unit, onLearn: () -> Unit, onBrowse: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember { LearningStore(context) }

    val totalSteps = store.steps()
    val loc = locate(totalSteps)
    val stats = store.stats()
    val learnedCount = stats.values.count { it.learned }
    val masteredCount = stats.values.count { it.mastered }
    val rewardCount = store.rewards()
    val sessionSize = remember(totalSteps) { store.planChars().size }
    val stepHistory = remember(totalSteps) {
        store.ensureStepCharsHistory(totalSteps)
        store.stepChars()
    }

    fun reachedStepsOf(index: Int): Int {
        val mountainSteps = Mountains[index].steps
        return (totalSteps - (cumulativeEnd(index) - mountainSteps)).coerceIn(0, mountainSteps)
    }

    var reviewMountain by rememberSaveable { mutableIntStateOf(-1) }
    var reviewStep by rememberSaveable { mutableIntStateOf(0) }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    var confirmMountain by rememberSaveable { mutableIntStateOf(-1) }
    var confirmStep by rememberSaveable { mutableIntStateOf(0) }
    val reviewing = reviewMountain >= 0
    val scrollState = rememberScrollState()
    val reviewGlobalStep =
        if (reviewing && reviewStep > 0) cumulativeEnd(reviewMountain - 1) + reviewStep else 0
    val reviewChars = stepHistory[reviewGlobalStep].orEmpty()

    LaunchedEffect(reviewMountain, reviewStep) {
        if (reviewing) scrollState.scrollTo(0)
    }

    BackHandler(enabled = confirmMountain >= 0) { confirmMountain = -1 }
    BackHandler(enabled = pickerOpen) { pickerOpen = false }
    BackHandler(enabled = reviewing && !pickerOpen && confirmMountain < 0) { reviewMountain = -1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = if (reviewing) "回顾山路" else "语文爬山",
            subtitle = "总第 $totalSteps / $TotalSteps 台阶",
            onBack = if (reviewing) {
                { reviewMountain = -1 }
            } else {
                onBack
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            MountainsOverview(loc, totalSteps)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    if (totalSteps > 0) "📜 回顾走过的山" else "📜 还没走过山路",
                    color = if (totalSteps > 0) Ink else InkSoft.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.8f))
                        .clickable(enabled = totalSteps > 0) { pickerOpen = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            if (reviewing) {
                ReviewBanner(
                    mountain = Mountains[reviewMountain],
                    step = reviewStep,
                    onClose = { reviewMountain = -1 }
                )
                ReviewMountainCard(
                    mountain = Mountains[reviewMountain],
                    index = reviewMountain,
                    step = reviewStep
                )
                key(reviewMountain, reviewStep) {
                    ReviewCardsSection(step = reviewStep, chars = reviewChars)
                }
                MountainPath(
                    mountain = Mountains[reviewMountain],
                    stepsDone = reviewStep,
                    finished = reviewStep >= Mountains[reviewMountain].steps
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BigButton("结束回顾", Teal) { reviewMountain = -1 }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "回顾只是回头看看，学习进度不会改变",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                    Spacer(Modifier.height(14.dp))
                }
            } else {
                CurrentMountainCard(loc, learnedCount, masteredCount, rewardCount)
                MountainPath(
                    mountain = loc.mountain,
                    stepsDone = loc.stepsDone,
                    finished = loc.finishedAll
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BigButton(
                        text = if (sessionSize > 0) "开始学习 · $sessionSize 个字" else "全部学完啦 🎉",
                        color = Orange
                    ) {
                        if (sessionSize > 0) onLearn()
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "自由翻卡复习",
                        color = InkSoft,
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onBrowse() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }

    if (pickerOpen) {
        val reached = Mountains.indices.filter { reachedStepsOf(it) > 0 }
        if (reached.isNotEmpty()) {
            ReviewPickerDialog(
                reachedMountains = reached,
                reachedSteps = { reachedStepsOf(it) },
                initialMountain = if (reviewing) reviewMountain else loc.mountainIndex,
                initialStep = if (reviewing) reviewStep else loc.stepsDone,
                onDismiss = { pickerOpen = false },
                onConfirm = { mountain, step ->
                    pickerOpen = false
                    confirmMountain = mountain
                    confirmStep = step
                }
            )
        }
    }
    if (confirmMountain >= 0) {
        ReviewConfirmDialog(
            mountain = Mountains[confirmMountain],
            step = confirmStep,
            onDismiss = { confirmMountain = -1 },
            onConfirm = {
                reviewMountain = confirmMountain
                reviewStep = confirmStep
                confirmMountain = -1
            }
        )
    }
}

@Composable
private fun ReviewBanner(mountain: Mountain, step: Int, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Orange.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("📜", fontSize = 20.sp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text("正在回顾 · ${mountain.name}", style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(reviewStepLabel(mountain, step), style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Text(
            "结束",
            color = Teal,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { onClose() }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ReviewMountainCard(mountain: Mountain, index: Int, step: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(EduCardColors[index % EduCardColors.size])
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(mountain.animal, fontSize = 42.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "第 ${index + 1} 座 · ${mountain.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
                Text(
                    "回顾 · 第 $step / ${mountain.steps} 台阶",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { step / mountain.steps.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Teal,
            trackColor = Color.White
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "走过的脚印、小动物和奖励都还在，慢慢看看再回去",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft
        )
    }
}

@Composable
private fun ReviewCardsSection(step: Int, chars: List<String>) {
    if (step <= 0) {
        Text(
            "这里还是山脚，往上走上一个台阶就能看到学过的卡片啦",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        return
    }
    val items = remember(chars) {
        val byChar = HanziItems.associateBy { it.char }
        chars.mapNotNull { byChar[it] }
    }
    if (items.isEmpty()) {
        Text(
            "这一步的卡片没有留下来，先看看山路上的脚印吧",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        return
    }
    val speaker = rememberSpeaker()
    val pager = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "第 $step 台阶学过的字",
                style = MaterialTheme.typography.titleMedium,
                color = Ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${pager.currentPage + 1} / ${items.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
        }
        Spacer(Modifier.height(4.dp))
        HorizontalPager(
            state = pager,
            modifier = Modifier
                .fillMaxWidth()
                .height(392.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            pageSpacing = 12.dp
        ) { page ->
            HanziCard(
                item = items[page],
                color = EduCardColors[page % EduCardColors.size],
                speaker = speaker
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArrowButton("◀", enabled = pager.currentPage > 0) {
                scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
            }
            PagerDots(
                count = items.size,
                current = pager.currentPage,
                modifier = Modifier.weight(1f)
            )
            ArrowButton("▶", enabled = pager.currentPage < items.size - 1) {
                scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
        }
        Text(
            "点卡片翻面看组词，点词语跟读",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun ReviewPickerDialog(
    reachedMountains: List<Int>,
    reachedSteps: (Int) -> Int,
    initialMountain: Int,
    initialStep: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val startMountain = reachedMountains.firstOrNull { it == initialMountain } ?: reachedMountains.first()
    var selected by remember { mutableIntStateOf(startMountain) }
    var step by remember { mutableIntStateOf(initialStep.coerceIn(0, reachedSteps(startMountain))) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Text("回顾走过的山", style = MaterialTheme.typography.titleLarge, color = Ink)
            Text(
                "选一座山，再选一个台阶",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Mountains.forEachIndexed { index, mountain ->
                    val reached = reachedSteps(index)
                    val ok = reached > 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (ok) 1f else 0.45f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected == index) Orange.copy(alpha = 0.18f) else Cream
                            )
                            .clickable(enabled = ok) {
                                selected = index
                                step = reached
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mountain.animal, fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(mountain.name, style = MaterialTheme.typography.bodyLarge, color = Ink)
                            Text(
                                if (!ok) "还没去过"
                                else if (reached >= mountain.steps) "去过 · 已到山顶"
                                else "去过 · 到第 $reached 台阶",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft
                            )
                        }
                        if (selected == index) Text("✓", color = Teal, fontSize = 18.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepButton("◀", enabled = step > 0) { step -= 1 }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (step == 0) "山脚" else "第 $step 台阶",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        "可回顾 0 ~ ${reachedSteps(selected)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
                StepButton("▶", enabled = step < reachedSteps(selected)) { step += 1 }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogButton("取消", Color.White, Ink) { onDismiss() }
                DialogButton("去回顾", Teal, Color.White) { onConfirm(selected, step) }
            }
        }
    }
}

@Composable
private fun ReviewConfirmDialog(
    mountain: Mountain,
    step: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(mountain.animal, fontSize = 40.sp)
            Text(
                "回顾 ${mountain.name}？",
                style = MaterialTheme.typography.titleLarge,
                color = Ink
            )
            Spacer(Modifier.height(4.dp))
            Text(reviewStepLabel(mountain, step), color = InkSoft)
            Spacer(Modifier.height(8.dp))
            Text(
                "只是回头看看，学习进度不会改变",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogButton("再想想", Color.White, Ink) { onDismiss() }
                DialogButton("确认回顾", Teal, Color.White) { onConfirm() }
            }
        }
    }
}

@Composable
private fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) Orange.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.4f))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 18.sp, color = if (enabled) Ink else InkSoft.copy(alpha = 0.4f))
    }
}

@Composable
private fun RowScope.DialogButton(
    text: String,
    background: Color,
    foreground: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = foreground, fontSize = 16.sp)
    }
}

private fun reviewStepLabel(mountain: Mountain, step: Int): String = when {
    step <= 0 -> "山脚 · 一切开始的地方"
    step >= mountain.steps -> "山顶 · ${mountain.animalName}在这里等你"
    else -> "第 $step 台阶" + (rewardFoodFor(mountain, step)?.let { " · 奖励${foodName(it)}" } ?: "")
}

@Composable
private fun MountainsOverview(loc: Location, totalSteps: Int) {
    val currentIndex = loc.mountainIndex
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Mountains.forEachIndexed { index, mountain ->
            val completed = totalSteps >= cumulativeEnd(index)
            val current = index == currentIndex && !loc.finishedAll
            val locked = index > currentIndex && !completed
            Column(
                modifier = Modifier
                    .alpha(if (locked) 0.45f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (current) Orange.copy(alpha = 0.2f)
                        else Color.White.copy(alpha = 0.75f)
                    )
                    .then(
                        if (current) Modifier.border(2.dp, Orange, RoundedCornerShape(14.dp))
                        else Modifier
                    )
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (completed) "✅" else mountain.animal, fontSize = 22.sp)
                Text(mountain.name, fontSize = 10.sp, color = Ink, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CurrentMountainCard(
    loc: Location,
    learnedCount: Int,
    masteredCount: Int,
    rewardCount: Int
) {
    val mountain = loc.mountain
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(EduCardColors[loc.mountainIndex % EduCardColors.size])
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(mountain.animal, fontSize = 42.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "第 ${loc.mountainIndex + 1} 座 · ${mountain.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
                Text(
                    if (loc.finishedAll) "所有山都爬完啦，太厉害了！"
                    else "已爬 ${loc.stepsDone} / ${mountain.steps} 台阶",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { loc.stepsDone / mountain.steps.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Teal,
            trackColor = Color.White
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "已学 $learnedCount / ${HanziItems.size} 字 · 掌握 $masteredCount 字 · 喂食奖励 $rewardCount 次",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft
        )
    }
}

@Composable
private fun MountainPath(mountain: Mountain, stepsDone: Int, finished: Boolean) {
    val steps = mountain.steps
    val shown = stepsDone.coerceIn(0, steps)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp)
            .padding(horizontal = 10.dp)
    ) {
        val boxWidth = maxWidth
        val boxHeight = maxHeight
        fun posX(i: Int): Dp {
            val progress = i / steps.toFloat()
            return boxWidth * (0.5f + 0.32f * (1f - progress) * sin(i * 1.9f))
        }
        fun posY(i: Int): Dp = boxHeight * (0.95f - (i.toFloat() / steps) * 0.84f)

        Canvas(Modifier.fillMaxSize()) {
            val silhouette = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width * 0.5f, size.height * 0.02f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(silhouette, Color(0xFFD8EEDB))
            for (i in 1..steps) {
                drawLine(
                    color = InkSoft.copy(alpha = 0.3f),
                    start = Offset(posX(i - 1).toPx(), posY(i - 1).toPx()),
                    end = Offset(posX(i).toPx(), posY(i).toPx()),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
                )
            }
        }

        for (i in 0..steps) {
            val x = posX(i)
            val y = posY(i)
            val isSummit = i == steps
            val reachedSummit = finished || shown >= steps
            Box(
                modifier = Modifier
                    .offset(x = x - 17.dp, y = y - 17.dp)
                    .size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isSummit -> Text(if (reachedSummit) mountain.animal else "🚩", fontSize = 26.sp)
                    i == shown -> Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Orange.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(mountain.animal, fontSize = 22.sp)
                    }
                    i < shown -> Text("👣", fontSize = 17.sp)
                    else -> Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(InkSoft.copy(alpha = 0.22f))
                    )
                }
            }
            val food = rewardFoodFor(mountain, i)
            if (food != null) {
                Box(
                    modifier = Modifier
                        .offset(x = x + 12.dp, y = y - 8.dp)
                        .size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(food, fontSize = 14.sp)
                }
            }
        }
    }
}