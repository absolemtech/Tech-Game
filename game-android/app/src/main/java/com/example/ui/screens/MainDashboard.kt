package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AlignHorizontalLeft
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.MatchCard

enum class MainTab {
    ROUTE,      // Duolingo-style learning path
    WORKBENCH,  // Virtual PC hardware builder shop
    MINIGAMES,  // Quick matcher & client support tickets
    INVENTORY   // Cargo stock & parts gacha shop
}

@Composable
fun MainDashboard(
    viewModel: GameViewModel,
    appPreferences: AppPreferences,
    onUpdatePreferences: (AppPreferences) -> Unit,
    onResetPreferences: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerState by viewModel.playerState.collectAsState()
    val activeLesson by viewModel.activeLesson.collectAsState()
    val lessonSummary by viewModel.lessonSummary.collectAsState()
    val mentorAdvice by viewModel.mentorAdvice.collectAsState()
    val recentGachaItem by viewModel.recentGachaItem.collectAsState()
    val showChestAnim by viewModel.showChestAnim.collectAsState()
    val saveIntegrityNotice by viewModel.saveIntegrityNotice.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.ROUTE) }
    var isMentorExpanded by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var showMilestones by remember { mutableStateOf(false) }
    // Hoisted here (not inside LearningRouteTab) so scroll position survives
    // activeLesson/lessonSummary overlays unmounting the tab, and rememberSaveable
    // so it survives Activity recreation too.
    val routeListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    // Edge to edge container with custom cyber backdrop
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberDarkBg, Color(0xFF070914))
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // --- PERSISTENT USER HUB / STATS BAR ---
            StatsHeaderBar(
                playerState = playerState,
                onResetClick = { viewModel.resetProgress() },
                onSettingsClick = { showSettings = true },
                onMilestonesClick = { showMilestones = true }
            )

            // --- AVISO NO BLOQUEANTE DE INTEGRIDAD DE GUARDADO (P4.2.2) ---
            saveIntegrityNotice?.let { notice ->
                SaveIntegrityBanner(
                    message = notice,
                    onDismiss = { viewModel.dismissSaveIntegrityNotice() }
                )
            }

            // --- LOBAL MENTOR ("EL LOBO" 🐺) WIDGET ---
            MentorLoboBanner(
                adviceText = mentorAdvice,
                isExpanded = isMentorExpanded,
                onToggleExpand = { isMentorExpanded = !isMentorExpanded }
            )

            // --- MAIN VIEWPORT SWITCHER ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (showSettings) {
                    // Ajustes (accesibilidad + audio) — máxima prioridad, accesible siempre.
                    SettingsScreen(
                        preferences = appPreferences,
                        onUpdate = onUpdatePreferences,
                        onReset = onResetPreferences,
                        onBack = { showSettings = false }
                    )
                } else if (showMilestones) {
                    MilestonesScreen(
                        playerState = playerState,
                        onBack = { showMilestones = false }
                    )
                } else if (activeLesson != null) {
                    // Full screen interactive lesson session OVERRIDES main tabs
                    ActiveLessonScreen(
                        viewModel = viewModel,
                        lesson = activeLesson!!
                    )
                } else if (lessonSummary != null) {
                    // Resumen final del nivel: estrellas, recompensas y repaso educativo
                    LessonSummaryScreen(
                        summary = lessonSummary!!,
                        onRetry = { viewModel.retryLessonFromSummary() },
                        onContinue = { viewModel.dismissLessonSummary() }
                    )
                } else {
                    when (currentTab) {
                        MainTab.ROUTE -> LearningRouteTab(
                            playerState = playerState,
                            onLessonSelect = { viewModel.startLesson(it) },
                            listState = routeListState
                        )
                        MainTab.WORKBENCH -> PCWorkbenchTab(
                            viewModel = viewModel,
                            playerState = playerState
                        )
                        MainTab.MINIGAMES -> MinigamesHubTab(
                            viewModel = viewModel
                        )
                        MainTab.INVENTORY -> InventoryStoreTab(
                            viewModel = viewModel,
                            playerState = playerState
                        )
                    }
                }
            }

            // --- NAVIGATION CONTROLLER ---
            if (!showSettings && !showMilestones && activeLesson == null && lessonSummary == null) {
                BottomNavController(
                    selectedTab = currentTab,
                    onTabSelected = {
                        viewModel.playButtonClick()
                        currentTab = it
                    }
                )
            }
        }

        // --- GACHA REVEAL DIALOGUE ---
        if (recentGachaItem != null) {
            GachaRevealDialog(
                item = recentGachaItem!!,
                onDismiss = { viewModel.dismissGachaDialog() }
            )
        }

        // --- CHEST SPARKLING REVEAL ANIM OVERLAY ---
        if (showChestAnim) {
            ChestOpeningOverlay()
        }
    }
}

// ==========================================
// 0. AVISO DE INTEGRIDAD DE GUARDADO (P4.2.2 — no bloqueante)
// ==========================================
@Composable
fun SaveIntegrityBanner(message: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("save_integrity_banner"),
        colors = CardDefaults.cardColors(containerColor = AccentOrange.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar aviso", tint = Color.White)
            }
        }
    }
}

