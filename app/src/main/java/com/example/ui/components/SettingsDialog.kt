package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.model.AudioSettings
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.PistachioMint
import com.example.ui.theme.StrawberryPink
import com.example.ui.theme.StrawberrySoft

@Composable
fun SettingsDialog(
    settings: AudioSettings,
    onUpdateSettings: (AudioSettings) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CreamSurface,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, CreamOutline, RoundedCornerShape(30.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Configurações", style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = CocoaInk)
                    }
                }

                // Music Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CreamWarmCard,
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, CreamOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = StrawberryPink, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Música ambiente", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                            }
                            Switch(
                                checked = settings.musicEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(musicEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedTrackColor = PistachioMint),
                                modifier = Modifier.testTag("toggle_music_switch")
                            )
                        }
                        if (settings.musicEnabled) {
                            Slider(
                                value = settings.musicVolume,
                                onValueChange = { onUpdateSettings(settings.copy(musicVolume = it)) },
                                colors = SliderDefaults.colors(thumbColor = StrawberryPink, activeTrackColor = StrawberryPink)
                            )
                            Text("Volume: ${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
                        }
                    }
                }

                // SFX Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CreamWarmCard,
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, CreamOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (settings.sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = null,
                                    tint = StrawberryPink,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Efeitos sonoros", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                            }
                            Switch(
                                checked = settings.sfxEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(sfxEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedTrackColor = PistachioMint),
                                modifier = Modifier.testTag("toggle_sfx_switch")
                            )
                        }
                        if (settings.sfxEnabled) {
                            Slider(
                                value = settings.sfxVolume,
                                onValueChange = { onUpdateSettings(settings.copy(sfxVolume = it)) },
                                colors = SliderDefaults.colors(thumbColor = StrawberryPink, activeTrackColor = StrawberryPink)
                            )
                            Text("Volume: ${(settings.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
                        }
                    }
                }

                // Reduce Animations Toggle
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StrawberrySoft.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, CreamOutline, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Animation, contentDescription = null, tint = CocoaInk, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Reduzir animações", style = MaterialTheme.typography.titleSmall, color = CocoaInk)
                                Text("Mais leve para celulares com pouca RAM", style = MaterialTheme.typography.labelSmall, color = CocoaMuted)
                            }
                        }
                        Switch(
                            checked = settings.reduceAnimations,
                            onCheckedChange = { onUpdateSettings(settings.copy(reduceAnimations = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = PistachioMint),
                            modifier = Modifier.testTag("toggle_reduce_anim_switch")
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PistachioMint, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Pronto", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
