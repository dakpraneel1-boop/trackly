
package com.trackly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Bg = Color(0xFF100D1C)
private val CardBg = Color(0xFF211A32)
private val Purple = Color(0xFFAD85FF)
private val White = Color(0xFFF5F0FF)
private val Muted = Color(0xFFAAA0BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TracklyApp()
        }
    }
}

@Composable
fun TracklyApp() {
    val prefs = remember {
        androidx.preference.PreferenceManager
            .getDefaultSharedPreferences(
                androidx.compose.ui.platform.LocalContext.current
            )
    }

    var page by remember { mutableStateOf("Home") }

    val taskNames = listOf(
        "Complete today's study goals",
        "Revise physics formulas",
        "Read for 20 minutes"
    )

    val habitNames = listOf(
        "Wake up on time",
        "Drink enough water",
        "Study every day",
        "Exercise",
        "Sleep on time"
    )

    val workoutNames = listOf(
        "Squats - 15 reps",
        "Push-up progression - 10 reps",
        "Lunges - 10 each leg",
        "Glute bridges - 15 reps",
        "Reverse crunches - 15 reps",
        "Plank - 45 seconds"
    )

    var taskChecks by remember {
        mutableStateOf(
            taskNames.indices.map {
                prefs.getBoolean("task_$it", false)
            }
        )
    }

    var habitChecks by remember {
        mutableStateOf(
            habitNames.indices.map {
                prefs.getBoolean("habit_$it", false)
            }
        )
    }

    var workoutChecks by remember {
        mutableStateOf(
            workoutNames.indices.map {
                prefs.getBoolean("workout_$it", false)
            }
        )
    }

    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
        if (secondsLeft == 0) running = false
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = CardBg,
            primary = Purple
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBg)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("Home", "Tasks", "Habits", "Study", "Workout")
                        .forEach { item ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    page = item
                                }.padding(5.dp)
                            ) {
                                Text(
                                    item,
                                    color = if (page == item) Purple else Muted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                }
            }
        ) { padding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(Modifier.height(16.dp))

                    Text(
                        "TRACKLY",
                        color = Purple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        when (page) {
                            "Home" -> "Your life. Your progress."
                            "Tasks" -> "Get things done."
                            "Habits" -> "Build better habits."
                            "Study" -> "Focus mode."
                            else -> "Train with purpose."
                        },
                        color = White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Small steps. Big progress.",
                        color = Muted,
                        fontSize = 14.sp
                    )
                }

                if (page == "Home") {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Purple, RoundedCornerShape(22.dp))
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    "YOUR DAILY PROGRESS",
                                    color = Bg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "${taskChecks.count { it }} / ${taskNames.size} tasks completed",
                                    color = Bg,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = {
                                        taskChecks.count { it }.toFloat() /
                                                taskNames.size
                                    },
                                    color = Bg,
                                    trackColor = Color(0xFFCFB8FF),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    item {
                        SectionTitle("Quick access")
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickCard("📚", "Study", "25 min") {
                                page = "Study"
                            }

                            QuickCard("💪", "Workout", "6 exercises") {
                                page = "Workout"
                            }
                        }
                    }

                    item {
                        SectionTitle("Today's tasks")
                    }

                    itemsIndexed(taskNames) { index, task ->
                        CheckCard(
                            task,
                            taskChecks[index]
                        ) {
                            val updated = taskChecks.toMutableList()
                            updated[index] = !updated[index]
                            taskChecks = updated
                            prefs.edit()
                                .putBoolean("task_$index", updated[index])
                                .apply()
                        }
                    }

                    item {
                        SectionTitle("Daily habits")
                    }

                    itemsIndexed(habitNames) { index, habit ->
                        CheckCard(
                            habit,
                            habitChecks[index]
                        ) {
                            val updated = habitChecks.toMutableList()
                            updated[index] = !updated[index]
                            habitChecks = updated
                            prefs.edit()
                                .putBoolean("habit_$index", updated[index])
                                .apply()
                        }
                    }
                }

                if (page == "Tasks") {
                    item {
                        SectionTitle("My tasks")
                    }

                    itemsIndexed(taskNames) { index, task ->
                        CheckCard(task, taskChecks[index]) {
                            val updated = taskChecks.toMutableList()
                            updated[index] = !updated[index]
                            taskChecks = updated
                            prefs.edit()
                                .putBoolean("task_$index", updated[index])
                                .apply()
                        }
                    }
                }

                if (page == "Habits") {
                    item {
                        SectionTitle("Daily habits")
                    }

                    itemsIndexed(habitNames) { index, habit ->
                        CheckCard(habit, habitChecks[index]) {
                            val updated = habitChecks.toMutableList()
                            updated[index] = !updated[index]
                            habitChecks = updated
                            prefs.edit()
                                .putBoolean("habit_$index", updated[index])
                                .apply()
                        }
                    }
                }

                if (page == "Study") {
                    item {
                        SectionTitle("Pomodoro focus timer")
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardBg, RoundedCornerShape(24.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "FOCUS SESSION",
                                color = Muted,
                                fontSize = 13.sp
                            )

                            Spacer(Modifier.height(20.dp))

                            Text(
                                "%02d:%02d".format(
                                    secondsLeft / 60,
                                    secondsLeft % 60
                                ),
                                color = Purple,
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(20.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { running = !running },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Purple,
                                        contentColor = Bg
                                    )
                                ) {
                                    Text(if (running) "Pause" else "Start")
                                }

                                OutlinedButton(
                                    onClick = {
                                        running = false
                                        secondsLeft = 25 * 60
                                    }
                                ) {
                                    Text("Reset", color = White)
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                "Focus for 25 minutes. Take a short break after.",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                if (page == "Workout") {
                    item {
                        SectionTitle("Today's workout")
                    }

                    itemsIndexed(workoutNames) { index, exercise ->
                        CheckCard(exercise, workoutChecks[index]) {
                            val updated = workoutChecks.toMutableList()
                            updated[index] = !updated[index]
                            workoutChecks = updated
                            prefs.edit()
                                .putBoolean("workout_$index", updated[index])
                                .apply()
                        }
                    }

                    item {
                        Text(
                            "${workoutChecks.count { it }} / ${workoutNames.size} completed",
                            color = Purple,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(20.dp))

                    Text(
                        "TRACKLY • Keep moving forward",
                        color = Muted,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        color = White,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun CheckCard(
    title: String,
    checked: Boolean,
    onChecked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg, RoundedCornerShape(16.dp))
            .clickable { onChecked() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onChecked() },
            colors = CheckboxDefaults.colors(
                checkedColor = Purple,
                uncheckedColor = Muted
            )
        )

        Spacer(Modifier.width(8.dp))

        Text(
            title,
            color = if (checked) Muted else White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickCard(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .background(CardBg, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Text(emoji, fontSize = 26.sp)

        Spacer(Modifier.height(10.dp))

        Text(
            title,
            color = White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Text(
            subtitle,
            color = Muted,
            fontSize = 12.sp
        )
    }
}