// ==========================================
// 1. TOP STATS HUB BAR
// ==========================================
@Composable
fun StatsHeaderBar(
    playerState: PlayerState,
    onResetClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onMilestonesClick: () -> Unit
) {
    var showResetVerify by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .border(1.dp, CyberDarkBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Technical Level Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(NeonBlueGlow, HyperBlue)))
                    ) {
                        Text(
                            text = playerState.level.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = playerState.getRank(),
                            color = NeonBlueGlow,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Rango de Computación",
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }

                // Balance and Streaks
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gold Coins
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF221A15))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Monedas",
                            tint = AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = playerState.gold.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    // Streak Count
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFFF1A40).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Racha",
                            tint = Color(0xFFFF5500),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${playerState.streak}d",
                            color = Color(0xFFFFCC00),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    // Hitos/Logros
                    IconButton(
                        onClick = onMilestonesClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Hitos y logros",
                            tint = AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Ajustes (incluye Acerca de / Legal)
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = NeonBlueGlow,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Reset button
                    IconButton(
                        onClick = { showResetVerify = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Technical XP Progress bar
            val currentXp = playerState.xp
            val neededXp = playerState.xpNeeded
            val progressFraction = (currentXp.toFloat() / neededXp.toFloat()).coerceIn(0f, 1f)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "XP",
                    color = NeonBlueGlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.width(20.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF20253D))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(HyperBlue, NeonBlueGlow)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$currentXp/$neededXp",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showResetVerify) {
        AlertDialog(
            onDismissRequest = { showResetVerify = false },
            title = { Text("¿Deseas reiniciar?", color = Color.White) },
            text = { Text("Esto borrará todo tu inventario desbloqueado y progreso de niveles.", color = Color.LightGray) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetClick()
                        showResetVerify = false
                    }
                ) {
                    Text("Reiniciar", color = CyberPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetVerify = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            containerColor = CyberCardBg
        )
    }
}

// ==========================================
// 2. IA MENTOR: EL LOBO WOLF BALLOON
// ==========================================
@Composable
fun MentorLoboBanner(
    adviceText: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131525)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Neon Wolf head avatar representation
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, NeonBlueGlow, RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F1225)),
                contentAlignment = Alignment.Center
            ) {
                // Interactive cute animated cyberwolf vector text
                Text(
                    text = "🐺",
                    fontSize = 24.sp,
                )
                // glowing check
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CyberGreen)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Abso • Mentor IA 🐺",
                        color = NeonBlueGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expandir",
                        tint = NeonBlueGlow,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = adviceText,
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (!isExpanded) {
                    Text(
                        text = adviceText,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. TAB 1: RUTA DE APRENDIZAJE (DUOLINGO PATH)
// ==========================================
@Composable
fun LearningRouteTab(
    playerState: PlayerState,
    onLessonSelect: (LessonModule) -> Unit,
    listState: LazyListState
) {
    var selectedLessonForPopup by remember { mutableStateOf<LessonModule?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Group lessons by visual module (Module 1, 2, 3...)
        val modules = GameCurriculum.modules.groupBy { it.moduleNumber }.toSortedMap()

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
        ) {
            modules.forEach { (modNum, lessons) ->
                // Banner for Module section
                item(key = "module_header_$modNum") {
                    val catTitleText = lessons.firstOrNull()?.title?.split(":")?.firstOrNull()?.uppercase() ?: "COMPONENTE"
                    val modTitle = "CATEGORÍA $modNum: $catTitleText"
                    val modDesc = when (modNum) {
                        1 -> "Cerebro de la PC. Domina sus capacidades lógicas."
                        2 -> "El corazón puro. Conoce el impacto del suministro eléctrico."
                        3 -> "Motor visual. Mide la potencia gráfica para tus texturas."
                        4 -> "La memoria activa. Entiende sus latencias y arquitectura."
                        5 -> "Bóveda permanente. Entiende las tasas de transferencia absolutas."
                        9 -> "Combina sockets, velocidades y compatibilidad."
                        else -> "Profundiza en la estructura y función fundamental."
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .shadow(8.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = when (modNum) {
                                1 -> HyperBlue.copy(alpha = 0.25f)
                                2 -> CyberPink.copy(alpha = 0.2f)
                                else -> CyberGreen.copy(alpha = 0.15f)
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            when (modNum) {
                                1 -> HyperBlue
                                2 -> CyberPink
                                else -> CyberGreen
                            }.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = modTitle,
                                color = when (modNum) {
                                    1 -> NeonBlueGlow
                                    2 -> CyberPink
                                    else -> CyberGreen
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = modDesc,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Vertical list of circular lesson nodes with Duolingo look (Alternating alignments)
                itemsIndexed(lessons, key = { _, lesson -> lesson.id }) { index, lesson ->
                    val isCompleted = playerState.completedLessonIds.contains(lesson.id)
                    
                    // Determine if the level is unlocked based on 70% per-category rule
                    val isUnlocked = if (modNum == modules.keys.firstOrNull() && index == 0) {
                        true
                    } else if (index == 0) {
                        val prevModNum = modules.keys.filter { it < modNum }.maxOrNull()
                        val prevLessons = prevModNum?.let { modules[it] } ?: emptyList()
                        val prevCompleted = prevLessons.count { playerState.completedLessonIds.contains(it.id) }
                        val required = (prevLessons.size * 0.7).toInt()
                        prevCompleted >= required || isCompleted
                    } else {
                        val prevLesson = lessons[index - 1]
                        playerState.completedLessonIds.contains(prevLesson.id) || isCompleted
                    }

                    // Alternating offset pattern (left align, middle, right align, etc.)
                    val bias = when (index % 3) {
                        0 -> Alignment.CenterHorizontally
                        1 -> Alignment.Start
                        else -> Alignment.End
                    }

                    // Simple draw dashed path effect between nodes
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = bias
                    ) {
                        Box(
                            modifier = Modifier
                                .clickable(enabled = isUnlocked) {
                                    selectedLessonForPopup = lesson
                                }
                                .shadow(
                                    elevation = if (isUnlocked) 8.dp else 0.dp,
                                    shape = CircleShape,
                                    ambientColor = NeonBlueGlow,
                                    spotColor = NeonBlueGlow
                                )
                                .size(78.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCompleted) {
                                        Brush.verticalGradient(listOf(CyberGreen, Color(0xFF007A3E)))
                                    } else if (isUnlocked) {
                                        Brush.verticalGradient(
                                            listOf(
                                                when (modNum) {
                                                    1 -> HyperBlue
                                                    2 -> CyberPink
                                                    else -> AccentOrange
                                                },
                                                Color(0xFF0F1228)
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(Color(0xFF282C40), Color(0xFF131522)))
                                    }
                                )
                                .border(
                                    3.dp,
                                    if (isCompleted) CyberGreen
                                    else if (isUnlocked) {
                                        when (modNum) {
                                            1 -> NeonBlueGlow
                                            2 -> CyberPink
                                            else -> AccentOrange
                                        }
                                    } else Color(0xFF383E60),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completada",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            } else if (isUnlocked) {
                                val nodeIcon = when (modNum) {
                                    1 -> Icons.Default.DeveloperBoard
                                    2 -> Icons.Default.Extension
                                    else -> Icons.Default.Build
                                }
                                Icon(
                                    imageVector = nodeIcon,
                                    contentDescription = "Iniciar",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Bloqueado",
                                    tint = Color.LightGray.copy(alpha = 0.5f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = lesson.title,
                            color = if (isUnlocked) Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 140.dp)
                        )
                        // Récord de estrellas del nivel (motiva el replay)
                        val stars = playerState.lessonStars[lesson.id] ?: 0
                        if (isCompleted) {
                            Text(
                                text = buildString { repeat(3) { append(if (it < stars) "★" else "☆") } },
                                color = if (stars > 0) AccentOrange else Color(0xFF3A4160),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // --- FLOATING POPUP BOTTOM DIALOG FOR SELECTED LESSON NODE ---
        if (selectedLessonForPopup != null) {
            val popupLesson = selectedLessonForPopup!!
            Dialog(onDismissRequest = { selectedLessonForPopup = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonBlueGlow.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LECCIÓN DESBLOQUEADA 🐺",
                            color = NeonBlueGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = popupLesson.title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = popupLesson.subtitle,
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Reward display
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFF0F1225), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = "Monedas",
                                        tint = AccentOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+${popupLesson.goldReward} Oro",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFF0F1225), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "XP",
                                        tint = NeonBlueGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+${popupLesson.xpReward} XP",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                onLessonSelect(popupLesson)
                                selectedLessonForPopup = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_lesson_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = HyperBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "¡EMPEZAR CLASE! 🚀",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        TextButton(onClick = { selectedLessonForPopup = null }) {
                            Text("Cerrar", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. ACTIVE LESSON PLAY SCREEN
// ==========================================
@Composable
fun ActiveLessonScreen(
    viewModel: GameViewModel,
    lesson: LessonModule
) {
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedIndex by viewModel.selectedOption.collectAsState()
    val isChecked by viewModel.isAnswerChecked.collectAsState()
    val isCorrect by viewModel.isAnswerCorrect.collectAsState()
    val sessionQuestions by viewModel.sessionQuestions.collectAsState()
    val comboCount by viewModel.comboCount.collectAsState()
    val isChallengePhase by viewModel.isChallengePhase.collectAsState()
    val timeLeft by viewModel.questionTimeLeft.collectAsState()
    val wasTimeout by viewModel.wasTimeout.collectAsState()

    // Shuffled per-session questions; fallback to raw data if not initialized
    val questions = if (sessionQuestions.isNotEmpty()) sessionQuestions else lesson.questions
    val totalQuestions = questions.size
    val currentQuestion = questions[currentIndex.coerceIn(0, totalQuestions - 1)]
    val progressPercent = ((currentIndex + 1).toFloat() / totalQuestions.toFloat())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Upper stats on Quiz
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.quitLesson() }) {
                Icon(Icons.Default.Close, contentDescription = "Salir", tint = Color.LightGray)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF1E243F))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressPercent)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(CyberPink)
                )
            }
            if (comboCount >= 2) {
                Text(
                    text = "🔥x$comboCount",
                    color = AccentOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Text(
                text = "${currentIndex + 1}/$totalQuestions",
                color = Color.LightGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Challenge banner + countdown (adaptive difficulty tier)
        if (isChallengePhase && timeLeft != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonBlueGlow, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = if ((timeLeft ?: 0) <= 5) CyberPink.copy(alpha = 0.15f) else NeonBlueGlow.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ DESAFÍO DE ABSO",
                        color = NeonBlueGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "⏱ ${timeLeft}s",
                        color = if ((timeLeft ?: 0) <= 5) CyberPink else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberDarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberCardBg.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isChallengePhase) "PREGUNTA DE DESAFÍO ⚡" else "PREGUNTA EDUCATIVA",
                    color = if (isChallengePhase) NeonBlueGlow else CyberPink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentQuestion.questionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Multiple choice list buttons
        currentQuestion.options.forEachIndexed { optIdx, optionText ->
            val isSelectedOpt = selectedIndex == optIdx
            // En timeout NO se revela la correcta: se aprende en el resumen final
            val isOptionCorrect = currentQuestion.correctIndex == optIdx && !wasTimeout

            val cardBorderColor = if (isChecked) {
                if (isOptionCorrect) CyberGreen               // show correct green outline
                else if (isSelectedOpt) CyberPink            // show selected incorrect red outline
                else CyberDarkBorder
            } else {
                if (isSelectedOpt) NeonBlueGlow else CyberDarkBorder
            }

            val cardContainerBg = if (isChecked) {
                if (isOptionCorrect) CyberGreen.copy(alpha = 0.1f)
                else if (isSelectedOpt) CyberPink.copy(alpha = 0.1f)
                else Color(0xFF13162A)
            } else {
                if (isSelectedOpt) NeonBlueGlow.copy(alpha = 0.08f) else Color(0xFF13162A)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable(enabled = !isChecked) { viewModel.selectQuizOption(optIdx) }
                    .border(1.2.dp, cardBorderColor, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = cardContainerBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelectedOpt) {
                                    if (isChecked) if (isCorrect == true) CyberGreen else CyberPink else NeonBlueGlow
                                } else {
                                    Color(0xFF20264A)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A'.code + optIdx).toChar().toString(),
                            color = if (isSelectedOpt) Color.Black else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = optionText,
                        color = if (isChecked && isOptionCorrect) CyberGreen else Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = if (isChecked && isOptionCorrect) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(20.dp))

        // Quiz buttons
        if (!isChecked) {
            Button(
                onClick = { viewModel.checkQuizAnswer() },
                enabled = selectedIndex != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("verify_answer_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonBlueGlow,
                    disabledContainerColor = Color(0xFF1F2B40)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "COMPROBAR RESPUESTA ✔",
                    color = if (selectedIndex != null) Color.Black else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Button(
                onClick = { viewModel.nextQuizQuestion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("next_question_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCorrect == true) CyberGreen else Color.Gray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (currentIndex + 1 == totalQuestions) "COMPLETAR LECCIÓN 🎓" else "SIGUIENTE PREGUNTA ➜",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==========================================
// 4.5 RESUMEN FINAL DE NIVEL (estrellas + repaso educativo)
// ==========================================
@Composable
fun LessonSummaryScreen(
    summary: LessonSummary,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Encabezado con estrellas ---
        Text(
            text = if (summary.passed) "NIVEL SUPERADO" else "NIVEL FALLADO",
            color = if (summary.passed) CyberGreen else CyberPink,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = summary.lessonTitle,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row {
            repeat(3) { i ->
                Text(
                    text = if (i < summary.stars) "★" else "☆",
                    color = if (i < summary.stars) AccentOrange else Color(0xFF3A4160),
                    fontSize = 44.sp
                )
            }
        }
        Text(
            text = "Obtuviste ${summary.stars} de 3 estrellas" + if (summary.isNewBestStars) " — ¡nuevo récord! 🏆" else "",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        // --- Por qué esta puntuación (transparencia del sistema) ---
        Spacer(modifier = Modifier.height(14.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberDarkBorder, RoundedCornerShape(14.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberCardBg.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                summary.starReasons.forEach { reason ->
                    Text("• $reason", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                }
                summary.nextStarHint?.let { hint ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("🐺 $hint", color = NeonBlueGlow, fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
                }
            }
        }

        // --- Estadísticas del nivel ---
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryStat("✔ Correctas", "${summary.correctCount}/${summary.totalQuestions}", CyberGreen)
            SummaryStat("⏱ Tiempo", "${summary.totalTimeSec}s", NeonBlueGlow)
            SummaryStat("⏰ Timeouts", "${summary.timeoutCount}", if (summary.timeoutCount > 0) CyberPink else Color.LightGray)
        }

        // --- Recompensas ---
        if (summary.passed) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentOrange.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = AccentOrange.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("RECOMPENSAS", color = AccentOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    // Recompensa NETA de la lección (ya reducida: oro×50%, XP×85%) —
                    // separada de premios externos (hitos/módulo), que NO se reducen.
                    Text(
                        "🪙 +${summary.lessonNetGold} oro    ⚡ +${summary.lessonNetXp} XP",
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold
                    )
                    Text("Recompensa de la lección", color = Color.Gray, fontSize = 10.sp)
                    if (summary.bonusGold > 0) {
                        Text("Incluye combos y desafíos ya ajustados por balance.", color = Color.LightGray, fontSize = 12.sp)
                    }
                    if (summary.dailyBonusApplied) {
                        Text("🎁 Bonus diario x2 aplicado al oro", color = CyberGreen, fontSize = 12.sp)
                    }
                    val externalGold = summary.goldEarned - summary.lessonNetGold
                    if (externalGold > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "🎁 +$externalGold oro extra de premios externos (hitos/módulo, sin reducir)",
                            color = NeonBlueGlow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                    // Premio de módulo completo (pieza temática)
                    summary.moduleReward?.let { item ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏆", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "¡${summary.moduleRewardName} completado! Pieza especial: ${item.name}",
                                    color = NeonBlueGlow,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.tier.name} • Ya está en tu stock, úsalo en el Taller",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    // Hitos alcanzados
                    summary.milestonesUnlocked.forEach { award ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎯", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Hito: ${award.milestone.title}",
                                    color = AccentOrange,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val parts = buildList {
                                    if (award.milestone.reward.gold > 0) add("+${award.milestone.reward.gold} oro")
                                    if (award.milestone.reward.xp > 0) add("+${award.milestone.reward.xp} XP")
                                    award.component?.let { add(it.name) }
                                }
                                Text(
                                    text = parts.joinToString(" • "),
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Consejos de Abso: microaprendizaje, no corrección de examen (máx 3) ---
        if (summary.failedQuestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "🐺 CONSEJOS DE ABSO",
                color = NeonBlueGlow,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(6.dp))
            summary.failedQuestions.take(AbsoAdvisor.MAX_TIPS).forEachIndexed { i, result ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, NeonBlueGlow.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1422)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = AbsoAdvisor.tipFor(result, i),
                        color = Color(0xFFDCE6F5),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            val extra = summary.failedQuestions.size - AbsoAdvisor.MAX_TIPS
            if (extra > 0) {
                Text(
                    text = "+ $extra concepto${if (extra > 1) "s" else ""} más para repasar. Reintenta el nivel para dominarlos.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }
        }

        // --- Acciones ---
        Spacer(modifier = Modifier.height(18.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonBlueGlow)
            ) {
                Text(
                    text = if (summary.passed) "MEJORAR ★" else "REINTENTAR",
                    color = NeonBlueGlow,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (summary.passed) CyberGreen else Color(0xFF2A3150)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CONTINUAR ➜", color = if (summary.passed) Color.Black else Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = valueColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.Gray, fontSize = 11.sp)
    }
}

// ==========================================
// 5. TAB 2: TALLER VIRTUAL (WORKBENCH BUILDER)
// ==========================================
@Composable
fun PCWorkbenchTab(
    viewModel: GameViewModel,
    playerState: PlayerState
) {
    var workshopView by remember { mutableStateOf(WorkshopView.ARMAR) }

    Column(modifier = Modifier.fillMaxSize()) {
        WorkshopRecordHeader(playerState = playerState)
        WorkshopViewSelector(selected = workshopView, onSelect = { workshopView = it })

        Box(modifier = Modifier.weight(1f)) {
            when (workshopView) {
                WorkshopView.ARMAR -> WorkshopArmarView(viewModel = viewModel, playerState = playerState)
                WorkshopView.ENCARGOS -> WorkshopContractsView(viewModel = viewModel, playerState = playerState)
                WorkshopView.BUILDS -> WorkshopBuildsView(viewModel = viewModel, playerState = playerState)
            }
        }
    }
}

@Composable
private fun WorkshopArmarView(
    viewModel: GameViewModel,
    playerState: PlayerState
) {
    val activeCategorySelection by viewModel.activeCategorySelection.collectAsState()
    val deliveryResult by viewModel.workshopDeliveryResult.collectAsState()
    val isDelivering by viewModel.isDeliveringContract.collectAsState()
    var postLogs by remember { mutableStateOf<List<String>?>(null) }
    var bootSuccessState by remember { mutableStateOf<Boolean?>(null) }
    var showDeliverConfirm by remember { mutableStateOf(false) }
    val activeContract = playerState.activeWorkshopContractId?.let { WorkshopContractCatalog.findById(it) }

    val categories = listOf(
        ComponentType.MOTHERBOARD to "Placa Base",
        ComponentType.CPU to "Procesador (CPU)",
        ComponentType.RAM to "Memoria RAM",
        ComponentType.GPU to "Tarjeta Gráfica",
        ComponentType.STORAGE to "Almacenamiento",
        ComponentType.PSU to "Fuente de Poder",
        ComponentType.COOLER to "Refrigeración"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 44.dp)
        ) {
            // Header
            item {
                Text(
                    text = "ESTACIÓN DE ENSAMBLADO EN VIVO",
                    color = NeonBlueGlow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "Taller de PC Virtual",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // --- Encargo activo: checklist EN VIVO, sin necesidad de encender ---
            activeContract?.let { contract ->
                item {
                    val liveEvaluation = viewModel.evaluateWorkshopContract(contract.id)
                    ActiveContractBanner(contract = contract, evaluation = liveEvaluation)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Map each category to a custom slot item
            items(categories) { (type, label) ->
                val installedItem = playerState.assembledPcIds[type.name]?.let { HardwareCatalog.getItem(it) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(
                            1.dp,
                            if (installedItem != null) {
                                when (installedItem.tier) {
                                    ComponentTier.COMMON -> Color.Gray
                                    ComponentTier.RARE -> CyberGreen
                                    ComponentTier.EPIC -> CyberPink
                                    ComponentTier.LEGENDARY -> AccentOrange
                                }.copy(alpha = 0.5f)
                            } else CyberDarkBorder,
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (installedItem != null) CyberCardBg else Color(0xFF0C0E1E)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Slot Type Graphic
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF141A35)),
                            contentAlignment = Alignment.Center
                        ) {
                            val slotIcon = when (type) {
                                ComponentType.MOTHERBOARD -> Icons.Default.DeveloperBoard
                                ComponentType.CPU -> Icons.Default.Memory
                                ComponentType.RAM -> Icons.AutoMirrored.Filled.AlignHorizontalLeft
                                ComponentType.GPU -> Icons.Default.VideoLabel
                                ComponentType.STORAGE -> Icons.Default.Storage
                                ComponentType.PSU -> Icons.Default.Power
                                ComponentType.COOLER -> Icons.Default.FaceRetouchingNatural // close substitution for fans
                            }
                            Icon(
                                imageVector = slotIcon,
                                contentDescription = null,
                                tint = if (installedItem != null) NeonBlueGlow else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Text details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                color = Color.Gray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (installedItem != null) {
                                Text(
                                    text = installedItem.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // Render short spec
                                val specText = when (type) {
                                    ComponentType.CPU -> "Socket ${installedItem.socket} • ${installedItem.tdp}W TDP • ${installedItem.speedGh}GHz"
                                    ComponentType.MOTHERBOARD -> "${installedItem.formFactor} • Socket ${installedItem.socket} • ${installedItem.ramStandard}"
                                    ComponentType.RAM -> "${installedItem.sizeGb}GB • Standard ${installedItem.ramStandard}"
                                    ComponentType.GPU -> "${installedItem.vramGb}GB VRAM • TDP ${installedItem.tdp}W"
                                    ComponentType.STORAGE -> "${installedItem.sizeGb}GB • Frec: ${installedItem.speedGh} GB/s"
                                    ComponentType.PSU -> "Potencia: ${installedItem.psuPower}W"
                                    ComponentType.COOLER -> "Zócalos: ${installedItem.socket} • TDP Max: ${installedItem.maxTdpCooling}W"
                                }
                                Text(
                                    text = specText,
                                    color = NeonBlueGlow.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            } else {
                                Text(
                                    text = "Ninguno montado",
                                    color = Color.LightGray.copy(alpha = 0.5f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Light
                                )
                            }
                        }

                        // Button slots
                        Button(
                            onClick = { viewModel.selectComponentCategory(type) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (installedItem != null) CyberPink else HyperBlue
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (installedItem != null) "CAMBIAR" else "EQUIPAR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Power system boot trigger!
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val result = viewModel.runVirtualPcBoot()
                        postLogs = result.bootLog
                        bootSuccessState = result.isValid
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("power_on_pc_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color.Black)
                        Text(
                            text = "⚡ ADELANTE: ¡ENCENDER PC VALIDADOR! ⚡",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // --- Entregar a Abso: SOLO tras un encendido válido que cumple el encargo ---
            if (activeContract != null && bootSuccessState == true) {
                val evaluation = viewModel.evaluateWorkshopContract(activeContract.id)
                if (evaluation?.satisfied == true) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showDeliverConfirm = true },
                            enabled = !isDelivering,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("deliver_workshop_contract_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "🐺 ENTREGAR A ABSO",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // --- CONFIRMACIÓN: avisa qué piezas se van a retirar antes de entregar ---
        if (showDeliverConfirm) {
            val piecesToRemove = playerState.assembledPcIds.values.mapNotNull { HardwareCatalog.getItem(it) }
            AlertDialog(
                onDismissRequest = { showDeliverConfirm = false },
                title = { Text("Confirmar entrega", color = Color.White) },
                text = {
                    Column {
                        Text(
                            "Al entregar se van a retirar estas piezas de tu inventario (se conservan los duplicados y lo que no uses acá):",
                            color = Color.LightGray, fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        piecesToRemove.forEach {
                            Text("• ${it.name}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showDeliverConfirm = false
                        viewModel.deliverActiveWorkshopContract()
                    }) { Text("Entregar", color = AccentOrange, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeliverConfirm = false }) { Text("Cancelar", color = Color.Gray) }
                },
                containerColor = CyberCardBg
            )
        }

        // --- RESULTADO DE ENTREGA DE ENCARGO ---
        deliveryResult?.let { delivery ->
            WorkshopDeliveryResultDialog(delivery = delivery, onDismiss = { viewModel.dismissWorkshopDeliveryResult() })
        }

        // --- SUB SHEET FOR SELECTING ACTIVE CATEGORY COMPONENT ---
        if (activeCategorySelection != null) {
            val sType = activeCategorySelection!!
            
            // Filters user item ids from player state list that matches ComponentType
            val userInvent = playerState.inventoryItemIds
                .mapNotNull { HardwareCatalog.getItem(it) }
                .filter { it.type == sType }

            Dialog(onDismissRequest = { viewModel.selectComponentCategory(null) }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .border(1.dp, NeonBlueGlow.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Equipar: ${sType.name}",
                                color = NeonBlueGlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            IconButton(onClick = { viewModel.selectComponentCategory(null) }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.LightGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // "Remove active" item option
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable { viewModel.installComponentToBuild(sType, null) }
                                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.3f))
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "[ Retirar componente de ranura ]",
                                    color = CyberPink,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (userInvent.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No posees componentes de este tipo en stock.\n¡Compra un cofre en la tienda!",
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(userInvent) { hardware ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.installComponentToBuild(
                                                    sType,
                                                    hardware.id
                                                )
                                            }
                                            .border(
                                                1.dp,
                                                when (hardware.tier) {
                                                    ComponentTier.COMMON -> Color.Gray
                                                    ComponentTier.RARE -> CyberGreen
                                                    ComponentTier.EPIC -> CyberPink
                                                    ComponentTier.LEGENDARY -> AccentOrange
                                                }.copy(alpha = 0.3f),
                                                RoundedCornerShape(8.dp)
                                            ),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B203E))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = hardware.name,
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = hardware.tier.name,
                                                    color = when (hardware.tier) {
                                                        ComponentTier.COMMON -> Color.LightGray
                                                        ComponentTier.RARE -> CyberGreen
                                                        ComponentTier.EPIC -> CyberPink
                                                        ComponentTier.LEGENDARY -> AccentOrange
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = hardware.description,
                                                color = Color.LightGray,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                modifier = Modifier.padding(top = 4.dp)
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

        // --- SUB SHEET FOR BOOT TERMINAL SIMULATION LOGS ---
        // CRASH FIX: capturamos el estado en locales inmutables ANTES de entrar al
        // Dialog. El contenido del Dialog vive en una subcomposición que puede
        // recomponerse después de que postLogs vuelva a null (al cerrar): un
        // acceso `postLogs!!` ahí dentro producía NPE y cerraba la app.
        val bootLogsSnapshot = postLogs
        if (bootLogsSnapshot != null) {
            val bootOk = bootSuccessState == true
            Dialog(onDismissRequest = { postLogs = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                        .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF03050B)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🖥️ POST BOOT CONSOLE",
                                color = CyberGreen,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            IconButton(onClick = { postLogs = null }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Render cascaded logs scrolling box
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.Black)
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp))
                                .padding(10.dp)
                        ) {
                            items(bootLogsSnapshot) { logLine ->
                                Text(
                                    text = logLine,
                                    color = if (logLine.contains("❌") || logLine.contains("FAILED") || logLine.contains("🔴")) CyberPink 
                                            else if (logLine.contains("⚠️")) AccentOrange
                                            else if (logLine.contains("✅") || logLine.contains("✔") || logLine.contains("EXITO")) CyberGreen 
                                            else Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { postLogs = null },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (bootOk) CyberGreen else CyberPink
                            )
                        ) {
                            Text(
                                text = if (bootOk) "¡FABULOSO! DE ACUERDO 🚀" else "CONFORME, VOLVER A CONFIGURAR 🛠️",
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. TAB 3: MINIJUEGOS HUB
// ==========================================
@Composable
fun MinigamesHubTab(
    viewModel: GameViewModel
) {
    var activeMinigameType by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeMinigameType == "MATCHER") {
            ConceptMatcherGameScreen(
                viewModel = viewModel,
                onBack = { viewModel.stopMatcher(); activeMinigameType = null }
            )
        } else if (activeMinigameType == "TRIAGE") {
            TriageDiagnosticGameScreen(
                viewModel = viewModel,
                onBack = { activeMinigameType = null }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 44.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intro Header
                item {
                    Text(
                        text = "ENTRENAMIENTO INTERACTIVO",
                        color = NeonBlueGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Sala de Práctica Tech",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Gana experiencia rápida entrenando tu cerebro con minijuegos dinámicos.",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Minigame Option 1: Concept Matcher
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startMatcherFresh()
                                activeMinigameType = "MATCHER"
                            }
                            .border(1.dp, HyperBlue.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(HyperBlue.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "⚡ ADELANTE: CONCEPTO RÁPIDO",
                                        color = NeonBlueGlow,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MonetizationOn, null, tint = AccentOrange, modifier = Modifier.size(14.dp))
                                    Text(" +25 O", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Unir Conceptos Técnicos",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Duolingo-style. Empareja piezas como CPU, RAM, Cooler, Sockets con sus descripciones de hardware apropiadas.",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "¡Jugar ahora ➜",
                                color = NeonBlueGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Minigame Option 2: Customer Triage
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startTriageGame()
                                activeMinigameType = "TRIAGE"
                            }
                            .border(1.dp, CyberPink.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(CyberPink.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "🔍 DETECTIVE DE PCs",
                                        color = CyberPink,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MonetizationOn, null, tint = AccentOrange, modifier = Modifier.size(14.dp))
                                    Text(" +25-60 O", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Diagnóstico Técnico",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Clientes exponen fallos graves en su PC. Lee beeps, analiza temperaturas y diagnostica si tienen overclock, falta de pasta o fuentes limitadas.",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Ingresar a Soporte Técnico ➜",
                                color = CyberPink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6.a CONCEPT MATCHER SUB-SCREEN
// ==========================================
@Composable
fun ConceptMatcherGameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val leftCards = viewModel.leftCards
    val rightCards = viewModel.rightCards
    val matcherCompleted by viewModel.matcherCompleted.collectAsState()
    val matcherTimedOut by viewModel.matcherTimedOut.collectAsState()
    val timeLeft by viewModel.matcherTimeLeft.collectAsState()
    val round by viewModel.matcherRound.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "UNIR CONCEPTOS",
                    color = HyperBlue,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
                Text(
                    text = when {
                        round <= 0 -> "Nivel básico"
                        round == 1 -> "Nivel intermedio"
                        round == 2 -> "Nivel avanzado"
                        else -> "Nivel experto"
                    } + " · Ronda ${round + 1}",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
            // Reloj visible (rojo en los últimos 5s)
            if (!matcherCompleted && !matcherTimedOut) {
                Text(
                    text = "⏱ ${timeLeft}s",
                    color = if (timeLeft <= 5) CyberPink else NeonBlueGlow,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Color.LightGray)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (matcherCompleted) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏅 ¡RONDA COMPLETADA! 🏅", color = CyberGreen, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Uniste todos los conceptos. La próxima ronda sube de dificultad.",
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.setupMatcherGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = HyperBlue)
                    ) {
                        Text("Siguiente ronda ➜")
                    }
                }
            }
        } else if (matcherTimedOut) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⏰ ¡TIEMPO AGOTADO!", color = CyberPink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No lograste unir todo a tiempo. Repasa las descripciones y reintenta.",
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.setupMatcherGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                    ) {
                        Text("Reintentar ronda 🔁", color = Color.Black)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left column: Concepts
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(leftCards) { card ->
                        MatcherItemCard(card = card, onClick = { viewModel.selectMatcherCard(card) })
                    }
                }

                // Right column: Definitions
                LazyColumn(
                    modifier = Modifier.weight(1.3f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rightCards) { card ->
                        MatcherItemCard(card = card, onClick = { viewModel.selectMatcherCard(card) })
                    }
                }
            }
        }
    }
}

@Composable
fun MatcherItemCard(
    card: MatchCard,
    onClick: () -> Unit
) {
    val isMatched = card.isMatched
    val isSelected = card.isSelected

    val itemBorderColor = if (isMatched) CyberGreen.copy(alpha = 0.4f)
    else if (isSelected) NeonBlueGlow
    else Color.DarkGray

    val containerBgColor = if (isMatched) CyberGreen.copy(alpha = 0.15f)
    else if (isSelected) NeonBlueGlow.copy(alpha = 0.1f)
    else CyberCardBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(enabled = !isMatched) { onClick() }
            .border(1.2.dp, itemBorderColor, RoundedCornerShape(12.dp))
            .shadow(if (isSelected) 4.dp else 0.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = containerBgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = card.text,
                color = if (isMatched) CyberGreen else Color.White,
                fontSize = if (card.isLeft) 13.sp else 11.sp,
                lineHeight = 15.sp,
                fontWeight = if (isMatched || isSelected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ==========================================
// 6.b TRIAGE / SOPORTE CLIENTES SUB-SCREEN
// ==========================================
@Composable
fun TriageDiagnosticGameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val activeIdx by viewModel.currentTriageIndex.collectAsState()
    val turn by viewModel.currentTriageTurn.collectAsState()
    val selectedIndex by viewModel.selectedTriageOption.collectAsState()
    val isChecked by viewModel.isTriageChecked.collectAsState()
    val isCorrect by viewModel.isTriageCorrect.collectAsState()
    val sequenceCompleted by viewModel.isTriageSequenceCompleted.collectAsState()

    // --- ESTADO TERMINAL: secuencia completada (cierre explícito, sin loop) ---
    if (sequenceCompleted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🛠️🐺", fontSize = 52.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "GUARDIA TÉCNICA COMPLETADA",
                color = CyberGreen,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Resolviste los ${turn.size} casos de este turno, del nivel principiante al avanzado. Abso está orgulloso.",
                color = Color.LightGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("VOLVER A LA SALA DE PRÁCTICA ➜", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { viewModel.startTriageGame() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonBlueGlow)
            ) {
                Text("REPETIR SECUENCIA 🔁", color = NeonBlueGlow, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val ticket = turn.getOrNull(activeIdx) ?: return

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
                    text = "DIAGNÓSTICO TÉCNICO",
                    color = CyberPink,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Caso ${activeIdx + 1} de ${turn.size} • ${ticket.difficulty}",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.LightGray)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Diagnostic Support Ticket Card Visual design
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberPink.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF140F22)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF281F40)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ticket.avatarEmoji, fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(ticket.customerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Incidente: ${ticket.title}", color = CyberPink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF25131A), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(ticket.difficulty, color = CyberPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = Color.DarkGray.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = '"' + ticket.description + '"',
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "🚨 SÍNTOMAS REGISTRADOS:",
                    color = AccentOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
                Text(
                    text = ticket.symptoms,
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SOLUCIONAR DIAGNÓSTICO:",
            color = Color.Gray,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // Render diagnosis clickable options
        ticket.options.forEachIndexed { idx, optionText ->
            val isSelected = selectedIndex == idx
            // Solo revelar la correcta si ACERTÓ: en fallo hay reintento, y ver
            // la respuesta convertiría el reintento en victoria gratis.
            val isOptionCorrect = ticket.correctIndex == idx && isCorrect == true

            val cardBorderColor = if (isChecked) {
                if (isOptionCorrect) CyberGreen
                else if (isSelected) CyberPink
                else Color.Transparent
            } else {
                if (isSelected) NeonBlueGlow else Color.Transparent
            }

            val cardBg = if (isChecked) {
                if (isOptionCorrect) CyberGreen.copy(alpha = 0.1f)
                else if (isSelected) CyberPink.copy(alpha = 0.1f)
                else Color(0xFF13162C)
            } else {
                if (isSelected) NeonBlueGlow.copy(alpha = 0.08f) else Color(0xFF13162C)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable(enabled = !isChecked) { viewModel.selectTriageOption(idx) }
                    .border(1.2.dp, cardBorderColor, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) NeonBlueGlow else Color(0xFF232A4E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (idx + 1).toString(),
                            color = if (isSelected) Color.Black else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = optionText,
                        color = if (isChecked && isOptionCorrect) CyberGreen else Color.White,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!isChecked) {
            Button(
                onClick = { viewModel.checkTriageAnswer() },
                enabled = selectedIndex != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("verify_triage_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberPink,
                    disabledContainerColor = Color(0xFF281F2F)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "EMITIR DIAGNÓSTICO ✔",
                    color = if (selectedIndex != null) Color.White else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            // Fallo -> reintento del mismo caso (sin avance); éxito -> avanza o cierra
            val failed = isCorrect == false
            Button(
                onClick = { viewModel.nextTriageCase() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("next_triage_button"),
                colors = ButtonDefaults.buttonColors(containerColor = if (failed) AccentOrange else CyberGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = when {
                        failed -> "REINTENTAR ESTE CASO 🔁"
                        activeIdx + 1 == turn.size -> "CERRAR LA GUARDIA TÉCNICA 🎉"
                        else -> "ATENDER SIGUIENTE CASO ➜"
                    },
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==========================================
// 7. TAB 4: STOCK INVENTARIO & TIENDA COFRES
// ==========================================
@Composable
fun InventoryStoreTab(
    viewModel: GameViewModel,
    playerState: PlayerState
) {
    var subTabState by remember { mutableStateOf(0) } // 0 = Stock owned, 1 = Gacha Store
    var activeComponentFilter by remember { mutableStateOf<ComponentType?>(null) }
    var inspectedItem by remember { mutableStateOf<HardwareItem?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Upper switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { subTabState = 0 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (subTabState == 0) HyperBlue else Color(0xFF1B233D)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("MI ALMACÉN (STOCK)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Button(
                onClick = { subTabState = 1 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (subTabState == 1) HyperBlue else Color(0xFF1B233D)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("TIENDA DE COFRES", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        if (subTabState == 0) {
            // STOCK INVENTORY VIEW — agrupado por id, 1 card por ítem único + cantidad.
            val quantitiesById = playerState.inventoryItemIds.groupingBy { it }.eachCount()
            val fullStockObjects = quantitiesById.keys
                .mapNotNull { HardwareCatalog.getItem(it) }
                .sortedWith(compareBy({ it.type.name }, { it.tier.ordinal }, { it.name }))

            // Sub horizontal list of visual category filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = activeComponentFilter == null,
                        onClick = { activeComponentFilter = null },
                        label = { Text("Todos", fontSize = 11.sp) }
                    )
                }
                items(ComponentType.values()) { type ->
                    FilterChip(
                        selected = activeComponentFilter == type,
                        onClick = { activeComponentFilter = type },
                        label = { Text(type.name, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val filteredStock = if (activeComponentFilter == null) {
                fullStockObjects
            } else {
                fullStockObjects.filter { it.type == activeComponentFilter }
            }

            if (filteredStock.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No posees componentes de este tipo guardados.\n¡Compra un cofre premium para poblar el stock!",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredStock) { hardwareItem ->
                        val quantity = quantitiesById[hardwareItem.id] ?: 1
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectedItem = hardwareItem }
                                .border(
                                    1.dp,
                                    when (hardwareItem.tier) {
                                        ComponentTier.COMMON -> Color.Gray
                                        ComponentTier.RARE -> CyberGreen
                                        ComponentTier.EPIC -> CyberPink
                                        ComponentTier.LEGENDARY -> AccentOrange
                                    }.copy(alpha = 0.3f),
                                    RoundedCornerShape(10.dp)
                                ),
                            colors = CardDefaults.cardColors(containerColor = CyberCardBg)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = hardwareItem.tier.name,
                                        color = when (hardwareItem.tier) {
                                            ComponentTier.COMMON -> Color.LightGray
                                            ComponentTier.RARE -> CyberGreen
                                            ComponentTier.EPIC -> CyberPink
                                            ComponentTier.LEGENDARY -> AccentOrange
                                        },
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    if (quantity > 1) {
                                        Box(
                                            modifier = Modifier
                                                .background(HyperBlue.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text("x$quantity", color = NeonBlueGlow, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = hardwareItem.name,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = hardwareItem.type.name,
                                    color = NeonBlueGlow,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hardwareItem.description,
                                    color = Color.LightGray,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // GACHA CHESTS SHOP VIEW
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "COFRES DISPONIBLES",
                        color = AccentOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                }

                // Normal/Free chest claim
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NeonBlueGlow.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Sparkling chest representation
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0C1027)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📦", fontSize = 38.sp)
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cofre de Componentes",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Costo: ${RewardRules.CHEST_PRICE} Monedas",
                                        color = AccentOrange,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (playerState.claimsRemaining > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${playerState.claimsRemaining} GRATIS",
                                                color = CyberGreen,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = chestAvailabilityCopy(playerState.level),
                                    color = Color.LightGray,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.triggerChestOpen() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("open_chest_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                        ) {
                            Text(
                                text = if (playerState.claimsRemaining > 0) "¡RECLAMAR COFRE GRATIS! 🎁" else "COMPRAR COFRE (${RewardRules.CHEST_PRICE} ORO) 🔓",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // --- MODAL DE INSPECCIÓN DE COMPONENTE (colección + aprendizaje) ---
        inspectedItem?.let { item ->
            ComponentDetailDialog(
                item = item,
                sellableQuantity = viewModel.sellableQuantity(item.id),
                onSellOne = { viewModel.sellDuplicate(item.id, sellAll = false) },
                onSellAllDuplicates = { viewModel.sellDuplicate(item.id, sellAll = true) },
                onDismiss = { inspectedItem = null }
            )
        }
    }
}

private val TIER_LABEL_ES = mapOf(
    ComponentTier.COMMON to "Común",
    ComponentTier.RARE to "Raro",
    ComponentTier.EPIC to "Épico",
    ComponentTier.LEGENDARY to "Legendario"
)

/**
 * Copy real de disponibilidad del cofre para el `level` dado. Única fuente de
 * verdad: RewardRules.chestTierWeights — nunca se hardcodea la tabla acá, así
 * la tienda jamás promete una rareza que el gating real no puede entregar.
 */
private fun chestAvailabilityCopy(level: Int): String {
    val available = ComponentTier.entries
        .filter { it in RewardRules.chestTierWeights(level).keys }
        .joinToString(" y ") { TIER_LABEL_ES.getValue(it) }
    val next = RewardRules.nextLockedTier(level)
    return buildString {
        append("Nivel $level · Podés obtener: $available")
        if (next != null) {
            append(" · ${TIER_LABEL_ES.getValue(next.first)} se desbloquea en nivel ${next.second}")
        }
    }
}

@Composable
fun ComponentDetailDialog(
    item: HardwareItem,
    sellableQuantity: Int = 0,
    onSellOne: () -> Unit = {},
    onSellAllDuplicates: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val tierColor = when (item.tier) {
        ComponentTier.COMMON -> Color.LightGray
        ComponentTier.RARE -> CyberGreen
        ComponentTier.EPIC -> CyberPink
        ComponentTier.LEGENDARY -> AccentOrange
    }
    var confirmSellAll by remember(item.id) { mutableStateOf<Boolean?>(null) } // null = sin confirmar

    if (confirmSellAll != null) {
        val sellAll = confirmSellAll == true
        val quantity = if (sellAll) sellableQuantity else 1
        val unitPrice = RewardRules.sellPrice(item.tier)
        AlertDialog(
            onDismissRequest = { confirmSellAll = null },
            title = { Text("Vender duplicado", color = Color.White) },
            text = {
                Text(
                    "Vas a vender $quantity unidad(es) de \"${item.name}\" por ${unitPrice * quantity} oro. " +
                        "Siempre conservás al menos 1 copia.",
                    color = Color.LightGray, fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (sellAll) onSellAllDuplicates() else onSellOne()
                    confirmSellAll = null
                }) { Text("Vender", color = NeonBlueGlow, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmSellAll = null }) { Text("Cancelar", color = Color.Gray) }
            },
            containerColor = CyberCardBg
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, tierColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberCardBg),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(item.tier.name, color = tierColor, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.LightGray)
                    }
                }
                Text(item.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = HardwareCatalog.categoryLabel(item.type) + (if (item.brand.isNotEmpty()) " · ${item.brand}" else ""),
                    color = NeonBlueGlow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(item.description, color = Color.LightGray, fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                ComponentDetailRow("🎯 Rol", HardwareCatalog.roleLabel(item))
                ComponentDetailRow("🧩 Uso recomendado", HardwareCatalog.recommendedUse(item))
                ComponentDetailRow("📈 Etapa", HardwareCatalog.stageLabel(item) + " · desbloqueo nivel ${item.unlockLevel}")
                HardwareCatalog.compatibilityHint(item)?.let { ComponentDetailRow("🔌 Especificaciones", it) }
                ComponentDetailRow("💰 Valor de mercado", "${item.price} monedas")
                ComponentDetailRow("💵 Precio de venta (duplicado)", "${RewardRules.sellPrice(item.tier)} monedas c/u")

                if (sellableQuantity > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Tenés $sellableQuantity duplicado(s) — siempre se conserva 1 copia.",
                        color = Color.Gray, fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { confirmSellAll = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("Vender uno", fontSize = 11.sp) }
                        OutlinedButton(
                            onClick = { confirmSellAll = true },
                            modifier = Modifier.weight(1f)
                        ) { Text("Vender todos ($sellableQuantity)", fontSize = 11.sp) }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HyperBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CERRAR", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ComponentDetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

// ==========================================
// 8. PERSISTENT NAVIGATION PILL INDEX
// ==========================================
@Composable
fun BottomNavController(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = Color(0xFF0B0D19),
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == MainTab.ROUTE,
            onClick = { onTabSelected(MainTab.ROUTE) },
            icon = { Icon(Icons.Default.Route, contentDescription = null) },
            label = { Text("Ruta", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.Black,
                selectedTextColor = NeonBlueGlow,
                indicatorColor = NeonBlueGlow,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_route_tab")
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.WORKBENCH,
            onClick = { onTabSelected(MainTab.WORKBENCH) },
            icon = { Icon(Icons.Default.Build, contentDescription = null) },
            label = { Text("Taller", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.Black,
                selectedTextColor = NeonBlueGlow,
                indicatorColor = NeonBlueGlow,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_workbench_tab")
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.MINIGAMES,
            onClick = { onTabSelected(MainTab.MINIGAMES) },
            icon = { Icon(Icons.Default.SportsEsports, contentDescription = null) },
            label = { Text("Práctica", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.Black,
                selectedTextColor = NeonBlueGlow,
                indicatorColor = NeonBlueGlow,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_minigames_tab")
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.INVENTORY,
            onClick = { onTabSelected(MainTab.INVENTORY) },
            icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
            label = { Text("Stock", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.Black,
                selectedTextColor = NeonBlueGlow,
                indicatorColor = NeonBlueGlow,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_inventory_tab")
        )
    }
}

// ==========================================
// 9. ANIMATED REVEALS & OVERLAYS (LOOTBOX GACHA)
// ==========================================
@Composable
fun GachaRevealDialog(
    item: HardwareItem,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, NeonBlueGlow, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090C19)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡NUEVO DESBLOQUEO EN COFRE!",
                    color = NeonBlueGlow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Big component representation card
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(CyberCardBg, Color.Black)
                            )
                        )
                        .border(
                            1.5.dp,
                            when (item.tier) {
                                ComponentTier.COMMON -> Color.Gray
                                ComponentTier.RARE -> CyberGreen
                                ComponentTier.EPIC -> CyberPink
                                ComponentTier.LEGENDARY -> AccentOrange
                            },
                            RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val rewardIcon = when (item.type) {
                        ComponentType.MOTHERBOARD -> "🔌"
                        ComponentType.CPU -> "🧠"
                        ComponentType.RAM -> "⚡"
                        ComponentType.GPU -> "🎮"
                        ComponentType.STORAGE -> "💾"
                        ComponentType.PSU -> "🔋"
                        ComponentType.COOLER -> "❄"
                    }
                    Text(rewardIcon, fontSize = 64.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .background(
                            when (item.tier) {
                                ComponentTier.COMMON -> Color.Gray
                                ComponentTier.RARE -> CyberGreen
                                ComponentTier.EPIC -> CyberPink
                                ComponentTier.LEGENDARY -> AccentOrange
                            }.copy(alpha = 0.15f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.tier.name + " ITEM",
                        color = when (item.tier) {
                            ComponentTier.COMMON -> Color.LightGray
                            ComponentTier.RARE -> CyberGreen
                            ComponentTier.EPIC -> CyberPink
                            ComponentTier.LEGENDARY -> AccentOrange
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.description,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("¡AÑADIR A MI STOCK! 🐺", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ChestOpeningOverlay() {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                // Neon rays rotation effect in Compose canvas
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(NeonBlueGlow.copy(alpha = 0.35f), Color.Transparent)
                                ),
                                radius = size.minDimension / 1.1f,
                                center = Offset(size.width / 2, size.height / 2)
                            )
                        }
                )
                Text(
                    text = "📦",
                    fontSize = 80.sp,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ABRIENDO COFRE CYBERTECH... 🪐",
                color = NeonBlueGlow,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
        }
    }
}
