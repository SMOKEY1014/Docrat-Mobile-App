package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppConfig
import com.example.data.Vehicle
import com.example.ui.VwUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.VwOutlinedCard
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSurfaceOffWhite

private enum class StockSort(val label: String) {
    YEAR_DESC("Newest Year"),
    PRICE_ASC("Price: Low to High"),
    PRICE_DESC("Price: High to Low"),
    MILEAGE_ASC("Lowest Mileage")
}

@Composable
fun ShowroomScreen(
    uiState: VwUiState,
    getBranchName: (String) -> String,
    onOpenVehicle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "New", "Demo", "MasterCars", "Used")
    var selectedCategory by remember { mutableStateOf("All") }
    val bodyStyles = listOf("All", "Hatchbacks & Sedans", "SUVs", "Commercial")
    var selectedBodyStyle by remember { mutableStateOf("All") }
    var selectedHomeBranchId by remember { mutableStateOf<String?>(null) }
    var selectedSort by remember { mutableStateOf(StockSort.YEAR_DESC) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredVehicles = remember(
        uiState.vehicles,
        searchQuery,
        selectedCategory,
        selectedBodyStyle,
        selectedHomeBranchId,
        selectedSort
    ) {
        val q = searchQuery.trim().lowercase()
        val list = uiState.vehicles.filter { v ->
            val matchesQuery = q.isEmpty() ||
                v.title.lowercase().contains(q) ||
                v.make.lowercase().contains(q) ||
                v.model.lowercase().contains(q) ||
                v.colour.lowercase().contains(q) ||
                v.year.toString().contains(q)
            val matchesCat = selectedCategory == "All" ||
                v.category.equals(selectedCategory, ignoreCase = true)
            val matchesStyle = selectedBodyStyle == "All" ||
                v.bodyStyle.equals(selectedBodyStyle, ignoreCase = true)
            val matchesBranch = selectedHomeBranchId == null ||
                v.homeDealershipId == selectedHomeBranchId
            matchesQuery && matchesCat && matchesStyle && matchesBranch
        }
        when (selectedSort) {
            StockSort.YEAR_DESC -> list.sortedByDescending { it.year }
            StockSort.PRICE_ASC -> list.sortedBy { it.price }
            StockSort.PRICE_DESC -> list.sortedByDescending { it.price }
            StockSort.MILEAGE_ASC -> list.sortedBy { it.mileage }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        // Search & Filter Header
        Surface(color = VwCanvasWhite) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search model, year, colour...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = VwSlateMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VwNavy,
                        unfocusedBorderColor = VwHairlineBorder,
                        focusedContainerColor = VwSurfaceOffWhite,
                        unfocusedContainerColor = VwSurfaceOffWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("showroom_search_input")
                )

                val selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = VwCanvasWhite,
                    contentColor = VwNavy,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = VwNavy
                        )
                    }
                ) {
                    categories.forEach { cat ->
                        Tab(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            text = {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedCategory == cat) VwNavy else VwSlateMuted
                                )
                            }
                        )
                    }
                }

                // Body Style & Branch Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bodyStyles.forEach { style ->
                        val active = selectedBodyStyle == style
                        FilterChip(
                            selected = active,
                            onClick = { selectedBodyStyle = style },
                            label = { Text(style, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VwNavy,
                                selectedLabelColor = VwCanvasWhite
                            )
                        )
                    }
                    if (uiState.dealerships.isNotEmpty()) {
                        uiState.dealerships.forEach { branch ->
                            val active = selectedHomeBranchId == branch.id
                            FilterChip(
                                selected = active,
                                onClick = {
                                    selectedHomeBranchId = if (active) null else branch.id
                                },
                                label = {
                                    Text(
                                        text = "Branch: ${branch.displayTitle}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VwSkyLight,
                                    selectedLabelColor = VwNavy
                                )
                            )
                        }
                    }
                }
            }
        }

        // Count & Sort Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredVehicles.size} VEHICLES",
                style = TabularNumTextStyle.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = VwSlateMuted
            )
            Box {
                Surface(
                    onClick = { showSortMenu = true },
                    shape = RoundedCornerShape(8.dp),
                    color = VwCanvasWhite,
                    border = BorderStroke(1.dp, VwHairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "Sort vehicles",
                            tint = VwNavy,
                            modifier = Modifier.width(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedSort.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = VwInk
                        )
                    }
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    containerColor = VwCanvasWhite
                ) {
                    StockSort.entries.forEach { sortOption ->
                        DropdownMenuItem(
                            text = { Text(sortOption.label) },
                            onClick = {
                                selectedSort = sortOption
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

        if (filteredVehicles.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.DirectionsCar,
                title = if (uiState.isLoading) "Loading Master Stock" else "No Matching Vehicles",
                subtitle = if (uiState.isLoading) {
                    "Syncing live inventory across all active dealerships..."
                } else {
                    "Try clearing your search or selecting another category or branch filter."
                }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = if (maxWidth >= 640.dp) 2 else 1
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredVehicles, key = { it.id }) { vehicle ->
                        ShowroomVehicleCard(
                            vehicle = vehicle,
                            branchName = getBranchName(vehicle.homeDealershipId),
                            onClick = { onOpenVehicle(vehicle.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowroomVehicleCard(
    vehicle: Vehicle,
    branchName: String,
    onClick: () -> Unit
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vehicle_card_${vehicle.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .background(VwSurfaceOffWhite)
        ) {
            if (vehicle.primaryImage.isNotBlank()) {
                AsyncImage(
                    model = vehicle.primaryImage,
                    contentDescription = stringResource(R.string.cd_vehicle_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_showroom),
                    contentDescription = stringResource(R.string.cd_vehicle_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (vehicle.category.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VwNavy.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = vehicle.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = VwCanvasWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (branchName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VwCanvasWhite.copy(alpha = 0.94f)
                    ) {
                        Text(
                            text = branchName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VwNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = vehicle.title.ifBlank { "${vehicle.year} ${vehicle.make} ${vehicle.model}" },
                style = MaterialTheme.typography.titleLarge,
                color = VwInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = listOf(
                    vehicle.year.toString(),
                    AppConfig.formatMileage(vehicle.mileage),
                    vehicle.transmission,
                    vehicle.fuelType
                ).filter { it.isNotBlank() }.joinToString("  •  "),
                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                color = VwSlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = vehicle.displayPrice,
                    style = TabularNumTextStyle.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VwNavy
                )
                if (vehicle.monthlyFrom.isNotBlank()) {
                    Text(
                        text = "From ${vehicle.monthlyFrom}",
                        style = TabularNumTextStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = VwSkyAccent
                    )
                }
            }
        }
    }
}
