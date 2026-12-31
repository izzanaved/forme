package io.github.izzanaved.forme.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.izzanaved.forme.domain.DayMark
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun Header(title: String, sub: String) {
    Column(Modifier.fillMaxWidth().padding(20.dp, 12.dp, 20.dp, 0.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        Text(sub, color = Palette.Mute, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick,
        modifier.fillMaxWidth().heightIn(min = 56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(12.dp, 8.dp),
    ) { Text(text, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center) }
}

/** An underlined text button, lined up with the text above it. */
@Composable
fun LinkButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.CenterStart) {
        Text(text, style = MaterialTheme.typography.labelLarge, textDecoration = TextDecoration.Underline)
    }
}

@Composable
fun PlainButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    TextButton(onClick, modifier.heightIn(min = 48.dp)) { Text(text, style = MaterialTheme.typography.labelLarge, color = Palette.Ink) }
}

@Composable
fun RoundIcon(icon: ImageVector, name: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) =
    IconButton(onClick, modifier.size(48.dp), enabled) { Icon(icon, name) }

@Composable
fun Card(colour: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(colour).padding(20.dp, 16.dp, 20.dp, 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

/** A full-width row that opens something. */
@Composable
fun LinkRow(title: String, sub: String, trailing: String? = null, done: Boolean = false, onClick: () -> Unit) {
    HorizontalDivider(color = Palette.Line)
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 60.dp).padding(4.dp, 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, color = Palette.Mute, style = MaterialTheme.typography.bodySmall)
        }
        if (done) StateIcon(DayMark.Completed)
        trailing?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
        if (trailing == null) Icon(Icons.Next, null, Modifier.size(20.dp), tint = Palette.Mute)
    }
}

/** Decorative: always next to words that say the same. */
@Composable
fun StateIcon(mark: DayMark, size: Dp = 18.dp) {
    when (mark) {
        DayMark.Completed -> Box(Modifier.size(size).background(Palette.Deep, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Check, null, Modifier.size(size - 6.dp), tint = Color.White)
        }
        DayMark.Partial -> HalfCircle(Modifier.size(size))
        DayMark.Paused -> Icon(Icons.Pause, null, Modifier.size(size), tint = Palette.Mute)
    }
}

@Composable
private fun HalfCircle(modifier: Modifier) = Canvas(modifier) {
    val line = size.minDimension / 8
    val inset = Offset(line / 2, line / 2)
    val box = Size(size.width - line, size.height - line)
    drawArc(Palette.Deep, 90f, 180f, useCenter = true, topLeft = inset, size = box)
    drawArc(Palette.Deep, 0f, 360f, useCenter = false, topLeft = inset, size = box, style = Stroke(line))
}

/**
 * The approved date cell, shared by the week and the month: a large filled circle for what happened with an icon on its edge,
 * a dashed ring for today and a dark tile for the selected date. Colour is never the only sign.
 */
@Composable
fun DateCell(
    date: LocalDate,
    mark: DayMark?,
    isToday: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    showLetter: Boolean = true,
    onClick: () -> Unit,
) {
    val label = listOfNotNull(longDate(date), "today".takeIf { isToday }, mark?.name?.lowercase()).joinToString(", ")
    Column(
        modifier
            .background(if (isSelected) Palette.Deep else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                selected = isSelected
                role = Role.Button
                onClick { onClick(); true }
            }
            .heightIn(min = 48.dp)
            .padding(vertical = if (showLetter) 7.dp else 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        if (showLetter) {
            Text(
                date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.ENGLISH),
                color = if (isSelected) Color(0xFFE4DDF2) else Palette.Mute,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
            val whiteFill = isSelected && mark == DayMark.Completed
            Box(Modifier.matchParentSize().drawBehind {
                val line = 2.dp.toPx()
                val radius = size.minDimension / 2
                when (mark) {
                    DayMark.Completed -> drawCircle(if (whiteFill) Color.White else Palette.Deep)
                    DayMark.Partial -> {
                        drawCircle(Palette.Lavender)
                        drawCircle(Palette.Deep, radius - line / 2, style = Stroke(line))
                    }
                    DayMark.Paused -> {
                        clipPath(Path().apply { addOval(Rect(Offset.Zero, size)) }) {
                            drawRect(Color(0xFFF6F3F9))
                            val step = 6.dp.toPx()
                            var x = -size.height
                            while (x < size.width) {
                                drawLine(Color(0xFFCFC7DB), Offset(x, 0f), Offset(x + size.height, size.height), line)
                                x += step
                            }
                        }
                        drawCircle(Color(0xFF857A9A), radius - line / 4, style = Stroke(line / 2))
                    }
                    null -> Unit
                }
                if (isToday) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
                    val ring = if (mark == null) radius - line / 2 else radius + 1.5f * line
                    drawCircle(if (isSelected) Color.White else Palette.Deep, ring, style = Stroke(line, pathEffect = dash))
                }
            })
            Text(
                "${date.dayOfMonth}",
                if (mark == DayMark.Paused) Modifier.background(Color(0xFFF6F3F9), RoundedCornerShape(6.dp)).padding(horizontal = 2.dp) else Modifier,
                color = when {
                    mark == DayMark.Completed && !whiteFill -> Color.White
                    isSelected && mark == null -> Color.White
                    else -> Palette.Ink
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (mark != null || isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
            )
            if (mark != null) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(7.dp, 4.dp).size(18.dp)
                        .background(Color.White, CircleShape).border(1.5.dp, Palette.Deep, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    when (mark) {
                        DayMark.Completed -> Icon(Icons.Check, null, Modifier.size(12.dp), tint = Palette.Deep)
                        DayMark.Partial -> HalfCircle(Modifier.size(11.dp))
                        DayMark.Paused -> Icon(Icons.Pause, null, Modifier.size(12.dp), tint = Palette.Deep)
                    }
                }
            }
        }
    }
}
