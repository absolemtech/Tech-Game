package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*

/**
 * Pantalla dedicada de Hitos/Logros (P2). Consulta ProgressionEngine como ÚNICA
 * fuente de progreso — nunca recalcula reglas de hitos acá. Entrega sigue siendo
 * automática (evaluateAndGrantMilestones en GameViewModel); esta pantalla es
 * solo lectura, sin botón de reclamar.
 *
 * Orden: pendientes más próximos a completarse primero, completados al final.
 */
@Composable
fun MilestonesScreen(playerState: PlayerState, onBack: () -> Unit) {
    val milestones = MilestoneCatalog.milestones
    val (completed, pending) = milestones.partition { it.id in playerState.claimedMilestones }
    val orderedPending = pending.sortedBy { m ->
        val progress = ProgressionEngine.progressValue(playerState, m.condition)
        (m.target - progress).coerceAtLeast(0)
    }
    val ordered = orderedPending + completed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HITOS Y LOGROS",
                    color = AccentOrange,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${completed.size}/${milestones.size} completados",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.LightGray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ordered.forEach { milestone ->
            val progress = ProgressionEngine.progressValue(playerState, milestone.condition)
            val isCompleted = milestone.id in playerState.claimedMilestones
            MilestoneCard(milestone = milestone, progress = progress, isCompleted = isCompleted)
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MilestoneCard(milestone: Milestone, progress: Int, isCompleted: Boolean) {
    val fraction = (progress.toFloat() / milestone.target.toFloat()).coerceIn(0f, 1f)
    val accentColor = if (isCompleted) CyberGreen else NeonBlueGlow

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = milestone.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isCompleted) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CyberGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isCompleted) "Completado" else "En progreso",
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(milestone.description, color = Color.LightGray, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFF1A1F33), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(accentColor, RoundedCornerShape(4.dp))
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${progress.coerceAtMost(milestone.target)}/${milestone.target}",
                color = Color.Gray,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = rewardLabel(milestone.reward),
                color = AccentOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun rewardLabel(reward: RewardDescriptor): String {
    val parts = mutableListOf<String>()
    if (reward.gold > 0) parts += "+${reward.gold} oro"
    if (reward.xp > 0) parts += "+${reward.xp} XP"
    reward.componentId?.let { id ->
        HardwareCatalog.getItem(id)?.let { parts += it.name }
    }
    return "🎁 " + parts.joinToString(" · ")
}
