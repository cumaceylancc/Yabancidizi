package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaDarkGray
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.GhostText
import com.example.ui.theme.DividerGray
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val playingEpisode by viewModel.playingEpisode.collectAsState()
    val playingSeriesId by viewModel.playingSeriesId.collectAsState()
    val playingSeasonNum by viewModel.playingSeasonNumber.collectAsState()

    val series = remember(playingSeriesId) {
        viewModel.allSeries.find { it.id == playingSeriesId }
    }

    if (playingEpisode == null || series == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Oynatılacak bölüm bulunamadı.", color = GhostText)
        }
        return
    }

    val currentEpisode = playingEpisode!!
    val currentSeries = series!!

    // Player Playback States
    var isPlaying by remember { mutableStateOf(true) }
    var currentProgress by remember { mutableFloatStateOf(0.12f) }
    var videoSpeed by remember { mutableFloatStateOf(1.0f) }
    var selectedLanguage by remember { mutableStateOf("Türkçe Altyazı") }
    var userVolume by remember { mutableFloatStateOf(0.8f) }
    var ambientGlowEnabled by remember { mutableStateOf(true) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    // Auto advancing simulator timer
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (currentProgress < 1.0f) {
                delay(1000)
                currentProgress += 0.002f * videoSpeed
            }
        }
    }

    // Format simulated durations
    val totalSeconds = (currentEpisode.durationMinutes * 60)
    val elapsedSeconds = (totalSeconds * currentProgress).toInt()
    val remainingSeconds = totalSeconds - elapsedSeconds

    fun formatDuration(sec: Int): String {
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return if (h > 0) String.format("%02d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Back Arrow Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(CinemaDarkGray, RoundedCornerShape(18.dp))
                    .clickable { viewModel.navigateBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Geri Çık",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = "${currentSeries.title} • S${playingSeasonNum}B${currentEpisode.episodeNumber}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = currentEpisode.title,
                    color = GhostText,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        // 2. Video Player Board Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CinemaDarkGray)
                .border(1.dp, if (ambientGlowEnabled) CinemaRed.copy(0.3f) else DividerGray, RoundedCornerShape(12.dp))
        ) {
            // Static Poster backdrop
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currentSeries.backdropUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Blur Scrim with ambient backlight overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                (if (ambientGlowEnabled) CinemaRed.copy(alpha = 0.25f) else Color.Transparent),
                                Color.Black.copy(0.75f)
                            )
                        )
                    )
            )

            // Playback loading visual bars
            if (isPlaying) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { i ->
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = (20 + (i * 8)).dp)
                                .background(CinemaRed, RoundedCornerShape(2.dp))
                        )
                    }
                    Text(
                        text = "CANLI YAYIN SIMÜLATÖRÜ",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Duraklatıldı",
                        tint = Color.White.copy(0.7f),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            // Interactive HUD controls (Bottom Bar on video)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(0.6f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Oynat/Duraklat",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = "${formatDuration(elapsedSeconds)} / ${formatDuration(totalSeconds)}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Ambient Ambiance Glow Mode
                        Icon(
                            imageVector = if (ambientGlowEnabled) Icons.Default.MovieFilter else Icons.Default.VideoLabel,
                            contentDescription = "Ambiance Glow",
                            tint = if (ambientGlowEnabled) CinemaRed else Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { ambientGlowEnabled = !ambientGlowEnabled }
                        )

                        // Subtitle Button
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = "Altyazılar",
                            tint = Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { showSubtitleDialog = true }
                        )

                        // Speed Button
                        Text(
                            text = "${videoSpeed}x",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { showSpeedDialog = true }
                        )
                    }
                }
            }
        }

        // 3. Playback timeline slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Slider(
                value = currentProgress,
                onValueChange = { currentProgress = it },
                colors = SliderDefaults.colors(
                    activeTrackColor = CinemaRed,
                    inactiveTrackColor = DividerGray,
                    thumbColor = CinemaRed
                ),
                modifier = Modifier.padding(vertical = 0.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Simüle Edilen Yayın Çözünürlüğü: **1080p Ultra**", color = GhostText, fontSize = 10.sp)
                Text("Kalan Süre: -${formatDuration(remainingSeconds)}", color = GhostText, fontSize = 10.sp)
            }
        }

        // 4. Quick volume controller block
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CinemaDarkGray, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (userVolume > 0) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                tint = CinemaRed,
                contentDescription = "Ses",
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Ses Seviyesi",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = userVolume,
                onValueChange = { userVolume = it },
                colors = SliderDefaults.colors(
                    activeTrackColor = Color.White,
                    inactiveTrackColor = DividerGray,
                    thumbColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(userVolume * 100).toInt()}%",
                color = GhostText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 5. Episode Meta description
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = CinemaDarkGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Bölüm Bilgisi",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = currentEpisode.overview,
                    color = GhostText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // Binge Controls - Next / Prev Episode options
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val prevEpNum = currentEpisode.episodeNumber - 1
                    val season = currentSeries.seasons.find { it.seasonNumber == playingSeasonNum }
                    val prevEp = season?.episodes?.find { it.episodeNumber == prevEpNum }
                    if (prevEp != null) {
                        viewModel.playEpisode(currentSeries.id, playingSeasonNum, prevEp)
                    }
                },
                enabled = currentEpisode.episodeNumber > 1,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaDarkGray),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Önceki Bölüm", fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val nextEpNum = currentEpisode.episodeNumber + 1
                    val season = currentSeries.seasons.find { it.seasonNumber == playingSeasonNum }
                    val nextEp = season?.episodes?.find { it.episodeNumber == nextEpNum }
                    if (nextEp != null) {
                        viewModel.playEpisode(currentSeries.id, playingSeasonNum, nextEp)
                    }
                },
                enabled = currentSeries.seasons.find { it.seasonNumber == playingSeasonNum }?.episodes?.any { it.episodeNumber == currentEpisode.episodeNumber + 1 } ?: false,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Sonraki Bölüm", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }

    // Language Track Dialog Selector
    if (showSubtitleDialog) {
        AlertDialog(
            onDismissRequest = { showSubtitleDialog = false },
            title = { Text("Ses / Altyazı Dili", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Türkçe Altyazı", "Türkçe Dublaj", "İngilizce Altyazı (Original Audio)").forEach { lang ->
                        val isSel = lang == selectedLanguage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedLanguage = lang
                                    showSubtitleDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = lang, color = if (isSel) CinemaRed else Color.White, fontSize = 14.sp)
                            if (isSel) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = CinemaRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = CinemaDarkGray,
            shape = RoundedCornerShape(12.dp)
        )
    }

    // Speed Dialog Selector
    if (showSpeedDialog) {
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            title = { Text("Yayın Hızı", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                        val isSel = spd == videoSpeed
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    videoSpeed = spd
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "${spd}x", color = if (isSel) CinemaRed else Color.White, fontSize = 14.sp)
                            if (isSel) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = CinemaRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = CinemaDarkGray,
            shape = RoundedCornerShape(12.dp)
        )
    }
}
