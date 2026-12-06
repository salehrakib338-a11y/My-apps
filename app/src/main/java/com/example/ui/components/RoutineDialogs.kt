package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WeekEntity
import com.example.domain.GamificationEngine
import com.example.ui.theme.LocalStudyPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicEditorDialog(
    topic: TopicEntity,
    onDismiss: () -> Unit,
    onSave: (title: String, difficulty: Int, note: String) -> Unit,
    onDelete: () -> Unit,
    onOpenYouTube: () -> Unit
) {
    var title by remember(topic.id) { mutableStateOf(topic.title) }
    var difficulty by remember(topic.id) { mutableIntStateOf(topic.difficulty) }
    var note by remember(topic.id) { mutableStateOf(topic.note) }
    val context = LocalContext.current
    val studyPalette = LocalStudyPalette.current
    val links = remember(note) { GamificationEngine.extractLinks(note) }

    val difficultyOptions = listOf(
        0 to "ঠিক করা হয়নি",
        1 to "সহজ (+৫ ⭐)",
        2 to "মাঝারি (+১০ ⭐)",
        3 to "কঠিন (+১৫ ⭐)"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "টপিক এডিট",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_topic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "টপিক মুছুন",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "বন্ধ করুন"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("টপিকের নাম") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_title_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "কঠিনতার স্তর",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    difficultyOptions.forEach { (level, label) ->
                        val color = studyPalette.difficultyColor(level)
                        FilterChip(
                            selected = difficulty == level,
                            onClick = { difficulty = level },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.16f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("🗒️ নোট বা ইউটিউব লিংক") },
                    placeholder = { Text("ইউটিউব লিংক বা ছোট নোট লেখো…") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_note_input")
                )

                if (links.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        links.forEach { link ->
                            AssistChip(
                                onClick = {
                                    if (link.isYouTube) onOpenYouTube()
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url))
                                    runCatching { context.startActivity(intent) }
                                },
                                label = {
                                    Text(if (link.isYouTube) "▶ ইউটিউব" else "🔗 লিংক")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (link.isYouTube) Icons.Filled.PlayArrow else Icons.Filled.Link,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onSave(title, difficulty, note) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_topic_button")
                    ) {
                        Text("সেভ করো")
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectEditorDialog(
    subject: SubjectEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, colorIndex: Int) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(subject.id) { mutableStateOf(subject.name) }
    var colorIndex by remember(subject.id) { mutableIntStateOf(subject.colorIndex) }
    val studyPalette = LocalStudyPalette.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "বিষয় এডিট",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "বিষয় মুছুন",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("বিষয়ের নাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "রঙ বাছাই",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    studyPalette.subjectColors.forEachIndexed { idx, color ->
                        val selected = idx == ((colorIndex % 6) + 6) % 6
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            3.dp,
                                            MaterialTheme.colorScheme.onSurface,
                                            CircleShape
                                        )
                                    } else Modifier
                                )
                                .clickable { colorIndex = idx }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onSave(name, colorIndex) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("সেভ")
                    }
                }
            }
        }
    }
}

@Composable
fun WeekEditorDialog(
    week: WeekEntity,
    weekNumber: Int,
    onDismiss: () -> Unit,
    onSave: (title: String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(week.id) { mutableStateOf(week.title) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "সপ্তাহ ${GamificationEngine.toBengaliDigits(weekNumber)} এডিট",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "সপ্তাহ মুছুন",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("সপ্তাহের শিরোনাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onSave(title) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("সেভ")
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAddDialog(
    dialogTitle: String,
    fieldLabel: String,
    defaultText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var value by remember { mutableStateOf(defaultText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(fieldLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(value) }) {
                Text("যোগ করো")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineStartDateDialog(
    currentStartDateIso: String?,
    onDismiss: () -> Unit,
    onDateSelected: (String?) -> Unit
) {
    val initialMillis = remember(currentStartDateIso) {
        val cal = GamificationEngine.parseIsoToCalendar(currentStartDateIso)
        if (cal != null) {
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                )
            }
            utcCal.timeInMillis
        } else {
            System.currentTimeMillis()
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = millis
                        }
                        val iso = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            utcCal.get(Calendar.YEAR),
                            utcCal.get(Calendar.MONTH) + 1,
                            utcCal.get(Calendar.DAY_OF_MONTH)
                        )
                        onDateSelected(iso)
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("সেট করো")
            }
        },
        dismissButton = {
            Row {
                if (!currentStartDateIso.isNullOrBlank()) {
                    TextButton(onClick = { onDateSelected(null) }) {
                        Text("মুছুন")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("বাতিল")
                }
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun ResetRoutineDialog(
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("প্রথম অবস্থায় ফিরবে?") },
        text = {
            Text(
                "নিশ্চিত? এটি নিশ্চিত করলে তোমার রুটিনের সব এডিট মুছে ডিফল্ট ২০ সপ্তাহ ফিরে আসবে।",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmReset,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("হ্যাঁ, রিসেট করো")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun RulesGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📚 পয়েন্ট ও ব্যবহারবিধি") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• ডটে (●) ট্যাপ করলে সহজ–মাঝারি–কঠিন বদলাবে।", style = MaterialTheme.typography.bodyMedium)
                Text("• 🗒️ বা টপিকে ট্যাপ করে ইউটিউব লিংক ও নোট যোগ করো।", style = MaterialTheme.typography.bodyMedium)
                Text("• ⭐ টপিকে টিক দিলে পয়েন্ট: সহজ +৫ · মাঝারি +১০ · কঠিন +১৫", style = MaterialTheme.typography.bodyMedium)
                Text("• 🕌 নামাজ +১০ · পাঁচ ওয়াক্ত পূর্ণ +২০ · সপ্তাহ শেষ +৫০", style = MaterialTheme.typography.bodyMedium)
                Text("• ⏱️ বিষয়ের পাশে ▶ চাপলে স্টপওয়াচ চলবে — প্রতি ১০ মিনিট পড়লে +৫ পয়েন্ট।", style = MaterialTheme.typography.bodyMedium)
                Text("• 🌳 পয়েন্টে তোমার গাছ বড় হবে · 🎁 প্রতি ৬০ পয়েন্টে মিস্ট্রি বক্স · 🛍️ কয়েন দিয়ে নিজের পছন্দের রিওয়ার্ড নাও!", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("বুঝেছি")
            }
        }
    )
}
