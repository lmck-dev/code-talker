package com.codetalker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val topText by viewModel.topText.collectAsState()
    val bottomText by viewModel.bottomText.collectAsState()
    val isSwapped by viewModel.isSwapped.collectAsState()
    val caesarShift by viewModel.caesarShift.collectAsState()
    val replacementAlphabet by viewModel.replacementAlphabet.collectAsState()
    val enigmaSettings by viewModel.enigmaSettings.collectAsState()

    val tabs = CipherTab.entries
    val tabLabels = mapOf(
        CipherTab.MORSE to "Morse",
        CipherTab.ENIGMA to "Enigma",
        CipherTab.CAESAR to "Caesar",
        CipherTab.REPLACEMENT to "Replace"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabs.indexOf(selectedTab)) {
            tabs.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { viewModel.onTabSelected(tab) },
                    text = { Text(tabLabels[tab] ?: tab.name) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TranslatePaneLayout(
                topText = topText,
                bottomText = bottomText,
                isSwapped = isSwapped,
                cipherLabel = tabLabels[selectedTab] ?: selectedTab.name,
                onTopTextChanged = viewModel::onTopTextChanged,
                onSwap = viewModel::onSwap
            )

            when (selectedTab) {
                CipherTab.MORSE -> {}
                CipherTab.ENIGMA -> EnigmaSettingsPanel(
                    settings = enigmaSettings,
                    onSettingsChanged = viewModel::onEnigmaSettingsChanged
                )
                CipherTab.CAESAR -> CaesarSettingsPanel(
                    shift = caesarShift,
                    onShiftChanged = viewModel::onCaesarShiftChanged
                )
                CipherTab.REPLACEMENT -> ReplacementSettingsPanel(
                    alphabet = replacementAlphabet,
                    isValid = replacementAlphabet.uppercase().let {
                        it.length == 26 && it.toSet().size == 26
                    },
                    onAlphabetChanged = viewModel::onReplacementAlphabetChanged
                )
            }
        }
    }
}

@Composable
private fun TranslatePaneLayout(
    topText: String,
    bottomText: String,
    isSwapped: Boolean,
    cipherLabel: String,
    onTopTextChanged: (String) -> Unit,
    onSwap: () -> Unit
) {
    val inputLabel = if (!isSwapped) "Plain Text" else cipherLabel
    val outputLabel = if (!isSwapped) cipherLabel else "Plain Text"

    OutlinedTextField(
        value = topText,
        onValueChange = onTopTextChanged,
        label = { Text(inputLabel) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp),
        maxLines = 6,
        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
    )

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OutlinedButton(onClick = onSwap) {
            Text("⇅ Swap")
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = outputLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            SelectionContainer {
                Text(
                    text = bottomText.ifEmpty { "—" },
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                    color = if (bottomText.isEmpty())
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CaesarSettingsPanel(shift: Int, onShiftChanged: (Int) -> Unit) {
    val preview = "A → ${'A' + shift}"
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Shift", style = MaterialTheme.typography.titleSmall)
                Text(
                    "$shift  ($preview)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = shift.toFloat(),
                onValueChange = { onShiftChanged(it.toInt()) },
                valueRange = 0f..25f,
                steps = 24
            )
        }
    }
}

@Composable
private fun ReplacementSettingsPanel(
    alphabet: String,
    isValid: Boolean,
    onAlphabetChanged: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Substitution Alphabet", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = alphabet,
                onValueChange = { if (it.length <= 26) onAlphabetChanged(it.uppercase()) },
                label = { Text("26-letter key (A→?)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = !isValid,
                supportingText = {
                    if (!isValid) Text("Must be exactly 26 unique letters")
                    else Text("${alphabet.length}/26  valid", color = MaterialTheme.colorScheme.primary)
                },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
            )
        }
    }
}

@Composable
private fun EnigmaSettingsPanel(
    settings: EnigmaSettings,
    onSettingsChanged: (EnigmaSettings) -> Unit
) {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val (p1, p2, p3) = settings.rotorPositions
    val (r1, r2, r3) = settings.ringSettings

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Rotor Positions  (L / M / R)", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Left" to p1,
                    "Mid" to p2,
                    "Right" to p3
                ).forEachIndexed { i, (label, pos) ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.labelSmall)
                        Text(
                            alphabet[pos].toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val newPos = ((pos - 1 + 26) % 26)
                                    val newTriple = when (i) {
                                        0 -> settings.rotorPositions.copy(first = newPos)
                                        1 -> settings.rotorPositions.copy(second = newPos)
                                        else -> settings.rotorPositions.copy(third = newPos)
                                    }
                                    onSettingsChanged(settings.copy(rotorPositions = newTriple))
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp)
                            ) { Text("−") }
                            OutlinedButton(
                                onClick = {
                                    val newPos = (pos + 1) % 26
                                    val newTriple = when (i) {
                                        0 -> settings.rotorPositions.copy(first = newPos)
                                        1 -> settings.rotorPositions.copy(second = newPos)
                                        else -> settings.rotorPositions.copy(third = newPos)
                                    }
                                    onSettingsChanged(settings.copy(rotorPositions = newTriple))
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp)
                            ) { Text("+") }
                        }
                    }
                }
            }

            Divider()

            Text("Ring Settings  (L / M / R)", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(r1, r2, r3).forEachIndexed { i, ring ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(ring.toString(), style = MaterialTheme.typography.bodyLarge)
                        Slider(
                            value = ring.toFloat(),
                            onValueChange = { v ->
                                val newTriple = when (i) {
                                    0 -> settings.ringSettings.copy(first = v.toInt())
                                    1 -> settings.ringSettings.copy(second = v.toInt())
                                    else -> settings.ringSettings.copy(third = v.toInt())
                                }
                                onSettingsChanged(settings.copy(ringSettings = newTriple))
                            },
                            valueRange = 0f..25f,
                            steps = 24
                        )
                    }
                }
            }

            Divider()

            Text("Plugboard", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = settings.plugboard,
                onValueChange = { onSettingsChanged(settings.copy(plugboard = it)) },
                label = { Text("Pairs, e.g. AB,CD,EF") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
            )
        }
    }
}

