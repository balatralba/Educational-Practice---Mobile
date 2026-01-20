package com.example.educationalpracticemobile.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ScheduleList(data: List<ScheduleByDateDto>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        items(data) { day ->
            DayScheduleCard(day)
        }
    }
}

@Composable
fun DayScheduleCard(day: ScheduleByDateDto) {
    val isToday = isToday(day.lessonDate ?: "")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isToday) 4.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Заголовок дня
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatDate(day.lessonDate ?: ""),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = day.weekday ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isToday) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text("СЕГОДНЯ", fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (day.lessons.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = "Нет занятий",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Занятий нет",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    day.lessons.forEach { lesson ->
                        LessonCard(lesson)
                    }
                }
            }
        }
    }
}

@Composable
fun LessonCard(lesson: com.example.educationalpracticemobile.data.dto.LessonDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Верхняя строка с номером пары и временем
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Номер пары в цветном круге
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = MaterialTheme.shapes.small
                            )
                    ) {
                        Text(
                            text = lesson.lessonNumber.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column {
                        Text(
                            text = "Пара ${lesson.lessonNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = lesson.time ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Иконка типа занятия
                Icon(
                    imageVector = getLessonTypeIcon(lesson.subject ?: ""),
                    contentDescription = "Тип занятия",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Предмет
            val subject = lesson.subject ?: ""
            if (subject.isNotEmpty()) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Преподаватель
            val teacher = lesson.teacher ?: ""
            if (teacher.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Преподаватель",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = teacher,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Место проведения с цветовым кодированием здания
            val building = lesson.building ?: ""
            val classroom = lesson.classroom ?: ""
            if (building.isNotEmpty() && classroom.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Место",
                        tint = getBuildingColor(building),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${building}, ауд. ${classroom}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = getBuildingColor(building)
                    )
                }
            }

            // Подгруппы (если есть)
            lesson.groupParts?.forEach { (part, info) ->
                if (info != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Group,
                                    contentDescription = "Подгруппа",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when (part.toString()) {
                                        "SUB1" -> "1 подгруппа"
                                        "SUB2" -> "2 подгруппа"
                                        "FULL" -> "Вся группа"
                                        else -> part.toString()
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            val infoSubject = info.subject ?: ""
                            if (infoSubject.isNotEmpty()) {
                                Text(
                                    text = infoSubject,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            val infoTeacher = info.teacher ?: ""
                            if (infoTeacher.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PersonOutline,
                                        contentDescription = "Преподаватель",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = infoTeacher,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            val infoBuilding = info.building ?: ""
                            val infoClassroom = info.classroom ?: ""
                            if (infoBuilding.isNotEmpty() && infoClassroom.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MeetingRoom,
                                        contentDescription = "Аудитория",
                                        tint = getBuildingColor(infoBuilding),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${infoBuilding}, ауд. ${infoClassroom}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = getBuildingColor(infoBuilding)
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

// Вспомогательные функции
private fun formatDate(dateString: String): String {
    if (dateString.isEmpty()) return ""

    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(dateString, formatter)
        val dayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        date.format(dayFormatter)
    } catch (e: Exception) {
        dateString
    }
}

private fun isToday(dateString: String): Boolean {
    if (dateString.isEmpty()) return false

    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(dateString, formatter)
        val today = LocalDate.now()
        date == today
    } catch (e: Exception) {
        false
    }
}

@Composable
private fun getBuildingColor(building: String): Color {
    val buildingLower = building.lowercase()
    return when {
        buildingLower.contains("1") -> Color(0xFF4CAF50) // Зеленый
        buildingLower.contains("2") -> Color(0xFF2196F3) // Синий
        buildingLower.contains("3") -> Color(0xFFFF9800) // Оранжевый
        buildingLower.contains("4") -> Color(0xFF9C27B0) // Фиолетовый
        buildingLower.contains("5") -> Color(0xFFF44336) // Красный
        buildingLower.contains("глав") -> Color(0xFF3F51B5) // Индиго
        buildingLower.contains("спорт") -> Color(0xFF00BCD4) // Бирюзовый
        else -> MaterialTheme.colorScheme.primary
    }
}

private fun getLessonTypeIcon(subject: String): ImageVector {
    if (subject.isEmpty()) return Icons.Default.MenuBook

    val subjectLower = subject.lowercase()
    return when {
        subjectLower.contains("лекц") -> Icons.Default.School
        subjectLower.contains("прак") -> Icons.Default.Build
        subjectLower.contains("лабор") -> Icons.Default.Science
        subjectLower.contains("семинар") -> Icons.Default.Groups
        subjectLower.contains("физ") -> Icons.Default.DirectionsRun
        subjectLower.contains("экзамен") -> Icons.Default.Assignment
        subjectLower.contains("зачет") -> Icons.Default.CheckCircle
        else -> Icons.Default.MenuBook
    }
}