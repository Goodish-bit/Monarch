package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.FamousBots
import com.example.chess.GmTriviaQuestion
import com.example.chess.RivalryRecord
import com.example.chess.SkillRadarMetrics
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SkillRadarCard(
    metrics: SkillRadarMetrics,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val primary = MaterialTheme.colorScheme.primary
    val axes = listOf(
        "Openings" to metrics.openings,
        "Tactics" to metrics.tactics,
        "Endgame" to metrics.endgame,
        "Attack" to metrics.aggression,
        "Steady" to metrics.consistency
    )

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Skill Radar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "5-AXIS PROFILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.subtleText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(148.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = minOf(size.width, size.height) * 0.42f
                        val steps = 4
                        for (ring in 1..steps) {
                            val r = radius * (ring / steps.toFloat())
                            val p = Path()
                            for (i in axes.indices) {
                                val a = (-PI / 2.0 + 2.0 * PI * i / axes.size).toFloat()
                                val x = cx + cos(a) * r
                                val y = cy + sin(a) * r
                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                            }
                            p.close()
                            drawPath(p, color = Color.White.copy(alpha = 0.12f), style = Stroke(width = 1.2f))
                        }

                        for (i in axes.indices) {
                            val a = (-PI / 2.0 + 2.0 * PI * i / axes.size).toFloat()
                            drawLine(
                                color = Color.White.copy(alpha = 0.10f),
                                start = Offset(cx, cy),
                                end = Offset(cx + cos(a) * radius, cy + sin(a) * radius),
                                strokeWidth = 1f
                            )
                        }

                        val statPath = Path()
                        axes.forEachIndexed { idx, (_, value) ->
                            val a = (-PI / 2.0 + 2.0 * PI * idx / axes.size).toFloat()
                            val r = radius * value.coerceIn(0.1f, 1f)
                            val x = cx + cos(a) * r
                            val y = cy + sin(a) * r
                            if (idx == 0) statPath.moveTo(x, y) else statPath.lineTo(x, y)
                            drawCircle(primary, radius = 4f, center = Offset(x, y))
                        }
                        statPath.close()
                        drawPath(statPath, color = primary.copy(alpha = 0.24f))
                        drawPath(statPath, color = primary, style = Stroke(width = 2.4f))
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    axes.forEach { (label, score) ->
                        val pct = (score * 100).toInt().coerceIn(0, 100)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                                Text(
                                    "$pct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            LinearProgressIndicator(
                                progress = { score.coerceIn(0f, 1f) },
                                color = primary,
                                trackColor = Color(0xFF27272A),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BotRivalryCard(
    rivalries: Map<String, RivalryRecord>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val entries = FamousBots.ALL.mapNotNull { bot ->
        val rec = rivalries[bot.id] ?: return@mapNotNull null
        if (rec.total == 0) null else bot to rec
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bot Rivalry Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${entries.size} Rivalries", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
            }

            if (entries.isEmpty()) {
                Text(
                    "Play bots to build head-to-head rivalry scores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.subtleText
                )
            } else {
                entries.forEach { (bot, rec) ->
                    val winRatio = rec.wins.toFloat() / rec.total.coerceAtLeast(1)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${bot.name} (${bot.rating})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${rec.wins}W · ${rec.draws}D · ${rec.losses}L",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                color = bot.accentColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { winRatio.coerceIn(0f, 1f) },
                            color = bot.accentColor,
                            trackColor = Color(0xFF27272A),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyTriviaCard(
    question: GmTriviaQuestion,
    completedToday: Boolean,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    var pickedIndex by remember(question.id) { mutableIntStateOf(if (completedToday) question.correctIndex else -1) }
    val answeredCorrectly = completedToday || pickedIndex == question.correctIndex

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Chess Trivia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (answeredCorrectly) "SOLVED +25 XP" else "+25 XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    color = if (answeredCorrectly) Color(0xFF34D399) else Color(0xFFFBBF24)
                )
            }
            Text(
                question.question,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options.forEachIndexed { idx, opt ->
                    val isPicked = pickedIndex == idx
                    val isCorrect = idx == question.correctIndex
                    val border = when {
                        answeredCorrectly && isCorrect -> Color(0xFF34D399)
                        isPicked && !isCorrect -> Color(0xFFF87171)
                        else -> tokens.borderTop
                    }
                    val bg = when {
                        answeredCorrectly && isCorrect -> Color(0xFF064E3B).copy(alpha = 0.45f)
                        isPicked && !isCorrect -> Color(0xFF7F1D1D).copy(alpha = 0.45f)
                        else -> Color(0xFF141418)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(10.dp))
                            .clickable(enabled = !answeredCorrectly) {
                                pickedIndex = idx
                                if (idx == question.correctIndex) {
                                    onCompleted()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("trivia_opt_$idx")
                    ) {
                        Text(opt, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
            if (answeredCorrectly) {
                Text(
                    question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA7F3D0)
                )
            }
        }
    }
}
