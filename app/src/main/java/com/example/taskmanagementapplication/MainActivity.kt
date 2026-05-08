package com.example.taskmanagementapplication

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.taskmanagementapplication.ui.theme.TaskManagementApplicationTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val taskViewModel: TaskViewModel by viewModels {
        TaskViewModelFactory((application as TaskApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskManagementApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isLoggedIn by remember { mutableStateOf(false) }

                    AnimatedContent(
                        targetState = isLoggedIn,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "loginTransition"
                    ) { loggedIn ->
                        if (!loggedIn) {
                            LoginScreen(onLoginSuccess = { isLoggedIn = true })
                        } else {
                            Column {
                                RequestPermissions()
                                TaskScreen(taskViewModel)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun RequestPermissions() {
        val context = LocalContext.current
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (!isGranted) {
                Toast.makeText(context, "Notifications won't work without permission", Toast.LENGTH_SHORT).show()
            }
        }

        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (!alarmManager.canScheduleExactAlarms()) {
                    try {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.85f)
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Task Master",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Your tasks, organized.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) }
                )
                
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        if (username == "admin" && password == "password") {
                            onLoginSuccess()
                        } else {
                            error = "Invalid username or password"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Sign In", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun scheduleTaskNotifications(context: Context, task: Task) {
    if (task.isCompleted) return

    val currentTime = System.currentTimeMillis()
    
    if (task.startTime > currentTime) {
        scheduleAlarm(context, task, task.startTime, "start")
    }
    
    if (task.startTime > 0 && task.endTime > task.startTime) {
        val halfWayTime = task.startTime + (task.endTime - task.startTime) / 2
        if (halfWayTime > currentTime) {
            scheduleAlarm(context, task, halfWayTime, "half")
        }
    }
    
    if (task.endTime > currentTime) {
        scheduleAlarm(context, task, task.endTime, "end")
    }
}

private fun scheduleAlarm(context: Context, task: Task, time: Long, type: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, TaskNotificationReceiver::class.java).apply {
        putExtra("task_id", task.id)
        putExtra("task_title", task.title)
        putExtra("notification_type", type)
    }

    val requestCode = task.id * 10 + when(type) {
        "start" -> 1
        "half" -> 2
        "end" -> 3
        else -> 0
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
        }
    } catch (e: SecurityException) {
    }
}

fun cancelTaskNotifications(context: Context, taskId: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val types = listOf("start", "half", "end")
    for (type in types) {
        val requestCode = taskId * 10 + when(type) {
            "start" -> 1
            "half" -> 2
            "end" -> 3
            else -> 0
        }
        val intent = Intent(context, TaskNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

private fun formatDateTime(timestamp: Long, placeholder: String = ""): String {
    if (timestamp == 0L) return placeholder
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(timestamp)
}

private fun showDateTimePicker(
    context: Context,
    initialTime: Long = 0L,
    onDateTimeSelected: (Long) -> Unit
) {
    val calendar = Calendar.getInstance()
    if (initialTime > 0) calendar.timeInMillis = initialTime
    
    android.app.DatePickerDialog(
        context,
        { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)

            android.app.TimePickerDialog(
                context,
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    onDateTimeSelected(calendar.timeInMillis)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

val categories = listOf("Work", "Personal", "Health", "Shopping", "Education", "Others")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.observeAsState(emptyList())
    val context = LocalContext.current
    
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskStartTime by remember { mutableLongStateOf(0L) }
    var newTaskEndTime by remember { mutableLongStateOf(0L) }
    var newTaskCategory by remember { mutableStateOf(categories[0]) }
    
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAnalytics by remember { mutableStateOf(false) }
    var showPomodoro by remember { mutableStateOf(false) }

    var filterActiveOnly by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding(), start = 20.dp, end = 20.dp)
        ) {
            // Integrated Header Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Schedule",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Row {
                    IconButton(onClick = { showPomodoro = true }) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Pomodoro",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { showAnalytics = true }) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Analytics",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Plan a task",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("What's on your mind?", fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    CategoryDropdown(
                        selectedCategory = newTaskCategory,
                        onCategorySelected = { newTaskCategory = it }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TimeButton(
                            text = formatDateTime(newTaskStartTime, "Start"),
                            icon = Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f),
                            onClick = { showDateTimePicker(context, newTaskStartTime) { newTaskStartTime = it } }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TimeButton(
                            text = formatDateTime(newTaskEndTime, "End"),
                            icon = Icons.Default.Stop,
                            modifier = Modifier.weight(1f),
                            onClick = { showDateTimePicker(context, newTaskEndTime) { newTaskEndTime = it } }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                val task = Task(
                                    title = newTaskTitle, 
                                    startTime = newTaskStartTime,
                                    endTime = newTaskEndTime,
                                    category = newTaskCategory
                                )
                                viewModel.insert(task)
                                newTaskTitle = ""
                                newTaskStartTime = 0L
                                newTaskEndTime = 0L
                                newTaskCategory = categories[0]
                            }
                        },
                        enabled = newTaskTitle.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Task", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Filter Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !filterActiveOnly,
                    onClick = { filterActiveOnly = false },
                    label = { Text("All", fontSize = 12.sp) },
                    leadingIcon = if (!filterActiveOnly) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = filterActiveOnly,
                    onClick = { filterActiveOnly = true },
                    label = { Text("Active Today", fontSize = 12.sp) },
                    leadingIcon = if (filterActiveOnly) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    shape = CircleShape
                )
            }

            val displayedTasks = if (filterActiveOnly) {
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
                val startOfToday = calendar.timeInMillis
                calendar.set(Calendar.HOUR_OF_DAY, 23); calendar.set(Calendar.MINUTE, 59); calendar.set(Calendar.SECOND, 59); calendar.set(Calendar.MILLISECOND, 999)
                val endOfToday = calendar.timeInMillis
                tasks.filter { task ->
                    !task.isCompleted && (
                        (task.startTime in startOfToday..endOfToday) || 
                        (task.endTime in startOfToday..endOfToday) ||
                        (task.startTime < startOfToday && task.endTime > endOfToday)
                    )
                }
            } else {
                tasks
            }

            if (displayedTasks.isEmpty()) {
                EmptyTasksState(isFiltering = filterActiveOnly)
            } else {
                LaunchedEffect(tasks) {
                    tasks.forEach { task ->
                        if (!task.isCompleted) {
                            scheduleTaskNotifications(context, task)
                        } else {
                            cancelTaskNotifications(context, task.id)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayedTasks, key = { it.id }) { task ->
                        TaskItemImproved(
                            task = task,
                            onCheckedChange = { isCompleted -> 
                                val updatedTask = task.copy(
                                    isCompleted = isCompleted,
                                    completionDate = if (isCompleted) System.currentTimeMillis() else null
                                )
                                viewModel.update(updatedTask)
                                if (isCompleted) {
                                    cancelTaskNotifications(context, task.id)
                                } else {
                                    scheduleTaskNotifications(context, updatedTask)
                                }
                            },
                            onDelete = { 
                                viewModel.delete(task)
                                cancelTaskNotifications(context, task.id)
                            },
                            onEdit = {
                                taskToEdit = task
                                showEditDialog = true
                            }
                        )
                    }
                }
            }
        }

        if (showEditDialog && taskToEdit != null) {
            TaskDialogImproved(
                task = taskToEdit!!,
                onDismiss = { showEditDialog = false },
                onConfirm = { title, start, end, category ->
                    val updatedTask = taskToEdit!!.copy(title = title, startTime = start, endTime = end, category = category)
                    viewModel.update(updatedTask)
                    scheduleTaskNotifications(context, updatedTask)
                    showEditDialog = false
                }
            )
        }
        
        if (showAnalytics) {
            AnalyticsBottomSheet(
                tasks = tasks,
                onDismiss = { showAnalytics = false }
            )
        }

        if (showPomodoro) {
            PomodoroBottomSheet(
                onDismiss = { showPomodoro = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        PomodoroTimer()
    }
}

@Composable
fun PomodoroTimer() {
    val context = LocalContext.current
    var timeLeft by remember { mutableLongStateOf(25 * 60 * 1000L) }
    var isRunning by remember { mutableStateOf(false) }
    var isWorkSession by remember { mutableStateOf(true) }

    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1000L
            if (timeLeft <= 0) {
                isRunning = false
                showTimerFinishedNotification(context, if (isWorkSession) "Focus session finished! Break time." else "Break finished! Back to work.")
                if (isWorkSession) {
                    timeLeft = 5 * 60 * 1000L
                    isWorkSession = false
                } else {
                    timeLeft = 25 * 60 * 1000L
                    isWorkSession = true
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isWorkSession) "Focus Session" else "Short Break",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (isWorkSession) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(24.dp))
        val minutes = (timeLeft / 1000) / 60
        val seconds = (timeLeft / 1000) % 60
        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Black,
            fontSize = 72.sp,
            letterSpacing = (-2).sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (isRunning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedButton(
                onClick = {
                    isRunning = false
                    timeLeft = if (isWorkSession) 25 * 60 * 1000L else 5 * 60 * 1000L
                },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Refresh, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun showTimerFinishedNotification(context: Context, message: String) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "pomodoro_timer"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(channelId, "Pomodoro Timer", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Pomodoro timer completion"
            enableLights(true)
            lightColor = Color.Red.toArgb()
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(channel)
    }
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle("Timer Finished")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setAutoCancel(true)
        .setDefaults(NotificationCompat.DEFAULT_ALL)
        .build()
    notificationManager.notify(1001, notification)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category", fontSize = 12.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Category, null, modifier = Modifier.size(18.dp)) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { category ->
                DropdownMenuItem(text = { Text(category) }, onClick = { onCategorySelected(category); expanded = false })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsBottomSheet(tasks: List<Task>, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        AnalyticsDashboard(tasks = tasks)
    }
}

@Composable
fun PieChart(data: Map<String, Int>, modifier: Modifier = Modifier) {
    val total = data.values.sum()
    if (total == 0) return
    val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
    Canvas(modifier = modifier) {
        var startAngle = -90f
        data.values.forEachIndexed { index, value ->
            val sweepAngle = (value.toFloat() / total) * 360f
            drawArc(color = colors[index % colors.size], startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true)
            startAngle += sweepAngle
        }
    }
}

@Composable
fun AnalyticsDashboard(tasks: List<Task>) {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
    val weekAgo = calendar.apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
    val completedThisWeek = tasks.filter { it.isCompleted && (it.completionDate ?: 0L) >= weekAgo }
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.isCompleted }
    val completionRate = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks * 100).toInt() else 0
    val productivityByDay = tasks.filter { it.isCompleted && it.completionDate != null }.groupBy { 
        val cal = Calendar.getInstance().apply { timeInMillis = it.completionDate!! }
        cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault()) ?: "Unknown"
    }.mapValues { it.value.size }
    val mostProductiveDay = productivityByDay.maxByOrNull { it.value }?.key ?: "N/A"
    val categoryStats = tasks.groupBy { it.category }.mapValues { it.value.size }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp).verticalScroll(rememberScrollState())) {
        Text(text = "Analytics Insights", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, letterSpacing = (-0.5).sp)
        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            StatCard(title = "Completed", value = completedThisWeek.size.toString(), subtitle = "This week", modifier = Modifier.weight(1f), containerColor = MaterialTheme.colorScheme.primaryContainer)
            Spacer(modifier = Modifier.width(12.dp))
            StatCard(title = "Rate", value = "$completionRate%", subtitle = "All time", modifier = Modifier.weight(1f), containerColor = MaterialTheme.colorScheme.secondaryContainer)
        }
        Spacer(modifier = Modifier.height(12.dp)); StatCard(title = "Most Productive Day", value = mostProductiveDay, subtitle = "Based on completions", modifier = Modifier.fillMaxWidth(), containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        Spacer(modifier = Modifier.height(24.dp)); Text(text = "Tasks by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { PieChart(data = categoryStats, modifier = Modifier.size(150.dp)) }
        Spacer(modifier = Modifier.height(20.dp))
        categoryStats.forEach { (category, count) ->
            val index = categoryStats.keys.toList().indexOf(category)
            CategoryProgress(category, count, totalTasks, index)
            Spacer(modifier = Modifier.height(10.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun StatCard(title: String, value: String, subtitle: String, modifier: Modifier, containerColor: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = containerColor), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall)
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun CategoryProgress(category: String, count: Int, total: Int, index: Int) {
    val progress = if (total > 0) count.toFloat() / total else 0f
    val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
    val color = colors[index % colors.size]
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                Spacer(modifier = Modifier.width(6.dp))
                Text(category, style = MaterialTheme.typography.bodySmall)
            }
            Text("$count tasks", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = color, trackColor = MaterialTheme.colorScheme.surfaceVariant)
    }
}

@Composable
fun TimeButton(text: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, fontSize = 12.sp)
        }
    }
}

@Composable
fun EmptyTasksState(isFiltering: Boolean = false) {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
            Icon(imageVector = if (isFiltering) Icons.Default.EventBusy else Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.padding(24.dp), tint = MaterialTheme.colorScheme.outline)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = if (isFiltering) "No tasks for today" else "Your list is empty", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(text = if (isFiltering) "You don't have any tasks scheduled for today." else "Get started by adding your first task!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Center)
    }
}

@Composable
fun TaskItemImproved(task: Task, onCheckedChange: (Boolean) -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    val containerColor by animateColorAsState(if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface, label = "containerColor")
    val contentAlpha by animateFloatAsState(if (task.isCompleted) 0.6f else 1.0f, label = "contentAlpha")
    Card(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable { onEdit() }, colors = CardDefaults.cardColors(containerColor = containerColor), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth().alpha(contentAlpha), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onCheckedChange(!task.isCompleted) }, modifier = Modifier.size(32.dp)) {
                Icon(imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(28.dp), tint = if (task.isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = task.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null))
                    Spacer(modifier = Modifier.width(8.dp))
                    SuggestionChip(onClick = {}, label = { Text(task.category, fontSize = 10.sp) }, shape = CircleShape, colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), border = null)
                }
                if (task.startTime > 0 || task.endTime > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Timer, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (task.endTime > 0) "${formatDateTime(task.startTime)} - ${formatDateTime(task.endTime)}" else formatDateTime(task.startTime), style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

@Composable
fun TaskDialogImproved(task: Task, onDismiss: () -> Unit, onConfirm: (String, Long, Long, String) -> Unit) {
    var title by remember { mutableStateOf(task.title) }; var startTime by remember { mutableLongStateOf(task.startTime) }; var endTime by remember { mutableLongStateOf(task.endTime) }; var category by remember { mutableStateOf(task.category) }; val context = LocalContext.current
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Modify Task", fontWeight = FontWeight.ExtraBold) }, text = {
        Column(modifier = Modifier.padding(top = 8.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp)); CategoryDropdown(selectedCategory = category, onCategorySelected = { category = it })
            Spacer(modifier = Modifier.height(16.dp)); Text("Timing", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f)) { OutlinedTextField(value = formatDateTime(startTime, "Start"), onValueChange = { }, label = { Text("Start") }, modifier = Modifier.fillMaxWidth(), readOnly = true, shape = RoundedCornerShape(12.dp))
                    Box(modifier = Modifier.matchParentSize().clickable { showDateTimePicker(context, startTime) { startTime = it } })
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) { OutlinedTextField(value = formatDateTime(endTime, "End"), onValueChange = { }, label = { Text("End") }, modifier = Modifier.fillMaxWidth(), readOnly = true, shape = RoundedCornerShape(12.dp))
                    Box(modifier = Modifier.matchParentSize().clickable { showDateTimePicker(context, endTime) { endTime = it } })
                }
            }
        }
    }, confirmButton = { Button(onClick = { if (title.isNotBlank()) onConfirm(title, startTime, endTime, category) }, enabled = title.isNotBlank(), shape = RoundedCornerShape(12.dp)) { Text("Update Plan") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Go Back") } }, shape = RoundedCornerShape(28.dp), containerColor = MaterialTheme.colorScheme.surface)
}
