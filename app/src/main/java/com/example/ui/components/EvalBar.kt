package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.EvaluationResult
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens

@Composable
fun HorizontalEvalBar(
    evaluation: EvaluationResult?,
    modifier: Modifier = Modifier
) {
    val targetFraction = evaluation?.whiteAdvantageFraction() ?: 0.5f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "evalFraction"
    )
    val glass = LocalGlassTokens.current
    val scoreText = evaluation?.formatScore() ?: "0.0"
    val whiteLeading = (evaluation?.scoreCentipawns ?: 0) >= 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF151C28))
            .border(1.dp, glass.borderTop.copy(alpha = 0.5f), RoundedCornerShape(13.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedFraction)
                .background(Color(0xFFEFF4F8))
        )
        Text(
            text = scoreText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = if (whiteLeading) Color(0xFF0F172A) else Color(0xFFF8FAFC),
            modifier = Modifier
                .align(if (whiteLeading) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 10.dp)
        )
    }
}
