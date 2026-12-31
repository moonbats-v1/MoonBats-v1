package com.example.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BloodChallenge
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight

@Composable
fun ArenaScreen(
    profile: UserProfile,
    currentUserId: String,
    openChallengesState: UiState<List<BloodChallenge>>,
    myChallengesState: UiState<List<BloodChallenge>>,
    onPostChallenge: (targetScore: Long, wagerBlood: Long) -> Unit,
    onAcceptChallenge: (BloodChallenge) -> Unit,
    onDeleteChallenge: (String) -> Unit,
    onClaimChallengeReward: (String) -> Unit = {},
    actionInFlight: Boolean = false,
    onSwitchToGoogle: (() -> Unit)? = null,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showComposer by remember { mutableStateOf(false) }
    var wagerSlider by remember { mutableFloatStateOf(25f) }

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Dragon Banner Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                ) {
                    StormDragonBanner(modifier = Modifier.fillMaxSize())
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
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        Text(
                            text = appStrings().arenaTitle,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = 1.5.sp,
                            color = MoonSilver,
                        )
                        Text(
                            "Beat a rival's score to win their virtual Blood stakes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoonMuted,
                        )
                    }
                }
            }

            // Create Challenge Button / Composer Card
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    if (onSwitchToGoogle != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CavernElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StormViolet.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Online Blood Duels",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MoonSilver,
                                )
                                Text(
                                    text = "You are playing as a local guest. Sign in with Google to post duels and challenge other players.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonMuted,
                                )
                                Button(
                                    onClick = onSwitchToGoogle,
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("arena_guest_sign_in_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StormViolet,
                                        contentColor = VoidMidnight,
                                    ),
                                ) {
                                    Text("Sign in with Google", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else if (!showComposer) {
                        Button(
                            onClick = { showComposer = true },
                            enabled = profile.highScore > 0L && profile.totalBlood >= 5L && !actionInFlight,
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_challenge_composer_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    profile.highScore <= 0L -> "Fly once to post a Challenge"
                                    profile.totalBlood < 5L -> "Need 5 Blood to post a Challenge"
                                    else -> "Post Challenge (${profile.highScore} pts)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CavernElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BloodCrimson.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("NEW BLOOD DUEL", style = MaterialTheme.typography.titleMedium, color = MoonSilver)
                                Text(
                                    "Rivals must beat your best score of ${profile.highScore} pts.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonMuted,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Virtual Blood Stake", style = MaterialTheme.typography.labelLarge, color = MoonMuted)
                                    Text(
                                        "${wagerSlider.toInt()} Blood",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BloodBright,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Slider(
                                    value = wagerSlider,
                                    onValueChange = { wagerSlider = it },
                                    valueRange = 5f..150f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = BloodBright,
                                        activeTrackColor = BloodCrimson,
                                    ),
                                )
                                val requestedWager = wagerSlider.toLong()
                                val canAffordPost = profile.totalBlood >= requestedWager
                                Text(
                                    text = if (canAffordPost) {
                                        "Stake is locked in escrow; winner claims 2x pot."
                                    } else {
                                        "Not enough Blood (${profile.totalBlood} available)."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canAffordPost) MoonMuted else BloodBright,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { showComposer = false },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Text("Cancel", color = MoonMuted)
                                    }
                                    Button(
                                        onClick = {
                                            onPostChallenge(profile.highScore, requestedWager)
                                            showComposer = false
                                        },
                                        enabled = canAffordPost && !actionInFlight,
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_post_challenge_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                                    ) {
                                        Text("Post Duel")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Open Challenges Section
            if (onSwitchToGoogle == null) {
                item {
                    Text(
                        text = "OPEN CHALLENGES",
                        style = MaterialTheme.typography.labelLarge,
                        color = MoonMuted,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                    )
                }

                when (openChallengesState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = StormVioletLight)
                        }
                    }
                    is UiState.Error -> item {
                        Text(
                            openChallengesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BloodBright,
                            modifier = Modifier.padding(horizontal = 18.dp),
                        )
                    }
                    is UiState.Success -> {
                        val list = openChallengesState.data
                        if (list.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CavernIndigo,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                                ) {
                                    Text(
                                        "No open duels right now. Post your high score above to dare other bats!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MoonMuted,
                                        modifier = Modifier.padding(16.dp),
                                    )
                                }
                            }
                        } else {
                            items(list, key = { it.id.ifBlank { "${it.creatorId}_${it.creatorScore}" } }) { ch ->
                                val isMine = ch.creatorId == currentUserId
                                val canAffordAccept = profile.totalBlood >= ch.wagerBlood
                                ChallengeCard(
                                    challenge = ch,
                                    currentUserId = currentUserId,
                                    isMine = isMine,
                                    canAfford = canAffordAccept,
                                    actionInFlight = actionInFlight,
                                    onAccept = { onAcceptChallenge(ch) },
                                    onCancel = { onDeleteChallenge(ch.id) },
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Active & Completed / My Duels History
            if (myChallengesState is UiState.Success) {
                val activeDuels = myChallengesState.data.filter { it.isAccepted }
                if (activeDuels.isNotEmpty()) {
                    item {
                        Text(
                            text = "IN PROGRESS",
                            style = MaterialTheme.typography.labelLarge,
                            color = StormViolet,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                        )
                    }
                    items(activeDuels, key = { "active_${it.id}" }) { ch ->
                        val isOpponent = ch.opponentId == currentUserId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CavernIndigo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .border(1.dp, StormViolet.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${ch.creatorName} (${ch.creatorScore}) vs ${ch.opponentName.ifBlank { "Rival" }}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MoonSilver,
                                    )
                                    Text(
                                        if (isOpponent) {
                                            "Stake locked • Finish your run!"
                                        } else {
                                            "Accepted • Waiting for rival score"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StormViolet,
                                    )
                                }
                                if (isOpponent) {
                                    Button(
                                        onClick = { onAcceptChallenge(ch) },
                                        enabled = !actionInFlight,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text("Play")
                                    }
                                }
                            }
                        }
                    }
                }

                val history = myChallengesState.data.filter { it.isCompleted }
                if (history.isNotEmpty()) {
                    item {
                        Text(
                            text = "MY DUEL HISTORY",
                            style = MaterialTheme.typography.labelLarge,
                            color = MoonMuted,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                        )
                    }
                    items(history, key = { "hist_${it.id}" }) { ch ->
                        val won = ch.winnerId == currentUserId
                        val canClaim = won && !ch.winnerClaimed
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CavernIndigo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .border(
                                    1.dp,
                                    if (won) ShieldEmerald.copy(alpha = 0.5f) else CavernOutline.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp),
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${ch.creatorName} (${ch.creatorScore}) vs ${ch.opponentName} (${ch.opponentScore})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MoonSilver,
                                    )
                                    Text(
                                        when {
                                            canClaim -> "Victory • +${ch.wagerBlood * 2L} Blood pot ready"
                                            won -> "Victory • +${ch.wagerBlood * 2L} Blood claimed"
                                            else -> "Defeated"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (won) ShieldEmerald else MoonMuted,
                                    )
                                }
                                if (canClaim) {
                                    Button(
                                        onClick = { onClaimChallengeReward(ch.id) },
                                        enabled = !actionInFlight,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ShieldEmerald,
                                            contentColor = VoidMidnight,
                                        ),
                                        modifier = Modifier.height(48.dp).testTag("claim_duel_${ch.id}"),
                                    ) {
                                        Text("Claim", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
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
                .testTag("arena_close_button"),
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
private fun ChallengeCard(
    challenge: BloodChallenge,
    currentUserId: String,
    isMine: Boolean,
    canAfford: Boolean,
    actionInFlight: Boolean,
    onAccept: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CavernIndigo,
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isMine) StormViolet.copy(alpha = 0.6f) else BloodCrimson.copy(alpha = 0.5f),
                RoundedCornerShape(18.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMine) "Your Open Challenge" else challenge.creatorName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MoonSilver,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Beat ${challenge.creatorScore} pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = RelicGold,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(Icons.Rounded.WaterDrop, null, tint = BloodBright, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("${challenge.wagerBlood}", style = MaterialTheme.typography.labelLarge, color = BloodBright)
                }
            }
            if (isMine && challenge.creatorId == currentUserId) {
                IconButton(
                    onClick = onCancel,
                    enabled = !actionInFlight,
                    modifier = Modifier.testTag("cancel_challenge_${challenge.id}"),
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Cancel challenge", tint = MoonMuted)
                }
            } else {
                Button(
                    onClick = onAccept,
                    enabled = canAfford && !actionInFlight,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                    modifier = Modifier.height(48.dp).testTag("accept_challenge_${challenge.id}"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (canAfford) "Duel" else "Low Blood")
                }
            }
        }
    }
}
