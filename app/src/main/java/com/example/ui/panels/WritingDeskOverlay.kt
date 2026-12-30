package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Manuscript
import com.example.data.model.VenueId
import com.example.data.model.analyzeManuscriptText
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun WritingDeskOverlay(
    venue: VenueId,
    manuscript: Manuscript,
    backgroundBonus: Int,
    onTypingPulse: () -> Unit,
    onSaveText: (title: String, chapterText: String, wordCount: Int, quality: Int) -> Unit,
    onStandUp: () -> Unit
) {
    BackHandler { onStandUp() }

    var title by remember(manuscript.id) { mutableStateOf(manuscript.title) }
    var text by remember(manuscript.id) { mutableStateOf(manuscript.chapterText) }

    val report = remember(text, venue.qualityBonus, backgroundBonus) {
        analyzeManuscriptText(text, venue.qualityBonus, backgroundBonus)
    }

    // Bottom docked paper editor so the top 36% keeps the live 3D seated character visibly typing!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Top minimal floating bar over live 3D seated view
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = InkNavy.copy(alpha = 0.88f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${venue.title} · +%${venue.qualityBonus} Kalite",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentLight
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceWhite.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                IconButton(
                    onClick = onStandUp,
                    modifier = Modifier.testTag("stand_up_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Masadan Kalk", tint = InkNavy)
                }
            }
        }

        // Paper-styled real manuscript editor panel docked at bottom
        Surface(
            color = ParchmentLight,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            shadowElevation = 16.dp,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.64f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                // Title input
                BasicTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 120) {
                            title = it
                            onTypingPulse()
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkNavy
                    ),
                    cursorBrush = SolidColor(Terracotta),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input"),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text(
                                "Kitap başlığını yaz...",
                                fontFamily = EditorialSerif,
                                fontSize = 24.sp,
                                color = InkMuted.copy(alpha = 0.55f)
                            )
                        }
                        inner()
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Real-time Literary Quality Analytics Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ParchmentWarm)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricChip("Kelime", "${report.wordCount}")
                    MetricChip("Çeşitlilik", "%${report.lexicalDiversityPct}")
                    MetricChip("Paragraf", "${report.paragraphCount}")
                    MetricChip("Diyalog", "${report.dialogueCount}")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ModaSageSoft
                    ) {
                        Text(
                            text = "Kalite ${report.totalQuality}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ModaSage,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Realistic cream paper manuscript area
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = {
                            if (it.length <= 25000) {
                                text = it
                                onTypingPulse()
                            }
                        },
                        textStyle = TextStyle(
                            fontFamily = EditorialSerif,
                            fontSize = 19.sp,
                            lineHeight = 27.sp,
                            color = InkNavy
                        ),
                        cursorBrush = SolidColor(Terracotta),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .testTag("editor_chapter_input"),
                        decorationBox = { inner ->
                            if (text.isEmpty()) {
                                Text(
                                    text = "“Moda iskelesinde martılar sustuğunda, çantasındaki sarı defteri çıkardı...”\n\nParagraf ve diyalog ekleyerek edebi kaliteyi artırabilirsin. Yazarken karakterin masada ellerini klavyede hareket ettirir.",
                                    fontFamily = EditorialSerif,
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                    color = InkMuted.copy(alpha = 0.6f)
                                )
                            }
                            inner()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveText(
                                title.trim().ifBlank { "İsimsiz Taslak" },
                                text,
                                report.wordCount,
                                report.totalQuality
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_manuscript_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kaydet & Kaliteyi Güncelle", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = InkNavy)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
    }
}
