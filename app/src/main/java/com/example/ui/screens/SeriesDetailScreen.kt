package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Series
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.CinemaDarkGray
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GhostText
import com.example.ui.theme.DividerGray

@Composable
fun SeriesDetailScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val series by viewModel.selectedSeries.collectAsState()
    val selectedSeasonNum by viewModel.selectedSeasonNumber.collectAsState()
    val watchedList by viewModel.watchedEpisodes.collectAsState()

    if (series == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Dizi bilgisi bulunamadı.", color = GhostText)
        }
        return
    }

    val currentSeries = series!!
    val isFavorite = viewModel.isSeriesFavorite(currentSeries.id)
    val totalEpisodesCount = viewModel.getSeriesTotalEpisodesCount(currentSeries)
    val watchedEpisodesCount = viewModel.getSeriesWatchedCount(currentSeries)
    val completionRatio = viewModel.getSeriesProgress(currentSeries)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 1. BackDrop Header Banner with Floating Back Arrow and Heart Favorite Buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currentSeries.backdropUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = currentSeries.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Scrim Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(0.4f),
                                Color.Transparent,
                                Color(0xD008080A),
                                Color(0xFF08080A)
                            )
                        )
                    )
            )

            // Floating Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Return Arrow Icon Button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.Black.copy(0.5f), RoundedCornerShape(19.dp))
                        .clickable { viewModel.navigateBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Geri Git",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Favorite Bookmark Bookmark Icon Button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.Black.copy(0.5f), RoundedCornerShape(19.dp))
                        .clickable { viewModel.toggleFavorite(currentSeries) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorilere Ekle",
                        tint = if (isFavorite) CinemaRed else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 2. Info Content Block
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Header titles row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentSeries.title,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        lineHeight = 28.sp
                    )
                    Text(
                        text = "${currentSeries.originalTitle} • ${currentSeries.year} • ${currentSeries.status}",
                        color = GhostText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                RatingBadge(rating = currentSeries.rating, modifier = Modifier.padding(start = 12.dp))
            }

            // Genre scrolling Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                items(currentSeries.genres) { genre ->
                    Box(
                        modifier = Modifier
                            .background(CinemaDarkGray, RoundedCornerShape(6.dp))
                            .border(1.dp, DividerGray, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = genre, color = GhostText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Binge Tracking Tracker Progress Bar Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = CinemaDarkGray)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "İzleme Takipçi İlerlemesi",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "$watchedEpisodesCount / $totalEpisodesCount Bölüm İzlendi",
                            color = CinemaRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { completionRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = CinemaRed,
                        trackColor = DividerGray,
                        strokeCap = StrokeCap.Round
                    )

                    val progressPercentage = (completionRatio * 100).toInt()
                    Text(
                        text = if (progressPercentage == 100) 
                            "Harika! Bu yabancı seriyi tamamen bitirdiniz. 🎉" 
                        else if (progressPercentage > 0) 
                            "İyi gidiyorsunuz, maratona devam edin! ☕" 
                        else 
                            "İlk bölümü izleyerek maratonu başlatın!",
                        color = GhostText,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            // Overview summary text
            Column {
                Text(
                    text = "Özet",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = currentSeries.description,
                    color = GhostText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            // Cast / Creator details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaDarkGray, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row {
                    Text(text = "Yapımcı: ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = currentSeries.creator, color = GhostText, fontSize = 12.sp)
                }
                Row {
                    Text(text = "Oyuncular: ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = currentSeries.cast.joinToString(", "), color = GhostText, fontSize = 12.sp)
                }
            }

            // Divider Line
            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 4.dp))

            // 3. Seasons & Episode list section
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text = "Bölümler & Sezonlar",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Season Selector layout Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentSeries.seasons.forEach { s ->
                        val isSelected = s.seasonNumber == selectedSeasonNum
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) CinemaRed else CinemaDarkGray,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { viewModel.selectSeason(s.seasonNumber) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${s.seasonNumber}. Sezon",
                                color = if (isSelected) Color.White else GhostText,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Batch Operations - Mark All / Unmark All
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.markAllEpisodesAsWatched(currentSeries, selectedSeasonNum) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, DividerGray),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Tümünü İzlendi Yap", fontSize = 11.sp, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { viewModel.markAllEpisodesAsUnwatched(currentSeries, selectedSeasonNum) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, DividerGray),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sezon İzlemesini Sıfırla", fontSize = 11.sp, color = GhostText)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Episode List mapping
                val currentSeason = currentSeries.seasons.find { s -> s.seasonNumber == selectedSeasonNum }
                currentSeason?.episodes?.forEach { episode ->
                    val isWatched = viewModel.isEpisodeWatched(currentSeries.id, selectedSeasonNum, episode.episodeNumber)
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isWatched) CinemaDarkGray.copy(0.6f) else CinemaDarkGray
                        ),
                        border = if (isWatched) BorderStroke(1.dp, CinemaRed.copy(0.15f)) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Bullet Indicator or play icon
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(
                                                if (isWatched) CinemaRed.copy(0.1f) else DividerGray,
                                                RoundedCornerShape(13.dp)
                                            )
                                            .clickable { viewModel.playEpisode(currentSeries.id, selectedSeasonNum, episode) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Oynat",
                                            tint = if (isWatched) CinemaRed else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${episode.episodeNumber}. Bölüm: ${episode.title}",
                                            color = if (isWatched) Color.White.copy(0.7f) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${episode.durationMinutes} dakika",
                                            color = if (isWatched) CinemaRed.copy(0.6f) else CinemaRed,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Watched checkbox Icon
                                IconButton(
                                    onClick = { 
                                        viewModel.toggleEpisodeWatched(
                                            currentSeries.id, 
                                            selectedSeasonNum, 
                                            episode.episodeNumber
                                        ) 
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isWatched) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
                                        contentDescription = "İzlendi Olarak İşaretle",
                                        tint = if (isWatched) CinemaRed else GhostText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Text(
                                text = episode.overview,
                                color = if (isWatched) GhostText.copy(0.6f) else GhostText,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
