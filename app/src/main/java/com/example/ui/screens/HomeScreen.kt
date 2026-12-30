package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskEntity
import com.example.lunar.LunarCalendar
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.BlocGold
import com.example.ui.theme.BlocRedBottom
import com.example.ui.theme.BlocRedTextDark
import com.example.ui.theme.BlocRedTextLight
import com.example.ui.theme.BlocRedTop
import com.example.ui.theme.DarkPaper
import com.example.ui.theme.LightPaper
import com.example.ui.theme.LoraDisplay
import com.example.util.VietnamTime
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    tasks: List<TaskEntity>,
    showLunarCalendar: Boolean,
    darkTheme: Boolean,
    onToggleTask: (TaskEntity) -> Unit,
    onAddTaskClick: () -> Unit,
    onEditTaskClick: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(VietnamTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = VietnamTime.now()
            delay(1000L)
        }
    }

    val today = now.toLocalDate()
    val todayIso = remember(today) { today.format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val todayTasks = remember(tasks, todayIso) {
        tasks.filter { it.date == todayIso }
            .sortedWith(compareBy({ it.hour }, { it.minute }, { it.id }))
    }
    val completedCount = remember(todayTasks) { todayTasks.count { it.isCompleted } }
    val totalCount = todayTasks.size
    val lunarDate = remember(today) { LunarCalendar.fromLocalDate(today) }
    val weekdayText = remember(today) { LunarCalendar.getVietnameseWeekday(today.dayOfWeek) }
    val timeText = remember(now) { "%02d:%02d:%02d".format(now.hour, now.minute, now.second) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App header greeting
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Kế Hoạch Của Tôi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Hôm nay làm tốt từng việc nhỏ nhé",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Classic Vietnamese Bloc Calendar Card
            item {
                BlocCalendarCard(
                    solarDay = today.dayOfMonth,
                    solarMonth = today.monthValue,
                    solarYear = today.year,
                    weekdayText = weekdayText,
                    liveClockText = timeText,
                    lunarDay = lunarDate.day,
                    lunarMonth = lunarDate.month,
                    lunarMonthName = lunarDate.monthName,
                    lunarYearName = lunarDate.canChiYear,
                    lunarDayCanChi = lunarDate.canChiDay,
                    isLeapMonth = lunarDate.isLeapMonth,
                    showLunarCalendar = showLunarCalendar,
                    darkTheme = darkTheme
                )
            }

            // Primary "Thêm công việc" button
            item {
                Button(
                    onClick = onAddTaskClick,
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("home_add_task_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Thêm công việc"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Thêm công việc",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Today's tasks section header with completed counter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Công việc hôm nay",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Tiến độ hôm nay",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$completedCount/$totalCount đã xong",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("home_progress_badge")
                            )
                        }
                    }
                }
            }

            if (todayTasks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Hôm nay chưa có công việc nào",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Nhấn nút “Thêm công việc” ở trên để bắt đầu lên kế hoạch cho ngày mới thật hiệu quả.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(todayTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggleCompleted = { onToggleTask(task) },
                        onClick = { onEditTaskClick(task) },
                        now = now
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun BlocCalendarCard(
    solarDay: Int,
    solarMonth: Int,
    solarYear: Int,
    weekdayText: String,
    liveClockText: String,
    lunarDay: Int,
    lunarMonth: Int,
    lunarMonthName: String,
    lunarYearName: String,
    lunarDayCanChi: String,
    isLeapMonth: Boolean,
    showLunarCalendar: Boolean,
    darkTheme: Boolean
) {
    val paperColor = if (darkTheme) DarkPaper else LightPaper
    val redNumberColor = if (darkTheme) BlocRedTextDark else BlocRedTextLight
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_bloc_calendar_card"),
        shape = RoundedCornerShape(18.dp),
        color = paperColor,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Classic red bloc header strip with gold perforation rings
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(BlocRedTop, BlocRedBottom)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val holeY = 6.dp.toPx()
                    val leftX = size.width * 0.22f
                    val rightX = size.width * 0.78f
                    drawCircle(
                        color = BlocGold.copy(alpha = 0.85f),
                        radius = 6.dp.toPx(),
                        center = Offset(leftX, holeY)
                    )
                    drawCircle(
                        color = BlocRedBottom,
                        radius = 3.2.dp.toPx(),
                        center = Offset(leftX, holeY)
                    )
                    drawCircle(
                        color = BlocGold.copy(alpha = 0.85f),
                        radius = 6.dp.toPx(),
                        center = Offset(rightX, holeY)
                    )
                    drawCircle(
                        color = BlocRedBottom,
                        radius = 3.2.dp.toPx(),
                        center = Offset(rightX, holeY)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "THÁNG $solarMonth - $solarYear",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White.copy(alpha = 0.95f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weekdayText.uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = BlocGold
                    )
                }
            }

            // Gold accent stripe separating header and calendar leaf
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BlocGold)
            )

            // Big solar day + live clock + lunar info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = solarDay.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = LoraDisplay,
                        fontSize = 86.sp,
                        lineHeight = 90.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = redNumberColor
                )

                Text(
                    text = "$liveClockText (Giờ VN • UTC+7)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AnimatedVisibility(visible = showLunarCalendar) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Subtle dashed tear-line divider
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                        ) {
                            drawLine(
                                color = dividerColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Lunar day/month
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "ÂM LỊCH",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = redNumberColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$lunarDay/$lunarMonth" + if (isLeapMonth) " (nhuận)" else "",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = LoraDisplay,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tháng $lunarMonthName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Center thin vertical divider
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(dividerColor)
                            )

                            // Right: Can Chi of day & year
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "CAN CHI",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Ngày $lunarDayCanChi",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Năm $lunarYearName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
