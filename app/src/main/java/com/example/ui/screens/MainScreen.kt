package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlayerEntity
import com.example.data.model.RumorEntity
import com.example.data.model.NotificationEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.TransferViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TransferViewModel,
    modifier: Modifier = Modifier
) {
    // UI state flows
    val rumors by viewModel.allRumors.collectAsStateWithLifecycle()
    val filteredPlayers by viewModel.filteredPlayers.collectAsStateWithLifecycle()
    val favorites by viewModel.favoritePlayers.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val posFilter by viewModel.selectedPositionFilter.collectAsStateWithLifecycle()
    val selectedPlayer by viewModel.selectedPlayerForDetail.collectAsStateWithLifecycle()
    val scoutText by viewModel.scoutAnalysisText.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val showNotifDialog by viewModel.showNotificationsDialog.collectAsStateWithLifecycle()

    // Tab state (0: Söylentiler, 1: Oyuncular, 2: Favoriler)
    var activeTab by remember { mutableStateOf(0) }
    
    // Add custom rumor dialog state
    var showAddRumorDialog by remember { mutableStateOf(false) }

    // Count of unread notifications (simulated)
    val unreadNotifsCount = notifications.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CharcoalBg,
                    titleContentColor = SoftWhite
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Custom football emoji styled inside Compose
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(PitchGreen, CircleShape)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⚽",
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MertTransfer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = SoftWhite
                        )
                        Text(
                            text = ".tr",
                            fontWeight = FontWeight.Light,
                            fontSize = 20.sp,
                            color = PitchGreen
                        )
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(
                            onClick = { viewModel.showNotifications(true) },
                            modifier = Modifier.testTag("notification_bell")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Bildirimler",
                                tint = if (unreadNotifsCount > 0) PitchGreen else SoftWhite
                            )
                        }
                        if (unreadNotifsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(16.dp)
                                    .background(Color.Red, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadNotifsCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalBg,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Söylentiler") },
                    label = { Text("Söylentiler", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CharcoalBg,
                        selectedTextColor = PitchGreen,
                        indicatorColor = PitchGreen,
                        unselectedIconColor = SoftWhite.copy(alpha = 0.6f),
                        unselectedTextColor = SoftWhite.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_rumors")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Oyuncular") },
                    label = { Text("Oyuncular", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CharcoalBg,
                        selectedTextColor = PitchGreen,
                        indicatorColor = PitchGreen,
                        unselectedIconColor = SoftWhite.copy(alpha = 0.6f),
                        unselectedTextColor = SoftWhite.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_players")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Favoriler") },
                    label = { Text("Favoriler", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CharcoalBg,
                        selectedTextColor = PitchGreen,
                        indicatorColor = PitchGreen,
                        unselectedIconColor = SoftWhite.copy(alpha = 0.6f),
                        unselectedTextColor = SoftWhite.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_favorites")
                )
            }
        },
        floatingActionButton = {
            if (activeTab == 0) {
                FloatingActionButton(
                    onClick = { showAddRumorDialog = true },
                    containerColor = PitchGreen,
                    contentColor = CharcoalBg,
                    modifier = Modifier.testTag("add_rumor_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Fısıltı Ekle")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Söylenti Ekle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CharcoalBg)
                .padding(innerPadding)
        ) {
            // Background decor: stadium pitch lines drawn elegantly on canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                // Center line
                drawLine(
                    color = PitchBorder.copy(alpha = 0.2f),
                    start = androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2),
                    strokeWidth = strokeWidth
                )
                // Center circle
                drawCircle(
                    color = PitchBorder.copy(alpha = 0.2f),
                    radius = 80.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                )
            }

            // Screen content switcher
            when (activeTab) {
                0 -> RumorsTabScreen(
                    rumors = rumors,
                    onUpvote = { id -> viewModel.upvoteRumor(id) },
                    onDownvote = { id -> viewModel.downvoteRumor(id) },
                    onAnalyzeAI = { rumor ->
                        val matchedPlayer = viewModel.allPlayers.value.find { it.id == rumor.playerId }
                        if (matchedPlayer != null) {
                            viewModel.selectPlayerForDetail(matchedPlayer)
                            viewModel.analyzeTransferWithAI(matchedPlayer, rumor)
                        } else {
                            // Create generic player details for Gemini
                            val dummyPlayer = PlayerEntity(
                                id = rumor.playerId,
                                name = rumor.playerName,
                                age = 25,
                                position = "Oyuncu",
                                currentClub = rumor.fromClub,
                                nationality = "Bilinmiyor",
                                marketValue = rumor.estimatedFee,
                                marketValueAmount = 15.0,
                                goals = 5,
                                assists = 4,
                                matchesPlayed = 18,
                                contractUntil = "2027",
                                rating = 7.8,
                                clubColorHex = "#2196F3"
                            )
                            viewModel.selectPlayerForDetail(dummyPlayer)
                            viewModel.analyzeTransferWithAI(dummyPlayer, rumor)
                        }
                    }
                )
                1 -> PlayersTabScreen(
                    players = filteredPlayers,
                    searchQuery = searchQuery,
                    onSearchChange = { viewModel.updateSearchQuery(it) },
                    posFilter = posFilter,
                    onPosFilterChange = { viewModel.updatePositionFilter(it) },
                    onPlayerClick = { player -> viewModel.selectPlayerForDetail(player) }
                )
                2 -> FavoritesTabScreen(
                    favoritePlayers = favorites,
                    onPlayerClick = { player -> viewModel.selectPlayerForDetail(player) }
                )
            }

            // Notification History Center Dialog
            if (showNotifDialog) {
                NotificationsDialog(
                    notifications = notifications,
                    onDismiss = { viewModel.showNotifications(false) },
                    onClearAll = { viewModel.clearNotifications() }
                )
            }

            // Player Profile & Detailed Stats Bottom Sheet Dialog
            selectedPlayer?.let { player ->
                PlayerDetailDialog(
                    player = player,
                    rumors = rumors.filter { it.playerId == player.id || it.playerName.contains(player.name, ignoreCase = true) },
                    scoutText = scoutText,
                    isAnalyzing = isAnalyzing,
                    onDismiss = { viewModel.selectPlayerForDetail(null) },
                    onToggleFavorite = { viewModel.toggleFavorite(player) },
                    onAnalyzeAI = { rumor -> viewModel.analyzeTransferWithAI(player, rumor) }
                )
            }

            // Add Custom Rumor Dialog
            if (showAddRumorDialog) {
                AddRumorDialog(
                    onDismiss = { showAddRumorDialog = false },
                    onAddRumor = { name, from, to, fee, like, desc, src ->
                        viewModel.createCustomRumor(name, from, to, fee, like, desc, src)
                        showAddRumorDialog = false
                    }
                )
            }
        }
    }
}

