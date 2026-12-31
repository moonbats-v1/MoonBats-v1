package com.example.ui

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityLogEntry
import com.example.data.ActivityType
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.StormViolet
import com.example.ui.theme.VoidMidnight

@Composable
fun NotificationsScreen(
    entries: List<ActivityLogEntry>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val questEntries = remember(entries) {
        entries.filter { it.type == ActivityType.QUEST_ACHIEVED }.sortedByDescending { it.timestampMillis }
    }
    val skinEntries = remember(entries) {
        entries.filter { it.type == ActivityType.SKIN_UNLOCKED }.sortedByDescending { it.timestampMillis }
    }
    val gameEntries = remember(entries) {
        entries.filter { it.type == ActivityType.FLIGHT_PLAYED }.sortedByDescending { it.timestampMillis }
    }

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            // Atmospheric Header Banner matching Ranks / Trophies
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
            ) {
                MistyCaveBackground(modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(VoidMidnight.copy(alpha = 0.2f), VoidMidnight.copy(alpha = 0.94f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "NOTIFICATIONS",
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                    )
                    Text(
                        text = "All quests achieved, unlocked skins & games from the beginning",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonMuted,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("notifications_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "header_quests") {
                    ActivityGroupHeader(
                        title = ActivityType.QUEST_ACHIEVED.groupTitle,
                        count = questEntries.size,
                        icon = Icons.Rounded.EmojiEvents,
                        accent = RelicGold,
                    )
                }
                if (questEntries.isEmpty()) {
                    item(key = "empty_quests") {
                        EmptyActivityGroupCard("No quests achieved yet.")
                    }
                } else {
                    items(questEntries, key = { "q_${it.id}" }) { entry ->
                        ActivityHistoryCard(
                            entry = entry,
                            icon = Icons.Rounded.EmojiEvents,
                            accent = RelicGold,
                        )
                    }
                }

                item(key = "spacer_skins") { Spacer(modifier = Modifier.height(6.dp)) }

                item(key = "header_skins") {
                    ActivityGroupHeader(
                        title = ActivityType.SKIN_UNLOCKED.groupTitle,
                        count = skinEntries.size,
                        iconRes = R.drawable.ic_notif_bat_skin,
                        accent = Color(0xFFBA55FF),
                    )
                }
                if (skinEntries.isEmpty()) {
                    item(key = "empty_skins") {
                        EmptyActivityGroupCard("No bat skins unlocked yet.")
                    }
                } else {
                    items(skinEntries, key = { "s_${it.id}" }) { entry ->
                        ActivityHistoryCard(
                            entry = entry,
                            iconRes = R.drawable.ic_notif_bat_skin,
                            accent = Color(0xFFBA55FF),
                        )
                    }
                }

                item(key = "spacer_games") { Spacer(modifier = Modifier.height(6.dp)) }

                item(key = "header_games") {
                    ActivityGroupHeader(
                        title = ActivityType.FLIGHT_PLAYED.groupTitle,
                        count = gameEntries.size,
                        iconRes = R.drawable.ic_notif_game,
                        accent = StormViolet,
                    )
                }
                if (gameEntries.isEmpty()) {
                    item(key = "empty_games") {
                        EmptyActivityGroupCard("No games played yet.")
                    }
                } else {
                    items(gameEntries, key = { "g_${it.id}" }) { entry ->
                        ActivityHistoryCard(
                            entry = entry,
                            iconRes = R.drawable.ic_notif_game,
                            accent = StormViolet,
                        )
                    }
                }

                item(key = "bottom_space") { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .testTag("notifications_close_button"),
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
private fun ActivityGroupHeader(
    title: String,
    count: Int,
    accent: Color,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    iconRes != null -> Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = title.uppercase(),
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                letterSpacing = 1.2.sp,
                color = accent,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(CavernElevated)
                .border(0.8.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = "$count",
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MoonSilver,
            )
        }
    }
}

@Composable
private fun ActivityHistoryCard(
    entry: ActivityLogEntry,
    accent: Color,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CavernIndigo,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CavernOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    iconRes != null -> Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp),
                    )
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MoonSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.detail.isNotBlank()) {
                    Text(
                        text = entry.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 1.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MoonMuted.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = entry.formattedDateTime(),
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.4.sp,
                        color = MoonSilver.copy(alpha = 0.78f),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyActivityGroupCard(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CavernSlate.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, CavernOutline.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MoonMuted,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}
