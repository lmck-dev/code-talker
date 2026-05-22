package com.codetalker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codetalker.logic.language.Language

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val languages   = viewModel.registry.languages
    val sourceLang  by viewModel.sourceLang.collectAsState()
    val targetLang  by viewModel.targetLang.collectAsState()
    val topText     by viewModel.topText.collectAsState()
    val bottomText  by viewModel.bottomText.collectAsState()
    val isSwapped   by viewModel.isSwapped.collectAsState()
    val status      by viewModel.status.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Code Talker", style = MaterialTheme.typography.headlineMedium)

        // Language selectors + status
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageSelector(
                label = if (!isSwapped) "From" else "To",
                selected = sourceLang,
                languages = languages,
                onSelected = viewModel::onSourceLangChanged,
                modifier = Modifier.weight(1f)
            )
            StatusDot(status)
            LanguageSelector(
                label = if (!isSwapped) "To" else "From",
                selected = targetLang,
                languages = languages,
                onSelected = viewModel::onTargetLangChanged,
                modifier = Modifier.weight(1f)
            )
        }

        // Input pane
        OutlinedTextField(
            value = topText,
            onValueChange = viewModel::onTopTextChanged,
            label = { Text(sourceLang.displayName) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            maxLines = 6,
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
        )

        // Swap button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            OutlinedButton(onClick = viewModel::onSwap) {
                Text("⇅  Swap")
            }
        }

        // Output pane
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    targetLang.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (status == TranslationStatus.LOADING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    SelectionContainer {
                        Text(
                            text = bottomText.ifEmpty { "—" },
                            style = MaterialTheme.typography.bodyLarge
                                .copy(fontFamily = FontFamily.Monospace),
                            color = if (bottomText.isEmpty())
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageSelector(
    label: String,
    selected: Language,
    languages: List<Language>,
    onSelected: (Language) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            languages.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(lang.displayName, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                tierLabel(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onSelected(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun StatusDot(status: TranslationStatus) {
    val color = when (status) {
        TranslationStatus.IDLE,
        TranslationStatus.LOADING -> Color.Gray
        TranslationStatus.OFFLINE -> Color(0xFF4CAF50)
        TranslationStatus.API     -> Color(0xFFFFC107)
        TranslationStatus.ERROR   -> Color(0xFFF44336)
    }
    val tooltip = when (status) {
        TranslationStatus.IDLE    -> "Idle"
        TranslationStatus.LOADING -> "Translating..."
        TranslationStatus.OFFLINE -> "Offline (dictionary)"
        TranslationStatus.API     -> "API assisted"
        TranslationStatus.ERROR   -> "Error"
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = MaterialTheme.shapes.small,
            color = color
        ) {}
        Text(tooltip, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

private fun tierLabel(lang: Language): String = when (lang) {
    Language.PlainText            -> "Plain text"
    is Language.CharacterLanguage -> "Character encoding"
    is Language.VocabularyLanguage -> "Vocabulary · dictionary"
    is Language.CipherLanguage    -> "Cipher"
}
