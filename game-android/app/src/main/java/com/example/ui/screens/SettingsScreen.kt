package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppPreferences
import com.example.data.FontChoice
import com.example.data.TextScale
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CyberCardBg
import com.example.ui.theme.CyberDarkBorder
import com.example.ui.theme.CyberPink
import com.example.ui.theme.NeonBlueGlow

/**
 * Pantalla de Ajustes/Accesibilidad (P2). Contrato: NUNCA toca PlayerState —
 * solo lee/escribe AppPreferences vía `onUpdate`. "Restablecer ajustes" no
 * afecta oro, XP, stock, hitos ni taller (eso vive en otro archivo de prefs).
 */
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onUpdate: (AppPreferences) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    var showLegalInfo by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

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
            Text(
                text = "AJUSTES",
                color = AccentOrange,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.LightGray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Tamaño de texto") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    TextScale.SMALL to "Pequeño",
                    TextScale.MEDIUM to "Mediano",
                    TextScale.LARGE to "Grande"
                )
                options.forEachIndexed { index, (scale, label) ->
                    SegmentedButton(
                        selected = preferences.textScale == scale,
                        onClick = { onUpdate(preferences.copy(textScale = scale)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                    ) {
                        Text(label, fontSize = 12.sp)
                    }
                }
            }
        }

        SettingsSection(title = "Tipografía") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    FontChoice.SANS to "Sans",
                    FontChoice.SERIF to "Serif",
                    FontChoice.MONO to "Mono"
                )
                options.forEachIndexed { index, (choice, label) ->
                    SegmentedButton(
                        selected = preferences.fontChoice == choice,
                        onClick = { onUpdate(preferences.copy(fontChoice = choice)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                    ) {
                        Text(label, fontSize = 12.sp)
                    }
                }
            }
        }

        SettingsSection(title = "Vibración") {
            ToggleRow(
                label = "Vibración háptica",
                checked = preferences.hapticsEnabled,
                onCheckedChange = { onUpdate(preferences.copy(hapticsEnabled = it)) }
            )
        }

        SettingsSection(title = "Música") {
            ToggleRow(
                label = "Música de fondo",
                checked = preferences.musicEnabled,
                onCheckedChange = { onUpdate(preferences.copy(musicEnabled = it)) }
            )
            if (preferences.musicEnabled) {
                VolumeSlider(
                    value = preferences.musicVolume,
                    onValueChange = { onUpdate(preferences.copy(musicVolume = it)) }
                )
            }
        }

        SettingsSection(title = "Efectos de sonido") {
            ToggleRow(
                label = "Efectos de sonido",
                checked = preferences.soundEffectsEnabled,
                onCheckedChange = { onUpdate(preferences.copy(soundEffectsEnabled = it)) }
            )
            if (preferences.soundEffectsEnabled) {
                VolumeSlider(
                    value = preferences.soundEffectsVolume,
                    onValueChange = { onUpdate(preferences.copy(soundEffectsVolume = it)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { showResetConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, CyberPink)
        ) {
            Text("Restablecer ajustes", color = CyberPink, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLegalInfo = true }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Acerca de / Legal", color = NeonBlueGlow, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Default.Info, contentDescription = null, tint = NeonBlueGlow, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("¿Restablecer ajustes?", color = Color.White) },
            text = { Text("Vuelve texto, tipografía, vibración y audio a sus valores predeterminados. NO afecta tu progreso, oro ni stock.", color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = { onReset(); showResetConfirm = false }) {
                    Text("Restablecer", color = CyberPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar", color = Color.Gray) }
            },
            containerColor = CyberCardBg
        )
    }

    if (showLegalInfo) {
        AlertDialog(
            onDismissRequest = { showLegalInfo = false },
            title = { Text("Acerca de / Legal", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aprende Computación ${BuildConfig.VERSION_NAME}", color = Color.LightGray)
                    Text("Aplicación educativa de aprendizaje sobre hardware y armado de PC.", color = Color.LightGray)
                    Text("No recopila ni transmite datos personales. El progreso se guarda localmente en este dispositivo.", color = Color.LightGray)
                    Text("Marcas como Intel, AMD, NVIDIA, Ryzen, Core, Radeon, GeForce, Windows, Linux, DLSS y FSR se usan solo con fines descriptivos y educativos. Tech Game no está afiliado ni patrocinado por sus titulares.", color = Color.LightGray)
                }
            },
            confirmButton = {
                TextButton(onClick = { showLegalInfo = false }) {
                    Text("Entendido", color = NeonBlueGlow, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CyberCardBg
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(bottom = 18.dp)) {
        Text(
            text = title.uppercase(),
            color = Color.Gray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberDarkBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberCardBg)
        ) {
            Column(modifier = Modifier.padding(14.dp), content = content)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = NeonBlueGlow)
        )
    }
}

@Composable
private fun VolumeSlider(value: Int, onValueChange: (Int) -> Unit) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Volumen", color = Color.Gray, fontSize = 11.sp)
            Text("$value%", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt().coerceIn(0, 100)) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(thumbColor = NeonBlueGlow, activeTrackColor = NeonBlueGlow)
        )
    }
}
