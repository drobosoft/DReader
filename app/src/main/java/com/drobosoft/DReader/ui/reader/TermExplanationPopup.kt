package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import android.view.View
import java.util.*
import androidx.lifecycle.Lifecycle

@Composable
private fun RelatedTermsChips(
    terms: List<String>,
    onLookupRelatedTerm: (String) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        terms.filter(String::isNotBlank).distinct().forEach { term ->
            RelatedTermChip(term, onClick = { onLookupRelatedTerm(term) })
        }
    }
}

@Composable
private fun RelatedTermChip(
    term: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = Color.White,
        contentColor = Color.Black,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Text(
            text = term,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}

@Composable
private fun RetryButton(onRetry: () -> Unit) {
    OutlinedButton(
        onClick = onRetry,
        border = BorderStroke(1.dp, Color.Black),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text("Retry", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.Black)
    }
}

@Composable
fun TermExplanationPopup(
    explanation: TermExplanation?,
    isLoading: Boolean,
    errorMessage: String? = null,
    selectedText: String = explanation?.term.orEmpty(),
    speechLanguage: String? = null,
    canGoBack: Boolean = false,
    onGoBack: () -> Unit = {},
    onLookupRelatedTerm: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speechPlayback = rememberSelectedTextSpeechPlayback(speechLanguage)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(0.5f) // Reduced to 50%
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(2.dp, Color.Black),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (canGoBack) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onGoBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black
                            )
                        }
                        Text(
                            text = "WORD EXPLANATION",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
                if (isLoading || errorMessage?.contains("Retrying") == true) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (errorMessage?.contains("Retrying") == true) errorMessage.uppercase() else "EXPLAINING...",
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (errorMessage != null) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Black, modifier = Modifier.size(40.dp))
                                Text(
                                    text = errorMessage.uppercase(),
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp
                                )
                                SelectedTextSpeechButton(
                                    text = selectedText,
                                    playback = speechPlayback
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            RetryButton(onRetry)
                        }
                    }
                } else if (explanation != null) {
                    val ipaText = explanation.ipa?.takeIf { it.isNotBlank() }
                        ?: explanation.pronunciationIpa.takeIf { it.isNotBlank() }
                    var showAllWikiDefs by remember(explanation.term) { mutableStateOf(false) }
                    var showInflectionTables by remember(explanation.term) { mutableStateOf(false) }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        item {
                            // 1. Hlavička: slovo, typ slova, IPA a tlačítko výslovnosti
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = explanation.term,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black,
                                            maxLines = 2,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Black, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = explanation.inputType.badgeLabel,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                            )
                                        }
                                    }

                                    val metaLine = listOfNotNull(
                                        explanation.grammar.takeIf { it.isNotBlank() },
                                        ipaText
                                    ).joinToString("  •  ")
                                    if (metaLine.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = metaLine,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black
                                        )
                                    }
                                    if (explanation.lemma.isNotBlank() &&
                                        !explanation.lemma.equals(explanation.term, ignoreCase = true)
                                    ) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        RelatedTermChip(
                                            term = explanation.lemma,
                                            onClick = { onLookupRelatedTerm(explanation.lemma) }
                                        )
                                    }
                                }
                                WiktionaryOrTtsSpeechButton(
                                    text = selectedText,
                                    audioUrl = explanation.audioUrl,
                                    playback = speechPlayback
                                )
                            }

                            if (explanation.isAiEnriching) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color.Black, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = "NAČÍTÁM KONTEXTOVÉ VYSVĚTLENÍ AI…",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                    )
                                }
                            } else if (explanation.translation.isNotBlank() ||
                                explanation.alternatives.isNotEmpty()
                            ) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, Color.Black, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    if (explanation.translation.isNotBlank()) {
                                        Text(
                                            text = explanation.translation,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black,
                                        )
                                    }
                                    if (explanation.alternatives.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = explanation.alternatives.joinToString(" • "),
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black,
                                        )
                                    }
                                }
                            }
                            if (!explanation.aiEnrichmentError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "AI: ${explanation.aiEnrichmentError}",
                                    fontSize = 12.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = Color.Black,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                RetryButton(onRetry)
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // 3. Kontextové vysvětlení z AI
                            if (explanation.explanation.isNotBlank()) {
                                Text(
                                    text = "KONTEXT & VYSVĚTLENÍ",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = explanation.explanation,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 20.sp,
                                    color = Color.Black
                                )
                            }

                            // 4. Rozbor slov
                            if (explanation.wordBreakdown.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "ROZPAD SLOV",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Color.Black
                                )
                                explanation.wordBreakdown.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onLookupRelatedTerm(item.word) }
                                            .padding(start = 8.dp, top = 4.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.word} — ${item.translation}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }

                            if (explanation.wiktionaryDefinitions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "SLOVNÍK (WIKTIONARY)",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val visibleDefinitions = if (showAllWikiDefs) {
                                    explanation.wiktionaryDefinitions
                                } else {
                                    explanation.wiktionaryDefinitions.take(3)
                                }
                                visibleDefinitions.forEachIndexed { index, definition ->
                                    Text(
                                        text = "${index + 1}. $definition",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 20.sp,
                                        color = Color.Black,
                                        modifier = Modifier.padding(top = 3.dp),
                                    )
                                }
                                if (explanation.wiktionaryDefinitions.size > 3) {
                                    Text(
                                        text = if (showAllWikiDefs) {
                                            "Zobrazit méně ▲"
                                        } else {
                                            "Další významy (${explanation.wiktionaryDefinitions.size - 3}) ▼"
                                        },
                                        modifier = Modifier
                                            .clickable { showAllWikiDefs = !showAllWikiDefs }
                                            .padding(vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                    )
                                }
                            }

                            // 5. Příklady
                            if (explanation.examples.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "PŘÍKLADY",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Color.Black
                                )
                                explanation.examples.forEach { example ->
                                    Column(modifier = Modifier.padding(top = 4.dp, start = 4.dp)) {
                                        if (example.original.isNotBlank()) {
                                            Text(
                                                text = example.original,
                                                fontSize = 14.sp,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                        if (example.translated.isNotBlank()) {
                                            Text(
                                                text = example.translated,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            }

                            // 6. Etymologie (přímo ve výkladu, mimo "Více detailů")
                            explanation.etymology?.takeIf { it.isNotBlank() }?.let { ety ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "ETYMOLOGIE",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ety,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp,
                                    color = Color.Black
                                )
                            }

                            if (explanation.synonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("SYNONYMA", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color.Black)
                                RelatedTermsChips(
                                    terms = explanation.synonyms,
                                    onLookupRelatedTerm = onLookupRelatedTerm
                                )
                            }
                            if (explanation.antonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("ANTONYMA", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color.Black)
                                RelatedTermsChips(
                                    terms = explanation.antonyms,
                                    onLookupRelatedTerm = onLookupRelatedTerm
                                )
                            }

                            // 7. Pouze tabulky skloňování / časování pod tlačítkem "Více detailů"
                            if (explanation.inflectionTables.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { showInflectionTables = !showInflectionTables },
                                    border = BorderStroke(1.dp, Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (showInflectionTables) "SKRÝT SKLOŇOVÁNÍ" else "VÍCE DETAILŮ (SKLOŇOVÁNÍ)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }

                                if (showInflectionTables) {
                                    explanation.inflectionTables.forEach { table ->
                                        val colCount = table.maxOfOrNull { it.size } ?: 0
                                        val colWidths = List(colCount) { colIdx ->
                                            val maxLen = table.maxOfOrNull { row -> row.getOrNull(colIdx)?.length ?: 0 } ?: 1
                                            (maxLen * 7.5f + 16f).coerceIn(56f, 170f).dp
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                            table.forEachIndexed { rowIdx, row ->
                                                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                                    for (colIdx in 0 until colCount) {
                                                        val cell = row.getOrNull(colIdx).orEmpty()
                                                        Box(
                                                            modifier = Modifier
                                                                .width(colWidths[colIdx])
                                                                .fillMaxHeight()
                                                                .border(0.5.dp, Color.Black)
                                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                                            contentAlignment = Alignment.CenterStart
                                                        ) {
                                                            Text(
                                                                text = cell.ifBlank { "—" },
                                                                fontSize = 12.sp,
                                                                fontWeight = if (rowIdx == 0 || colIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                                                color = Color.Black
                                                            )
                                                        }
                                                    }

                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }

            }
        }
    }
}