// ==========================================
// RUMORS TAB SCREEN
// ==========================================
@Composable
fun RumorsTabScreen(
    rumors: List<RumorEntity>,
    onUpvote: (String) -> Unit,
    onDownvote: (String) -> Unit,
    onAnalyzeAI: (RumorEntity) -> Unit
) {
    if (rumors.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Home, contentDescription = "Boş", tint = PitchGreen.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Hiç söylenti bulunamadı.", color = SoftWhite, fontSize = 16.sp)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Hero News Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepGrass.copy(alpha = 0.4f), CharcoalBg)
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .background(Color.Red, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("GÜNÜN FIRTINASI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "MertTransfer AI Scout Şefi ile Akıllı Analiz Devrede!",
                                color = SoftWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Her söylentinin altındaki butona basarak taktiksel rapor alın.",
                                color = SoftWhite.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            items(rumors, key = { it.id }) { rumor ->
                RumorItemCard(
                    rumor = rumor,
                    onUpvote = { onUpvote(rumor.id) },
                    onDownvote = { onDownvote(rumor.id) },
                    onAnalyzeAI = { onAnalyzeAI(rumor) }
                )
            }
        }
    }
}

@Composable
fun RumorItemCard(
    rumor: RumorEntity,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    onAnalyzeAI: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rumor_card_${rumor.id}"),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (rumor.isHot) PitchGreen.copy(alpha = 0.4f) else PitchBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Source & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Kaynak",
                        tint = PitchGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Kaynak: ${rumor.source}",
                        color = SoftWhite.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                if (rumor.isHot) {
                    Box(
                        modifier = Modifier
                            .background(Color.Red, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("SICAK GELİŞME", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }
                } else {
                    Text(
                        text = rumor.dateStr,
                        color = SoftWhite.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Route: Player and Club Shift
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rumor.playerName,
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rumor.fromClub,
                            color = SoftWhite.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Transfer",
                            tint = PitchGreen,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = rumor.toClub,
                            color = PitchGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Cost Badge
                Box(
                    modifier = Modifier
                        .background(PitchBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = rumor.estimatedFee,
                        color = PitchGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Short Description
            Text(
                text = rumor.description,
                color = SoftWhite.copy(alpha = 0.9f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Likelihood Meter
            val meterColor = when {
                rumor.likelihood >= 75 -> PitchGreen
                rumor.likelihood >= 40 -> AmberAlert
                else -> RedCold
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gerçekleşme İhtimali", color = SoftWhite.copy(alpha = 0.6f), fontSize = 11.sp)
                    Text(
                        text = "%${rumor.likelihood}",
                        color = meterColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = rumor.likelihood / 100f,
                    color = meterColor,
                    trackColor = PitchBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = PitchBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons: Up/Down voting and AI Scout button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fan Voting
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onUpvote, modifier = Modifier.size(36.dp)) {
                        Text("👍", fontSize = 16.sp)
                    }
                    Text(
                        text = rumor.upvotes.toString(),
                        color = PitchGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 12.dp)
                    )

                    IconButton(onClick = onDownvote, modifier = Modifier.size(36.dp)) {
                        Text("👎", fontSize = 16.sp)
                    }
                    Text(
                        text = rumor.downvotes.toString(),
                        color = RedCold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // AI Scout Analysis Action
                Button(
                    onClick = onAnalyzeAI,
                    colors = ButtonDefaults.buttonColors(containerColor = PitchGreen.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PitchGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "AI Scout",
                        tint = PitchGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI Scout Analizi",
                        color = PitchGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// PLAYERS TAB SCREEN
// ==========================================
@Composable
fun PlayersTabScreen(
    players: List<PlayerEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    posFilter: String,
    onPosFilterChange: (String) -> Unit,
    onPlayerClick: (PlayerEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filters Box
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
                placeholder = { Text("Oyuncu, kulüp veya uyruk ara...", color = SoftWhite.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara", tint = PitchGreen) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite,
                    focusedBorderColor = PitchGreen,
                    unfocusedBorderColor = PitchBorder,
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal position filter chips
            val positions = listOf("Tümü", "Santrafor", "On Numara", "Merkez Orta Saha", "Sağ Kanat", "Sol Kanat")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                positions.forEach { pos ->
                    val isSelected = posFilter == pos
                    FilterChip(
                        selected = isSelected,
                        onClick = { onPosFilterChange(pos) },
                        label = { Text(pos, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PitchGreen,
                            selectedLabelColor = CharcoalBg,
                            containerColor = CardDark,
                            labelColor = SoftWhite
                        )
                    )
                }
            }
        }

        // Market Players List
        if (players.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Aranan kriterlerde oyuncu bulunamadı.", color = SoftWhite.copy(alpha = 0.6f))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(players, key = { it.id }) { player ->
                    PlayerRowCard(player = player, onClick = { onPlayerClick(player) })
                }
            }
        }
    }
}

@Composable
fun PlayerRowCard(
    player: PlayerEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("player_card_${player.id}"),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PitchBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Simulated club/avatar graphic
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(android.graphics.Color.parseColor(player.clubColorHex)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.name.firstOrNull()?.toString() ?: "",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Name & Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(player.position, color = SoftWhite.copy(alpha = 0.6f), fontSize = 11.sp)
                    Text("•", color = SoftWhite.copy(alpha = 0.4f), fontSize = 11.sp)
                    Text(player.currentClub, color = PitchGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Stats Quick-View
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = "Rating: ${player.rating}",
                    color = AmberAlert,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "${player.goals}G / ${player.assists}A",
                    color = SoftWhite.copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }

            // Market Value Badge
            Box(
                modifier = Modifier
                    .background(PitchGreen.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .border(1.dp, PitchGreen.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = player.marketValue,
                    color = PitchGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ==========================================
// FAVORITES TAB SCREEN
// ==========================================
@Composable
fun FavoritesTabScreen(
    favoritePlayers: List<PlayerEntity>,
    onPlayerClick: (PlayerEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Watched Notification Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, PitchBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = "Zil", tint = PitchGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mert Transfer Bildirim Ayarları", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Aşağıdaki alarmlar favorileriniz için etkindir. Favori oyuncularınıza ilişkin her transfer söylentisi anında bildirim kutunuza düşer.",
                    color = SoftWhite.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                // Simulated setting switches
                NotifSettingRow(label = "Piyasa Değeri Değişim Alarmları", checked = true)
                NotifSettingRow(label = "Sıcak Söylenti Bildirimleri", checked = true)
                NotifSettingRow(label = "Kulüp Gelişme Alarmları", checked = false)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Takip Ettiğim Oyuncular (${favoritePlayers.size})",
            color = SoftWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (favoritePlayers.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardDark.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, PitchBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Star, contentDescription = "Boş", tint = SoftWhite.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Henüz favori oyuncunuz yok.",
                            color = SoftWhite.copy(alpha = 0.5f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Oyuncu istatistiklerinde kartın içindeki yıldız simgesine basarak ekleyebilirsiniz.",
                            color = SoftWhite.copy(alpha = 0.4f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                favoritePlayers.forEach { player ->
                    PlayerRowCard(player = player, onClick = { onPlayerClick(player) })
                }
            }
        }
    }
}

@Composable
fun NotifSettingRow(label: String, checked: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SoftWhite, fontSize = 12.sp)
        Switch(
            checked = checked,
            onCheckedChange = { /* Simulated static toggle */ },
            colors = SwitchDefaults.colors(
                checkedThumbColor = CharcoalBg,
                checkedTrackColor = PitchGreen,
                uncheckedThumbColor = SoftWhite.copy(alpha = 0.7f),
                uncheckedTrackColor = PitchBorder
            )
        )
    }
}

// ==========================================
// NOTIFICATIONS DIALOG / BOX
// ==========================================
@Composable
fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .testTag("notifications_dialog_surface"),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, PitchGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = "Bildirimler", tint = PitchGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gelişmeler & Alarmlar",
                            color = SoftWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = SoftWhite)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(color = PitchBorder)

                // List
                Box(modifier = Modifier.weight(1f)) {
                    if (notifications.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Yeni bir bildirim bulunmuyor.", color = SoftWhite.copy(alpha = 0.5f), fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            items(notifications) { item ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(PitchBorder.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .border(1.dp, PitchBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = item.title,
                                            color = PitchGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.message,
                                            color = SoftWhite,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = PitchBorder)

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onClearAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = RedCold)
                    ) {
                        Text("Tümünü Temizle", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = PitchGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Anlaşıldı", color = CharcoalBg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// PLAYER STATS & AI ANALYST DIALOG
// ==========================================
@Composable
fun PlayerDetailDialog(
    player: PlayerEntity,
    rumors: List<RumorEntity>,
    scoutText: String?,
    isAnalyzing: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAnalyzeAI: (RumorEntity) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("player_detail_dialog"),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, PitchBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header with back & Favorite button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = SoftWhite)
                    }
                    
                    Text("Oyuncu Profili", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_button_${player.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Favoriye Ekle",
                            tint = if (player.isFavorite) PitchGreen else SoftWhite.copy(alpha = 0.4f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Avatar / Branding Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CharcoalBg),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(android.graphics.Color.parseColor(player.clubColorHex)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(player.name.firstOrNull()?.toString() ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(player.name, color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(player.position, color = SoftWhite.copy(alpha = 0.7f), fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("•", color = SoftWhite.copy(alpha = 0.5f), fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(player.currentClub, color = PitchGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Grid
                Text("Detaylı Sezon İstatistikleri", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(label = "Yaş / Uyruk", value = "${player.age} / ${player.nationality}", modifier = Modifier.weight(1f))
                    StatCard(label = "Sözleşme", value = player.contractUntil, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(label = "Maç Sayısı", value = player.matchesPlayed.toString(), modifier = Modifier.weight(1f))
                    StatCard(label = "Gol / Asist", value = "${player.goals} G / ${player.assists} A", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(label = "Piyasa Değeri", value = player.marketValue, valueColor = PitchGreen, modifier = Modifier.weight(1f))
                    StatCard(label = "Scout Notu", value = "${player.rating} / 10", valueColor = AmberAlert, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Associated Rumor & AI Coach
                Text("Aktif Transfer Söylentileri", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                if (rumors.isEmpty()) {
                    Text(
                        "Bu oyuncu için şu anda aktif bir söylenti bulunmamaktadır.",
                        color = SoftWhite.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    rumors.forEach { rumor ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalBg),
                            border = BorderStroke(1.dp, PitchBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${rumor.fromClub} ➡️ ${rumor.toClub}",
                                        color = PitchGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "%${rumor.likelihood} Olasılık",
                                        color = if (rumor.likelihood >= 60) PitchGreen else AmberAlert,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(rumor.description, color = SoftWhite.copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 15.sp)
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Button(
                                    onClick = { onAnalyzeAI(rumor) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = PitchGreen),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = "Yapay Zeka", tint = CharcoalBg, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI Scout Analizi Başlat", color = CharcoalBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // AI Response Display Box
                scoutText?.let { analysis ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PitchGreen.copy(alpha = 0.05f)),
                        border = BorderStroke(1.dp, PitchGreen)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Yapay Zeka", tint = PitchGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Scout Şefi Analiz Raporu", color = PitchGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            if (isAnalyzing) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(color = PitchGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(analysis, color = SoftWhite, fontSize = 12.sp, fontStyle = FontStyle.Italic)
                                }
                            } else {
                                Text(
                                    text = analysis,
                                    color = SoftWhite,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    valueColor: Color = SoftWhite,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CharcoalBg),
        border = BorderStroke(1.dp, PitchBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = SoftWhite.copy(alpha = 0.5f), fontSize = 10.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

// ==========================================
// ADD CUSTOM RUMOR DIALOG
// ==========================================
@Composable
fun AddRumorDialog(
    onDismiss: () -> Unit,
    onAddRumor: (String, String, String, String, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf("") }
    var likelihood by remember { mutableStateOf(50f) }
    var desc by remember { mutableStateOf("") }
    var src by remember { mutableStateOf("") }

    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("add_rumor_dialog_surface"),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, PitchGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Yeni Söylenti Paylaş", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = SoftWhite)
                    }
                }

                HorizontalDivider(color = PitchBorder)

                Spacer(modifier = Modifier.height(12.dp))

                // Input fields
                RumorInputField(label = "Oyuncu Adı *", value = name, onValueChange = { name = it }, placeholder = "Örn: Arda Güler")
                RumorInputField(label = "Mevcut Kulübü *", value = from, onValueChange = { from = it }, placeholder = "Örn: Real Madrid")
                RumorInputField(label = "İlgi Duyan Kulüp *", value = to, onValueChange = { to = it }, placeholder = "Örn: Bayer Leverkusen")
                RumorInputField(label = "Tahmini Bonservis Bedeli *", value = fee, onValueChange = { fee = it }, placeholder = "Örn: €35.00m veya Kiralık")
                RumorInputField(label = "Söylenti Kaynağı *", value = src, onValueChange = { src = it }, placeholder = "Örn: Fabrizio Romano")
                
                // Likelihood slider
                Spacer(modifier = Modifier.height(8.dp))
                Text("Gerçekleşme İhtimali: %${likelihood.toInt()}", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Slider(
                    value = likelihood,
                    onValueChange = { likelihood = it },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = PitchGreen,
                        activeTrackColor = PitchGreen,
                        inactiveTrackColor = PitchBorder
                    )
                )

                RumorInputField(
                    label = "Açıklama / Detaylar *",
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = "Örn: Kulüpler prensipte anlaştı, oyuncu şartları görüşüyor...",
                    singleLine = false
                )

                errorText?.let { err ->
                    Text(err, color = RedCold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || from.isBlank() || to.isBlank() || fee.isBlank() || desc.isBlank() || src.isBlank()) {
                            errorText = "Lütfen tüm yıldızlı (*) alanları doldurun."
                        } else {
                            onAddRumor(name, from, to, fee, likelihood.toInt(), desc, src)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_rumor_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PitchGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Fısıltıyı Paylaş", color = CharcoalBg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun RumorInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, color = SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = SoftWhite.copy(alpha = 0.4f), fontSize = 13.sp) },
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 3,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SoftWhite,
                unfocusedTextColor = SoftWhite,
                focusedBorderColor = PitchGreen,
                unfocusedBorderColor = PitchBorder,
                focusedContainerColor = CharcoalBg,
                unfocusedContainerColor = CharcoalBg
            )
        )
    }
}
