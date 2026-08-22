package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.WorkshopDeliveryResult

/** Las 3 vistas del Taller con Propósito (P3). No agrega un tab inferior nuevo. */
enum class WorkshopView { ARMAR, ENCARGOS, BUILDS }

private val WORKSHOP_SLOT_IDS = listOf("slot_1", "slot_2", "slot_3", "slot_4", "slot_5")

@Composable
fun WorkshopRecordHeader(playerState: PlayerState) {
    val record = playerState.bestWorkshopBuild
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RÉCORD PERSONAL DEL TALLER",
            color = Color.Gray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = if (record != null) "🏆 ${record.score} pts" else "Sin récord todavía",
            color = if (record != null) AccentOrange else Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WorkshopViewSelector(selected: WorkshopView, onSelect: (WorkshopView) -> Unit) {
    val options = listOf(
        WorkshopView.ARMAR to "Armar",
        WorkshopView.ENCARGOS to "Encargos",
        WorkshopView.BUILDS to "Mis Builds"
    )
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        options.forEachIndexed { index, (view, label) ->
            SegmentedButton(
                selected = selected == view,
                onClick = { onSelect(view) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
            ) {
                Text(label, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ActiveContractBanner(contract: WorkshopContract, evaluation: WorkshopEvaluation?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AccentOrange.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ENCARGO ACTIVO", color = AccentOrange, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(contract.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "+${contract.reward.gold}🪙 +${contract.reward.xp}XP",
                    color = AccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(contract.description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 15.sp)
            Spacer(modifier = Modifier.height(10.dp))
            evaluation?.checks?.forEach { check ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(
                        imageVector = if (check.satisfied) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = if (check.satisfied) CyberGreen else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = check.label,
                        color = if (check.satisfied) Color.LightGray else Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun WorkshopDeliveryResultDialog(delivery: WorkshopDeliveryResult, onDismiss: () -> Unit) {
    val ok = delivery.evaluation.satisfied
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (ok) "🐺 ¡Encargo entregado!" else "Todavía no cumple",
                color = if (ok) CyberGreen else CyberPink,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(delivery.contract.title, color = Color.White, fontWeight = FontWeight.Bold)
                if (ok) {
                    if (delivery.awardedNow) {
                        Text(
                            "+${delivery.contract.reward.gold} oro · +${delivery.contract.reward.xp} XP",
                            color = AccentOrange, fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text("Ya entregado antes — sin premio adicional.", color = Color.Gray, fontSize = 12.sp)
                    }
                    if (delivery.isNewRecord) {
                        Text("🏆 ¡Nuevo récord personal!", color = CyberGreen, fontWeight = FontWeight.Bold)
                    }
                    delivery.milestoneAwards.forEach {
                        Text("🏆 Hito desbloqueado: ${it.milestone.title}", color = NeonBlueGlow, fontSize = 12.sp)
                    }
                } else {
                    Text("Requisitos pendientes:", color = Color.LightGray, fontSize = 12.sp)
                    delivery.evaluation.checks.filter { !it.satisfied }.forEach {
                        Text("• ${it.label}", color = CyberPink, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Entendido", color = NeonBlueGlow, fontWeight = FontWeight.Bold) }
        },
        containerColor = CyberCardBg
    )
}

private fun requirementSummary(req: WorkshopRequirements): String {
    val parts = mutableListOf<String>()
    if (req.requireNoGpu) parts += "Sin GPU"
    req.minGpuVramGb?.let { parts += "GPU ≥${it}GB" }
    req.minRamGb?.let { parts += "RAM ≥${it}GB" }
    req.minStorageSizeGb?.let { parts += "Storage ≥${it}GB" }
    req.minStorageSpeedGhz?.let { parts += "SSD ≥${it}GB/s" }
    req.minPsuPowerW?.let { parts += "PSU ≥${it}W" }
    req.minCpuTier?.let { parts += "CPU ${it.name}+" }
    req.maxConsumptionW?.let { parts += "Consumo ≤${it}W" }
    req.maxWarnings?.let { parts += "$it advertencias máx" }
    req.maxTotalValue?.let { parts += "Presupuesto ≤$it" }
    parts += "Score ≥${req.minScore}"
    return parts.joinToString(" · ")
}

@Composable
fun WorkshopContractsView(viewModel: GameViewModel, playerState: PlayerState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        items(WorkshopContractCatalog.contracts) { contract ->
            val status = WorkshopContractEngine.status(contract, playerState)
            ContractCard(
                contract = contract,
                status = status,
                onSelect = {
                    if (status != WorkshopContractStatus.LOCKED) viewModel.selectWorkshopContract(contract.id)
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ContractCard(contract: WorkshopContract, status: WorkshopContractStatus, onSelect: () -> Unit) {
    val accent = when (status) {
        WorkshopContractStatus.LOCKED -> Color.Gray
        WorkshopContractStatus.AVAILABLE -> NeonBlueGlow
        WorkshopContractStatus.ACTIVE -> AccentOrange
        WorkshopContractStatus.REPEAT_ACTIVE -> AccentOrange
        WorkshopContractStatus.COMPLETED -> CyberGreen
    }
    val statusLabel = when (status) {
        WorkshopContractStatus.LOCKED -> "Bloqueado"
        WorkshopContractStatus.AVAILABLE -> "Disponible"
        WorkshopContractStatus.ACTIVE -> "Activo"
        WorkshopContractStatus.REPEAT_ACTIVE -> "Repitiendo…"
        WorkshopContractStatus.COMPLETED -> "Nuevo pedido"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (status != WorkshopContractStatus.LOCKED) Modifier.clickable(onClick = onSelect) else Modifier)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nivel ${contract.level} · ${contract.title}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(statusLabel, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(contract.description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 15.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(requirementSummary(contract.requirements), color = NeonBlueGlow.copy(alpha = 0.8f), fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            val isRepeat = status == WorkshopContractStatus.COMPLETED || status == WorkshopContractStatus.REPEAT_ACTIVE
            val displayGold = if (isRepeat) (contract.reward.gold * RewardRules.REPEAT_CONTRACT_REWARD_MULTIPLIER).toInt() else contract.reward.gold
            val displayXp = if (isRepeat) (contract.reward.xp * RewardRules.REPEAT_CONTRACT_REWARD_MULTIPLIER).toInt() else contract.reward.xp
            Text(
                "🎁 +$displayGold oro · +$displayXp XP" + if (isRepeat) " (repetición, 70%)" else "",
                color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
            )
            if (status == WorkshopContractStatus.LOCKED) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Requiere nivel ${contract.level}" + (contract.prerequisiteId?.let { " y completar el encargo anterior" } ?: ""),
                    color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun WorkshopBuildsView(viewModel: GameViewModel, playerState: PlayerState) {
    var dialog by remember { mutableStateOf<BuildSlotDialog?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        itemsIndexed(WORKSHOP_SLOT_IDS) { index, slotId ->
            val saved = playerState.savedWorkshopBuilds[slotId]
            val missingCount = saved?.snapshot?.componentIds?.values?.count {
                HardwareCatalog.getItem(it) == null || it !in playerState.inventoryItemIds
            } ?: 0
            BuildSlotCard(
                slotIndex = index + 1,
                saved = saved,
                missingCount = missingCount,
                onSaveOrReplace = { dialog = BuildSlotDialog.SaveOrReplace(slotId, saved?.name ?: "") },
                onRename = { saved?.let { dialog = BuildSlotDialog.Rename(slotId, it.name) } },
                onLoad = { dialog = BuildSlotDialog.Load(slotId) },
                onDelete = { dialog = BuildSlotDialog.Delete(slotId) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    when (val d = dialog) {
        is BuildSlotDialog.SaveOrReplace -> {
            var name by remember(d.slotId) { mutableStateOf(d.initialName) }
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("Guardar build aquí", color = Color.White) },
                text = {
                    Column {
                        Text("Reemplaza lo que hubiera en este espacio con tu armado actual.", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 24) name = it },
                            label = { Text("Nombre (vacío = Build N)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.saveWorkshopBuild(d.slotId, name)
                        dialog = null
                    }) { Text("Guardar", color = CyberGreen, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar", color = Color.Gray) } },
                containerColor = CyberCardBg
            )
        }
        is BuildSlotDialog.Rename -> {
            var name by remember(d.slotId) { mutableStateOf(d.initialName) }
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("Renombrar build", color = Color.White) },
                text = {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 24) name = it },
                        label = { Text("Nombre (1-24 caracteres)") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.renameWorkshopBuild(d.slotId, name)
                        dialog = null
                    }) { Text("Guardar", color = NeonBlueGlow, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar", color = Color.Gray) } },
                containerColor = CyberCardBg
            )
        }
        is BuildSlotDialog.Load -> {
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("¿Cargar esta build?", color = Color.White) },
                text = { Text("Esto reemplaza tu armado ACTUAL en la pestaña Armar por el guardado acá.", color = Color.LightGray) },
                confirmButton = {
                    TextButton(onClick = { viewModel.loadWorkshopBuild(d.slotId); dialog = null }) {
                        Text("Cargar", color = NeonBlueGlow, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar", color = Color.Gray) } },
                containerColor = CyberCardBg
            )
        }
        is BuildSlotDialog.Delete -> {
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("¿Borrar esta build?", color = Color.White) },
                text = { Text("Esta acción no se puede deshacer.", color = Color.LightGray) },
                confirmButton = {
                    TextButton(onClick = { viewModel.deleteWorkshopBuild(d.slotId); dialog = null }) {
                        Text("Borrar", color = CyberPink, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar", color = Color.Gray) } },
                containerColor = CyberCardBg
            )
        }
        null -> Unit
    }
}

private sealed class BuildSlotDialog {
    data class SaveOrReplace(val slotId: String, val initialName: String) : BuildSlotDialog()
    data class Rename(val slotId: String, val initialName: String) : BuildSlotDialog()
    data class Load(val slotId: String) : BuildSlotDialog()
    data class Delete(val slotId: String) : BuildSlotDialog()
}

@Composable
private fun BuildSlotCard(
    slotIndex: Int,
    saved: SavedWorkshopBuild?,
    missingCount: Int = 0,
    onSaveOrReplace: () -> Unit,
    onRename: () -> Unit,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CyberDarkBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("SLOT $slotIndex", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            if (saved == null) {
                Text(
                    text = "Vacío",
                    color = Color.LightGray.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(
                    onClick = onSaveOrReplace,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = HyperBlue)
                ) { Text("GUARDAR BUILD ACTUAL", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(saved.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (missingCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(CyberPink.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Faltan $missingCount componentes", color = CyberPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "Score histórico: ${saved.snapshot.score} pts · Valor: ${saved.snapshot.totalValue} · Consumo: ${saved.snapshot.powerConsumption}W",
                    color = NeonBlueGlow.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
                val pieceNames = saved.snapshot.componentIds.values.mapNotNull { HardwareCatalog.getItem(it)?.name }
                Text(
                    text = pieceNames.joinToString(" · "),
                    color = Color.Gray,
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onLoad, enabled = missingCount == 0, modifier = Modifier.weight(1f)) {
                        Text(if (missingCount == 0) "Cargar" else "Incompleta", fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = onRename, modifier = Modifier.weight(1f)) {
                        Text("Renombrar", fontSize = 11.sp)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    OutlinedButton(onClick = onSaveOrReplace, modifier = Modifier.weight(1f)) {
                        Text("Reemplazar", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, CyberPink)
                    ) {
                        Text("Borrar", color = CyberPink, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
