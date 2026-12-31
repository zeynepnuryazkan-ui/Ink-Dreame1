package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DistrictVenue
import com.example.data.model.Manuscript
import com.example.data.model.PublisherMeetingState
import com.example.data.model.TURKISH_PUBLISHERS
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

private val MAP_FILTERS = listOf(
    "Tümü",
    "Yayınevleri",
    "Kadıköy–Moda",
    "Cağaloğlu",
    "Beyoğlu",
    "Karaköy"
)

@Composable
fun IstanbulDistrictMapSheet(
    venues: List<DistrictVenue>,
    money: Long,
    onClose: () -> Unit,
    onWalkTo: (DistrictVenue) -> Unit,
    onFastTravel: (DistrictVenue) -> Unit
) {
    BackHandler { onClose() }
    var selectedFilter by remember { mutableStateOf("Tümü") }

    val filteredVenues = remember(venues, selectedFilter) {
        when (selectedFilter) {
            "Tümü" -> venues
            "Yayınevleri" -> venues.filter { it.isPublisher }
            "Kadıköy–Moda" -> venues.filter {
                it.districtLabel.contains("Kadıköy", ignoreCase = true) ||
                    it.districtLabel.contains("Moda", ignoreCase = true) ||
                    it.districtLabel.contains("Bahariye", ignoreCase = true) ||
                    it.districtLabel.contains("Marmara", ignoreCase = true)
            }
            "Cağaloğlu" -> venues.filter { it.districtLabel.contains("Cağaloğlu", ignoreCase = true) }
            "Beyoğlu" -> venues.filter {
                it.districtLabel.contains("Beyoğlu", ignoreCase = true) ||
                    it.districtLabel.contains("Pera", ignoreCase = true)
            }
            "Karaköy" -> venues.filter {
                it.districtLabel.contains("Karaköy", ignoreCase = true) ||
                    it.districtLabel.contains("Galata", ignoreCase = true) ||
                    it.districtLabel.contains("Beşiktaş", ignoreCase = true)
            }
            else -> venues
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.dp, ParchmentBorder),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .testTag("istanbul_world_map_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = InkNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "İstanbul Açık Dünya",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = ParchmentLight
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Kadıköy–Moda · Cağaloğlu · Beyoğlu · Galata · Beşiktaş · Bakiye: $money ₺",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_world_map_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Haritayı Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MAP_FILTERS.forEach { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (filter == "Yayınevleri") BrassGold else Terracotta,
                                selectedLabelColor = if (filter == "Yayınevleri") InkNavyDeep else SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavy
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ParchmentBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("map_filter_${filter.lowercase()}")
                        )
                    }
                }

                // Venue List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ModaSageSoft,
                            border = BorderStroke(1.dp, ModaSage.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DirectionsBoat,
                                    contentDescription = null,
                                    tint = ModaSage,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Galata Kulesi, Moda Çay Bahçesi, nostaljik tramvay ve 2 Boğaz vapuru aktif! Yürüyerek gidebilir veya hızlı ulaşım kullanabilirsin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavy
                                )
                            }
                        }
                    }

                    items(filteredVenues, key = { it.name }) { venue ->
                        VenueDirectoryCard(
                            venue = venue,
                            onWalkTo = { onWalkTo(venue) },
                            onFastTravel = { onFastTravel(venue) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueDirectoryCard(
    venue: DistrictVenue,
    onWalkTo: () -> Unit,
    onFastTravel: () -> Unit
) {
    val accentColor = remember(venue.roofHex) { parseHexColor(venue.roofHex, Terracotta) }
    val publisherHouse = remember(venue.publisherHouseName) {
        if (venue.isPublisher) {
            TURKISH_PUBLISHERS.firstOrNull { it.name.equals(venue.publisherHouseName, ignoreCase = true) }
        } else null
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (venue.isPublisher) 1.5.dp else 1.dp,
            color = if (venue.isPublisher) accentColor.copy(alpha = 0.55f) else ParchmentBorder
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("venue_card_${venue.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = if (venue.isPublisher) Icons.Rounded.MenuBook else Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = venue.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        text = venue.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ParchmentWarm
                        ) {
                            Text(
                                text = venue.districtLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (venue.isPublisher) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrassGold.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Yayınevi · Kurulla Görüş",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (publisherHouse != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ParchmentWarm)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Editör: ${publisherHouse.editorName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkNavy
                    )
                    Text(
                        text = "Telif %${publisherHouse.royaltyRate} · Avans ${publisherHouse.advanceBase} ₺ · Min Kalite ${publisherHouse.minQuality}",
                        fontSize = 10.sp,
                        color = InkMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onWalkTo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accentColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("walk_to_${venue.name.lowercase()}")
                ) {
                    Icon(
                        Icons.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Yürü", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }

                Button(
                    onClick = onFastTravel,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (venue.isPublisher) InkNavy else MarmaraTeal,
                        contentColor = SurfaceWhite
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("travel_to_${venue.name.lowercase()}")
                ) {
                    Icon(
                        Icons.Rounded.DirectionsBoat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tramvay / Vapur",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PublisherMeetingSheet(
    meeting: PublisherMeetingState,
    manuscripts: List<Manuscript>,
    onClose: () -> Unit,
    onSelectManuscript: (Manuscript) -> Unit,
    onSelectContractYears: (Int) -> Unit = {},
    onPitchVision: () -> Unit,
    onNegotiateRoyalty: () -> Unit,
    onNegotiateAdvance: () -> Unit,
    onNegotiatePrintRun: () -> Unit = {},
    onAcceptRevision: () -> Unit = {},
    onFinalizeDeal: () -> Unit,
    onOpenWritingDesk: () -> Unit
) {
    BackHandler { onClose() }
    val accentColor = remember(meeting.house.accentHex) { parseHexColor(meeting.house.accentHex, Terracotta) }
    val isNegotiating = meeting.decision == "NEGOTIATING"
    val isRevisionOffer = meeting.decision == "REVISION"
    val canNegotiateRound = isNegotiating && meeting.roundsLeft > 0
    val selectedMs = manuscripts.firstOrNull { it.id == meeting.selectedManuscriptId }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.8f)),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("publisher_meeting_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Editorial Boardroom Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(accentColor)
                            .align(Alignment.TopCenter)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 16.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Handshake,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = meeting.house.name,
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = ParchmentLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${meeting.house.editorName} · ${meeting.house.districtLabel} · ${meeting.house.specialty}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when (meeting.decision) {
                                "ACCEPTED" -> ModaSage
                                "REVISION" -> BrassGold
                                "REJECTED" -> Terracotta
                                else -> accentColor
                            }
                        ) {
                            Text(
                                text = when (meeting.decision) {
                                    "ACCEPTED" -> "İmzalandı"
                                    "REVISION" -> "Revizyon Şartlı"
                                    "REJECTED" -> "Reddedildi"
                                    else -> "Tur: ${meeting.roundsLeft}/3"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRevisionOffer) InkNavyDeep else SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_publisher_meeting_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Görüşmeyi Kapat", tint = ParchmentLight)
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mood & Late-Night Bonus Pill
                    if (meeting.moodBonusLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (meeting.moodBonusPct >= 0) ModaSageSoft else Terracotta.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (meeting.moodBonusPct >= 0) ModaSage.copy(alpha = 0.45f) else Terracotta.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (meeting.moodBonusPct >= 0) ModaSage else Terracotta,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ruh Hali Etkisi: ${meeting.moodBonusLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Manuscript Picker
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Sunulacak Dosya",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                            fontWeight = FontWeight.Bold
                        )
                        if (manuscripts.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ParchmentWarm,
                                border = BorderStroke(1.dp, ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Henüz taslak dosyan yok.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = onOpenWritingDesk,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Yazı Masası")
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                manuscripts.forEach { ms ->
                                    val selected = ms.id == meeting.selectedManuscriptId
                                    FilterChip(
                                        selected = selected,
                                        onClick = { if (isNegotiating) onSelectManuscript(ms) },
                                        enabled = isNegotiating,
                                        label = {
                                            Text(
                                                text = "${ms.title.ifBlank { "İsimsiz" }} (K:${ms.quality})",
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accentColor,
                                            selectedLabelColor = SurfaceWhite,
                                            containerColor = SurfaceWhite,
                                            labelColor = InkNavy
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = isNegotiating,
                                            selected = selected,
                                            borderColor = ParchmentBorder
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Negotiation Metrics
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MeetingMetricBox(
                                    icon = Icons.Rounded.RecordVoiceOver,
                                    label = "İkna",
                                    value = "%${meeting.persuasionScore}",
                                    tint = if (meeting.persuasionScore >= 58) ModaSage else Terracotta,
                                    modifier = Modifier.weight(1f)
                                )
                                MeetingMetricBox(
                                    icon = Icons.Rounded.Percent,
                                    label = "Telif",
                                    value = "%${meeting.offeredRoyalty}",
                                    tint = MarmaraTeal,
                                    modifier = Modifier.weight(1f)
                                )
                                MeetingMetricBox(
                                    icon = Icons.Rounded.Payments,
                                    label = "Avans",
                                    value = "${meeting.offeredAdvance} ₺",
                                    tint = BrassGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ParchmentWarm)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "İlk Baskı: ${meeting.offeredPrintRun} adet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Sözleşme: ${meeting.offeredContractYears} yıl",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Süre:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                listOf(2, 3, 5).forEach { yrs ->
                                    val selected = meeting.offeredContractYears == yrs
                                    FilterChip(
                                        selected = selected,
                                        onClick = { if (isNegotiating) onSelectContractYears(yrs) },
                                        enabled = isNegotiating,
                                        label = { Text("$yrs Yıl", fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = InkNavy,
                                            selectedLabelColor = SurfaceWhite,
                                            containerColor = SurfaceWhite,
                                            labelColor = InkNavy
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = isNegotiating,
                                            selected = selected,
                                            borderColor = ParchmentBorder
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Yayın Kurulu İkna Gücü",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                    Text(
                                        text = "Hedef min. kalite: ${meeting.house.minQuality}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (meeting.persuasionScore / 100f).coerceIn(0f, 1f) },
                                    color = when {
                                        meeting.persuasionScore >= 70 -> ModaSage
                                        meeting.persuasionScore >= 46 -> BrassGold
                                        else -> Terracotta
                                    },
                                    trackColor = ParchmentWarm,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }

                    // Editor Reply Bubble
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ParchmentWarm,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            ) {
                                Icon(
                                    Icons.Rounded.Forum,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meeting.house.editorName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "“${meeting.lastEditorReply}”",
                                    fontFamily = EditorialSerif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = InkNavy
                                )
                            }
                        }
                    }

                    // 4 Negotiation Action Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NegotiationActionButton(
                            icon = Icons.Rounded.AutoStories,
                            label = "Edebi Vizyonu Savun (+İkna)",
                            containerColor = MarmaraTeal,
                            enabled = canNegotiateRound,
                            testTag = "negotiate_pitch_button",
                            onClick = onPitchVision
                        )
                        NegotiationActionButton(
                            icon = Icons.Rounded.Percent,
                            label = "Telif Oranı Pazarlığı (+%2–3)",
                            containerColor = InkNavy,
                            enabled = canNegotiateRound,
                            testTag = "negotiate_royalty_button",
                            onClick = onNegotiateRoyalty
                        )
                        NegotiationActionButton(
                            icon = Icons.Rounded.Payments,
                            label = "Avans Artırımı İste (+%25)",
                            containerColor = accentColor,
                            enabled = canNegotiateRound,
                            testTag = "negotiate_advance_button",
                            onClick = onNegotiateAdvance
                        )
                        NegotiationActionButton(
                            icon = Icons.Rounded.Print,
                            label = "İlk Baskı Adedi (+1000)",
                            containerColor = ModaSage,
                            enabled = canNegotiateRound,
                            testTag = "negotiate_printrun_button",
                            onClick = onNegotiatePrintRun
                        )
                    }

                    // Primary Finalize / Accept Revision / Complete Button
                    Button(
                        onClick = {
                            when {
                                isNegotiating -> onFinalizeDeal()
                                isRevisionOffer -> onAcceptRevision()
                                else -> onClose()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (meeting.decision) {
                                "ACCEPTED" -> ModaSage
                                "REVISION" -> Terracotta
                                else -> BrassGold
                            },
                            contentColor = if (meeting.decision == "ACCEPTED" || isRevisionOffer) SurfaceWhite else InkNavyDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("finalize_publisher_deal_button")
                    ) {
                        Icon(
                            when {
                                isNegotiating -> Icons.Rounded.Handshake
                                isRevisionOffer -> Icons.Rounded.Edit
                                else -> Icons.Rounded.CheckCircle
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (meeting.decision) {
                                "ACCEPTED" -> "Görüşmeyi Tamamla"
                                "REVISION" -> "Revizyon Şartını Kabul Et"
                                "REJECTED" -> "Görüşmeyi Tamamla"
                                else -> if (selectedMs != null) "Sözleşmeyi İmzala" else "Sözleşmeyi İmzala (Dosya Seç)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingMetricBox(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkNavy
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
    }
}

@Composable
private fun NegotiationActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = SurfaceWhite
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
