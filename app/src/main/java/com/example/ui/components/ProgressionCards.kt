package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.chess.AchievementCatalog
import com.example.chess.ProfileFrame
import com.example.chess.QuestGenerator
import com.example.chess.UnlockStats
import com.example.ui.theme.LocalGlassTokens

@Composable
fun AvatarWithFrame(
    initials: String,
    frame: ProfileFrame,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (frame != ProfileFrame.NONE) {
                    Modifier.background(
                        Brush.sweepGradient(
                            colors = listOf(frame.primaryColor, frame.secondaryColor, frame.primaryColor)
                        )
                    ).padding(3.dp)
                } else Modifier.background(Color(0xFF27272A)).padding(1.5.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0xFF111114)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.take(2).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = if (frame != ProfileFrame.NONE) frame.primaryColor else Color.White
            )
        }
    }
}

@Composable
fun XpAndQuestsCard(
    stats: UnlockStats,
    gamesToday: Int,
    puzzlesToday: Int,
    capturesToday: Int,
    streakFreezes: Int = 1,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val quests = QuestGenerator.dailyQuests(gamesToday, puzzlesToday, capturesToday)
    val xpFraction = (stats.xpInLevel / 250f).coerceIn(0f, 1f)

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "LEVEL ${stats.level}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFBBF24)
                    )
                    Text(
                        "${stats.xpInLevel} / 250 XP to Level ${stats.level + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.subtleText
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${stats.xp} XP",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "$streakFreezes Streak Shield${if (streakFreezes == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF38BDF8)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { xpFraction },
                color = Color(0xFFFBBF24),
                trackColor = Color(0xFF27272A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(Modifier.height(2.dp))
            Text(
                "DAILY QUESTS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tokens.subtleText
            )

            quests.forEach { quest ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (quest.done) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFF18181B))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (quest.done) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (quest.done) Color(0xFF34D399) else quest.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            quest.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Text(
                        if (quest.done) "DONE" else "${quest.progress}/${quest.target}  +${quest.rewardXp}xp",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (quest.done) Color(0xFF34D399) else quest.accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileFramePicker(
    selectedFrame: ProfileFrame,
    playerLevel: Int,
    onSelectFrame: (ProfileFrame) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Avatar Frame", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileFrame.entries.forEach { frame ->
                    val unlocked = playerLevel >= frame.unlockLevel
                    val selected = frame == selectedFrame
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) frame.primaryColor.copy(alpha = 0.18f) else Color(0xFF18181B),
                        modifier = Modifier
                            .height(52.dp)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) frame.primaryColor else tokens.borderTop,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = unlocked) { onSelectFrame(frame) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.5.dp,
                                        Brush.linearGradient(listOf(frame.primaryColor, frame.secondaryColor)),
                                        CircleShape
                                    )
                            )
                            Text(
                                if (unlocked) frame.displayName else "${frame.displayName} (Lv ${frame.unlockLevel})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) Color.White else Color(0xFF71717A),
                                maxLines = 1
                            )
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF71717A), modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrophyCaseCard(
    stats: UnlockStats,
    rating: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val achievements = AchievementCatalog.evaluate(stats, rating)
    val unlockedCount = achievements.count { it.unlocked }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24))
                    Text("Trophy Case", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    "$unlockedCount / ${achievements.size}",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBBF24)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                achievements.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { ach ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (ach.unlocked) ach.accentColor.copy(alpha = 0.14f) else Color(0xFF141417),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (ach.unlocked) ach.accentColor.copy(alpha = 0.65f) else Color(0xFF27272A),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        ach.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ach.unlocked) ach.accentColor else Color(0xFF71717A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (ach.unlocked) "Unlocked" else "${ach.progress.coerceAtMost(ach.target)}/${ach.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ach.unlocked) Color(0xFFE4E4E7) else Color(0xFF52525B),
                                        fontFamily = FontFamily.Monospace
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

@Composable
fun PersonalStatsCard(
    eloHistory: List<Int>,
    whiteWins: Int,
    whiteGames: Int,
    blackWins: Int,
    blackGames: Int,
    stats: UnlockStats,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val whitePct = if (whiteGames > 0) (whiteWins * 100 / whiteGames) else 0
    val blackPct = if (blackGames > 0) (blackWins * 100 / blackGames) else 0

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF34D399))
                Text("Personal Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            // ELO Climb Sparkline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0D0D10))
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                if (eloHistory.size >= 2) {
                    val minElo = (eloHistory.minOrNull() ?: 1150) - 20
                    val maxElo = (eloHistory.maxOrNull() ?: 1250) + 20
                    val span = (maxElo - minElo).coerceAtLeast(10)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path()
                        eloHistory.forEachIndexed { idx, elo ->
                            val x = idx.toFloat() / (eloHistory.size - 1).coerceAtLeast(1) * size.width
                            val y = size.height - ((elo - minElo).toFloat() / span) * size.height
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            drawCircle(Color(0xFF34D399), radius = 4f, center = Offset(x, y))
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF34D399),
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "ELO: ${eloHistory.firstOrNull() ?: 1200}  ·  Play matches to plot your climb",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.subtleText
                        )
                    }
                }
            }

            // Quick stat chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniPill("White Win", "$whitePct%", Color(0xFFE4E4E7), Modifier.weight(1f))
                StatMiniPill("Black Win", "$blackPct%", Color(0xFF94A3B8), Modifier.weight(1f))
                StatMiniPill(
                    "Best Streak",
                    "${stats.bestWinStreak}",
                    Color(0xFFFB923C),
                    Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniPill(
                    "Fast Mate",
                    if (stats.fastestMateMoves > 0) "${stats.fastestMateMoves}m" else "--",
                    Color(0xFF38BDF8),
                    Modifier.weight(1f)
                )
                StatMiniPill("Captures", "${stats.capturesTotal}", Color(0xFFA78BFA), Modifier.weight(1f))
                StatMiniPill("Bosses", "${stats.bossStage}/7", Color(0xFFFBBF24), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatMiniPill(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF141417))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = tint, fontFamily = FontFamily.Monospace)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF71717A), maxLines = 1)
    }
}
