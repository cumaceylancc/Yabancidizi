package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.CinemaDarkGray
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.GhostText
import com.example.ui.theme.DividerGray

@Composable
fun DiscoverScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val discoverSelectedGenre by viewModel.discoverSelectedGenre.collectAsState()
    val filteredResults = viewModel.getDiscoverFilteredSeries()
    val allGenres = viewModel.getAllGenres()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        // Title Header
        Text(
            text = "Dizi Keşfet",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        )
        Text(
            text = "Yüzlerce popüler yabancı dizi arasından filtreleme yapın.",
            color = GhostText,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Modern Search Bar TextField
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Dizi adı, açıklama veya oyuncu ara...", color = GhostText, fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = GhostText,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Temizle",
                        tint = GhostText,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { viewModel.updateSearchQuery("") }
                    )
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinemaDarkGray,
                unfocusedContainerColor = CinemaDarkGray,
                focusedBorderColor = CinemaRed,
                unfocusedBorderColor = DividerGray,
                cursorColor = CinemaRed,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        // Horizontal Category Tab Row
        LazyRow(
            modifier = Modifier.padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(allGenres) { genre ->
                val isSelected = genre == discoverSelectedGenre
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) CinemaRed else CinemaDarkGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.selectDiscoverGenre(genre) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = genre,
                        color = if (isSelected) Color.White else GhostText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Active List Count Indicator
        Text(
            text = "${filteredResults.size} dizi listeleniyor",
            color = GhostText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Grid Content
        if (filteredResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = GhostText.copy(0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Aramanıza Uygun Sonuç Bulunamadı",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Farklı anahtar kelimeler girmeyi deneyin ya da kategori filtrelerinizi sıfırlayın.",
                        color = GhostText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredResults) { series ->
                    SeriesPosterCard(
                        series = series,
                        onClick = { viewModel.selectSeries(series) },
                        modifier = Modifier.fillMaxWidth(),
                        cardWidth = 180.dp // Expand card slightly in grid
                    )
                }
            }
        }
    }
}
