package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaderboardCategory
import com.example.data.LeaderboardEntry
import com.example.data.UiState
import com.example.data.WeekCalendar
import com.example.game.BatSkinPreview
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight

@Composable
fun RanksScreen(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    currentUserId: String,
    localAvatarPath: String = "",
    onSwitchToGoogle: (() -> Unit)? = null,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(LeaderboardCategory.BLOOD) }
    val currentWeekKey = remember { WeekCalendar.currentWeekKey() }

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            // Atmospheric Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                MistyCaveBackground(modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(VoidMidnight.copy(alpha = 0.2f), VoidMidnight.copy(alpha = 0.92f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = appStrings().leaderboardTitle,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                    )
                    Text(
                        "Live BLOOD, LEVELS, and BAT FRIENDS standings",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonMuted,
                    )
                }
            }

            // Players of the Week Top 3 Podium Banner above category tabs
            val topPlayers = remember(leaderboardState, currentWeekKey) {
                when (leaderboardState) {
                    is UiState.Success -> leaderboardState.data
                        .filter { it.weeklyPoints(currentWeekKey) > 0L }
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.weeklyPoints(currentWeekKey) }
                                .thenByDescending { it.displayBestScore(currentWeekKey) }
                                .thenByDescending { it.displayBlood(currentWeekKey) }
                                .thenByDescending { it.displayBatFriends(currentWeekKey) },
                        )
                        .take(3)
                    else -> emptyList()
                }
            }
            if (leaderboardState is UiState.Success) {
                PlayersOfTheWeekBanner(
                    topThree = topPlayers,
                    currentUserId = currentUserId,
                    localAvatarPath = localAvatarPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }

            // Category Segmented Control
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                LeaderboardCategory.entries.forEachIndexed { idx, cat ->
                    SegmentedButton(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = LeaderboardCategory.entries.size,
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BloodCrimson,
                            activeContentColor = MoonSilver,
                            inactiveContainerColor = CavernIndigo,
                            inactiveContentColor = MoonMuted,
                        ),
                        modifier = Modifier.testTag("leaderboard_tab_${cat.name.lowercase()}"),
                    ) {
                        Text(cat.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }

            if (onSwitchToGoogle != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                        .border(1.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Guest score is local. Sign in for global rankings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = onSwitchToGoogle,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StormViolet,
                                contentColor = VoidMidnight,
                            ),
                            modifier = Modifier.testTag("ranks_guest_sign_in_button"),
                        ) {
                            Text("Sign In", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            when (leaderboardState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = StormVioletLight)
                    }
                }
                is UiState.Error -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CavernIndigo,
                            modifier = Modifier.border(1.dp, BloodBright.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        ) {
                            Text(
                                text = leaderboardState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoonSilver,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val sorted = remember(leaderboardState.data, selectedCategory, currentWeekKey) {
                        when (selectedCategory) {
                            LeaderboardCategory.BLOOD -> leaderboardState.data.sortedWith(
                                compareByDescending<LeaderboardEntry> { it.totalBlood.coerceAtLeast(0L) }
                                    .thenByDescending { it.resolvedLevel }
                                    .thenByDescending { it.weeklyPoints(currentWeekKey) },
                            )
                            LeaderboardCategory.LEVELS -> leaderboardState.data.sortedWith(
                                compareByDescending<LeaderboardEntry> { it.resolvedLevel }
                                    .thenByDescending { it.totalBlood.coerceAtLeast(0L) }
                                    .thenByDescending { it.totalBatFriends.coerceAtLeast(0L) },
                            )
                            LeaderboardCategory.BAT_FRIENDS -> leaderboardState.data.sortedWith(
                                compareByDescending<LeaderboardEntry> { it.totalBatFriends.coerceAtLeast(0L) }
                                    .thenByDescending { it.resolvedLevel }
                                    .thenByDescending { it.weeklyPoints(currentWeekKey) },
                            )
                        }
                    }
                    if (sorted.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Rounded.Leaderboard,
                                    contentDescription = null,
                                    tint = MoonMuted,
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    "No rankings yet — complete your first run to claim #1!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MoonMuted,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            itemsIndexed(sorted, key = { _, item -> item.userId.ifBlank { item.id } }) { index, entry ->
                                val isMe = entry.userId == currentUserId
                                LeaderboardRow(
                                    rank = index + 1,
                                    entry = entry,
                                    category = selectedCategory,
                                    currentWeekKey = currentWeekKey,
                                    isMe = isMe,
                                    localAvatarPath = if (isMe) localAvatarPath else "",
                                )
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .testTag("ranks_close_button"),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VoidMidnight.copy(alpha = 0.68f))
                    .border(1.dp, MoonSilver.copy(alpha = 0.36f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = appStrings().close,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PlayersOfTheWeekBanner(
    topThree: List<LeaderboardEntry>,
    currentUserId: String,
    localAvatarPath: String,
    modifier: Modifier = Modifier,
) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CavernIndigo.copy(alpha = 0.92f),
        shadowElevation = 6.dp,
        modifier = modifier
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFFCBD5E1).copy(alpha = 0.45f),
                        RelicGold.copy(alpha = 0.85f),
                        Color(0xFFD97706).copy(alpha = 0.5f),
                    ),
                ),
                shape = RoundedCornerShape(22.dp),
            )
            .testTag("leaderboard_podium_banner"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RelicGold.copy(alpha = 0.14f),
                            CavernElevated.copy(alpha = 0.35f),
                            VoidMidnight.copy(alpha = 0.45f),
                        ),
                    ),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = "PLAYERS OF THE WEEK",
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = 1.6.sp,
                        color = RelicGold,
                    )
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = RelicGold,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Top,
                ) {
                    PodiumPlayerSlot(
                        rank = 2,
                        entry = second,
                        avatarSize = 54.dp,
                        badgeSize = 24.dp,
                        borderColor = Color(0xFFCBD5E1),
                        currentUserId = currentUserId,
                        localAvatarPath = localAvatarPath,
                        modifier = Modifier.weight(1f),
                    )
                    PodiumPlayerSlot(
                        rank = 1,
                        entry = first,
                        avatarSize = 74.dp,
                        badgeSize = 28.dp,
                        borderColor = RelicGold,
                        currentUserId = currentUserId,
                        localAvatarPath = localAvatarPath,
                        modifier = Modifier.weight(1.18f),
                    )
                    PodiumPlayerSlot(
                        rank = 3,
                        entry = third,
                        avatarSize = 54.dp,
                        badgeSize = 24.dp,
                        borderColor = Color(0xFFD97706),
                        currentUserId = currentUserId,
                        localAvatarPath = localAvatarPath,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PodiumPlayerSlot(
    rank: Int,
    entry: LeaderboardEntry?,
    avatarSize: Dp,
    badgeSize: Dp,
    borderColor: Color,
    currentUserId: String,
    localAvatarPath: String,
    modifier: Modifier = Modifier,
) {
    val isFirst = rank == 1
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Fixed-height centered slot keeps all 3 avatars centered on one middle line and all 3 names aligned below
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
            ) {
                if (entry != null) {
                    Box(
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                            .border(if (isFirst) 2.5.dp else 1.8.dp, borderColor, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PlayerAvatarView(
                            displayName = entry.playerName,
                            avatarPreset = entry.avatarPreset,
                            localAvatarPath = if (entry.userId == currentUserId) localAvatarPath else "",
                            size = avatarSize - 4.dp,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                            .background(VoidMidnight.copy(alpha = 0.55f))
                            .border(1.4.dp, borderColor.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelLarge,
                            color = borderColor.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Little trophy badge with rank digit (1, 2, 3) at top-right of the profile picture
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .size(badgeSize)
                        .clip(CircleShape)
                        .background(VoidMidnight)
                        .border(1.3.dp, borderColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Rank #$rank trophy",
                        tint = borderColor,
                        modifier = Modifier.size(badgeSize * 0.78f),
                    )
                    Text(
                        text = "$rank",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (isFirst) 11.sp else 9.5.sp,
                        lineHeight = if (isFirst) 11.sp else 9.5.sp,
                        color = VoidMidnight,
                        modifier = Modifier.offset(y = (-2).dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = entry?.playerName ?: "—",
            fontFamily = ArcadeDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isFirst) 13.5.sp else 12.sp,
            letterSpacing = 0.6.sp,
            color = if (entry == null) MoonMuted else borderColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 1.dp),
        )

        Spacer(modifier = Modifier.height(4.dp))

        PodiumPrizeBadge(
            rank = rank,
            accentColor = borderColor,
        )
    }
}

@Composable
private fun PodiumPrizeBadge(
    rank: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val prize = com.example.data.WeeklyPrizeCatalog.forRank(rank) ?: return
    val coinAmount = prize.coins
    val bloodAmount = prize.blood
    val powerUpIcons = prize.boosts.map { boost ->
        when (boost) {
            com.example.data.BoostType.HEART -> R.drawable.ic_powerup_extra_heart
            com.example.data.BoostType.SHIELD -> R.drawable.ic_shield_bubble
            com.example.data.BoostType.MAGNET -> R.drawable.ic_powerup_magnet
            com.example.data.BoostType.DOUBLE_X2 -> R.drawable.ic_double_x2
        }
    }
    val rankLabel = when (rank) {
        1 -> "1st"
        2 -> "2nd"
        else -> "3rd"
    }
    val prizeDescription = "$rankLabel prize: ${prize.summaryText()}"

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = VoidMidnight.copy(alpha = 0.72f),
        modifier = modifier
            .fillMaxWidth()
            .border(0.9.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(9.dp))
            .testTag("podium_prize_rank_$rank"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_coin_points),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "$coinAmount",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        color = RelicGold,
                        maxLines = 1,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_blood_orb),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "$bloodAmount",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        color = BloodBright,
                        maxLines = 1,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            ) {
                Text(
                    text = "+1",
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 9.5.sp,
                    color = accentColor,
                    maxLines = 1,
                )
                powerUpIcons.forEachIndexed { idx, resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = if (idx == 0) prizeDescription else null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(12.5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntry,
    category: LeaderboardCategory,
    currentWeekKey: String,
    isMe: Boolean,
    localAvatarPath: String,
) {
    val rankColor = when (rank) {
        1 -> RelicGold
        2 -> Color(0xFFCBD5E1)
        3 -> Color(0xFFD97706)
        else -> MoonMuted
    }
    val metricValue = when (category) {
        LeaderboardCategory.BLOOD -> "${entry.totalBlood.coerceAtLeast(0L)}"
        LeaderboardCategory.LEVELS -> "LVL ${entry.resolvedLevel}"
        LeaderboardCategory.BAT_FRIENDS -> "${entry.totalBatFriends.coerceAtLeast(0L)}"
    }
    val metricIcon = when (category) {
        LeaderboardCategory.BLOOD -> Icons.Rounded.WaterDrop
        LeaderboardCategory.LEVELS -> Icons.Rounded.Star
        LeaderboardCategory.BAT_FRIENDS -> Icons.Rounded.Groups
    }
    val metricTint = when (category) {
        LeaderboardCategory.BLOOD -> BloodBright
        LeaderboardCategory.LEVELS -> RelicGold
        LeaderboardCategory.BAT_FRIENDS -> Color(0xFFFF8A00)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isMe) CavernElevated else CavernIndigo,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isMe) 1.5.dp else 1.dp,
                color = if (isMe) StormVioletLight else CavernOutline.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (rank <= 3) rankColor.copy(alpha = 0.18f) else VoidMidnight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelLarge,
                    color = rankColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            PlayerAvatarView(
                displayName = entry.playerName,
                avatarPreset = entry.avatarPreset,
                localAvatarPath = localAvatarPath,
                size = 42.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isMe) "${entry.playerName} (You)" else entry.playerName,
                style = MaterialTheme.typography.titleMedium,
                color = MoonSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (category == LeaderboardCategory.BAT_FRIENDS) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bat_friends_team),
                        contentDescription = null,
                        tint = metricTint,
                        modifier = Modifier.size(width = 20.dp, height = 12.dp),
                    )
                } else {
                    Icon(metricIcon, contentDescription = null, tint = metricTint, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = metricValue,
                    style = MaterialTheme.typography.titleMedium,
                    color = MoonSilver,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
