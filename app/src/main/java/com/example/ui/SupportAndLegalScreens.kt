package com.example.ui

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletDark
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight

enum class LegalDocType {
    TERMS,
    PRIVACY,
}

/**
 * Compact Contact Us pill with overlapping circular envelope badge in Moonbats' exact colors.
 */
@Composable
fun ContactUsIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag("settings_contact_us_button"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .padding(end = 18.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(topStart = 13.dp, bottomStart = 13.dp))
                    .background(StormVioletDark)
                    .padding(start = 12.dp, end = 24.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "CONTACT US",
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    letterSpacing = 0.6.sp,
                    color = MoonSilver,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MoonSilver),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = "Contact Us",
                    tint = StormVioletDark,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * In-app Contact Us page with two fields (user email & problem description) and direct
 * in-game submission so the player never leaves the app and no support email address is shown.
 */
@Composable
fun ContactUsScreen(
    defaultEmail: String = "",
    onSubmitReport: suspend (email: String, description: String, attachmentBase64: String?) -> Result<Unit> = { _, _, _ ->
        Result.failure(IllegalStateException("Sign in with Google to submit a support report."))
    },
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    val scope = rememberCoroutineScope()
    var senderEmail by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var problemDescription by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        MistyCaveBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONTACT US",
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                    )
                    Text(
                        text = "Tell us what happened and our team will look into it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonMuted,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("contact_close_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VoidMidnight.copy(alpha = 0.72f))
                            .border(1.dp, MoonSilver.copy(alpha = 0.36f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Contact Us",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Form Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CavernIndigo.copy(alpha = 0.94f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Rectangle 1: User's Email
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "YOUR EMAIL",
                            style = MaterialTheme.typography.labelLarge,
                            color = StormVioletLight,
                        )
                        OutlinedTextField(
                            value = senderEmail,
                            onValueChange = {
                                senderEmail = it
                                if (isError) statusMessage = null
                            },
                            placeholder = {
                                Text("you@example.com", color = MoonMuted.copy(alpha = 0.7f))
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = StormVioletLight,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CavernSlate,
                                unfocusedContainerColor = CavernSlate,
                                focusedBorderColor = StormViolet,
                                unfocusedBorderColor = CavernOutline,
                                focusedTextColor = MoonSilver,
                                unfocusedTextColor = MoonSilver,
                                cursorColor = StormVioletLight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_email_input"),
                        )
                    }

                    // Rectangle 2: Problem Description
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "DESCRIBE YOUR PROBLEM",
                            style = MaterialTheme.typography.labelLarge,
                            color = StormVioletLight,
                        )
                        OutlinedTextField(
                            value = problemDescription,
                            onValueChange = {
                                problemDescription = it
                                if (isError) statusMessage = null
                            },
                            placeholder = {
                                Text(
                                    "Share details about the bug, account issue, or suggestion...",
                                    color = MoonMuted.copy(alpha = 0.7f),
                                )
                            },
                            minLines = 5,
                            maxLines = 9,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CavernSlate,
                                unfocusedContainerColor = CavernSlate,
                                focusedBorderColor = StormViolet,
                                unfocusedBorderColor = CavernOutline,
                                focusedTextColor = MoonSilver,
                                unfocusedTextColor = MoonSilver,
                                cursorColor = StormVioletLight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp)
                                .testTag("contact_description_input"),
                        )
                    }

                    if (statusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isError) {
                                BloodBright.copy(alpha = 0.16f)
                            } else {
                                StormViolet.copy(alpha = 0.16f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isError) BloodBright.copy(alpha = 0.45f) else StormViolet.copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp),
                                ),
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonSilver,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Send Button (direct in-game submission)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSending) StormVioletDark.copy(alpha = 0.6f) else StormVioletDark)
                            .clickable(enabled = !isSending) {
                                val trimmedEmail = senderEmail.trim()
                                val trimmedDesc = problemDescription.trim()
                                when {
                                    trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                                        isError = true
                                        statusMessage = "Please enter a valid email address."
                                    }
                                    trimmedDesc.length < 5 -> {
                                        isError = true
                                        statusMessage = "Please describe your problem before sending."
                                    }
                                    else -> {
                                        isSending = true
                                        isError = false
                                        statusMessage = null
                                        scope.launch {
                                            val result = onSubmitReport(trimmedEmail, trimmedDesc, null)
                                            isSending = false
                                            result
                                                .onSuccess {
                                                    isError = false
                                                    statusMessage = "Report sent! Our team received your message directly."
                                                    problemDescription = ""
                                                }
                                                .onFailure { err ->
                                                    isError = true
                                                    statusMessage = err.message ?: "Could not send your report right now. Please try again."
                                                }
                                        }
                                    }
                                }
                            }
                            .testTag("contact_send_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSending) StormViolet.copy(alpha = 0.65f) else StormViolet),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    tint = VoidMidnight,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = if (isSending) "SENDING..." else "SEND MESSAGE",
                                    fontFamily = ArcadeDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.4.sp,
                                    color = VoidMidnight,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Reusable row of compact Terms of Service & Privacy Policy links for Sign-In and Settings.
 */
@Composable
fun LegalLinksRow(
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Terms of Service",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
            ),
            color = StormVioletLight,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenTerms)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag("legal_terms_button"),
        )
        Text(
            text = "•",
            style = MaterialTheme.typography.labelSmall,
            color = MoonMuted,
        )
        Text(
            text = "Privacy Policy",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
            ),
            color = StormVioletLight,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenPrivacy)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag("legal_privacy_button"),
        )
    }
}

/**
 * Scrollable Terms of Service / Privacy Policy modal matching Moonbats' theme.
 */
@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit,
) {
    val isTerms = docType == LegalDocType.TERMS
    val title = if (isTerms) "TERMS OF SERVICE" else "PRIVACY POLICY"

    val sections = if (isTerms) {
        listOf(
            "1. Acceptance of Terms" to
                "By downloading, opening, or playing MoonBats, you agree to these Terms of Service. If you do not agree, please discontinue use of the app.",
            "2. Fair Play & Accounts" to
                "You may play as a Guest with device-local progress or sign in with Google to sync your profile, leaderboards, and Arena duels. Exploiting bugs, spoofing scores, or harassing other players may result in leaderboard removal.",
            "3. Virtual Items & Progress" to
                "Coins, Blood, Bat Friends, boosts, and skins are virtual in-game items with no monetary value and cannot be exchanged for real currency. Weekly leaderboards reset automatically each week.",
            "4. Intellectual Property" to
                "All artwork, characters, audio, and code in MoonBats are owned by MoonBats. © 2026 MoonBats . All rights reserved.",
            "5. Changes & Support" to
                "We may update the game and these terms from time to time. For help or questions, use the in-app Contact Us page in Settings.",
        )
    } else {
        listOf(
            "1. Information We Collect" to
                "When you play as a Guest, game progress stays on your device. When you sign in with Google, we store your game profile ID, display name, avatar preset, scores, skins, and weekly leaderboard statistics in Firebase Firestore.",
            "2. How We Use Information" to
                "Your data powers cloud saving, global and weekly leaderboards, daily quests, and Arena challenges. We do not sell your personal information.",
            "3. Attachments & Photos" to
                "When you attach a screenshot in Contact Us, Android's Photo Picker shares only the photo you select with the email app you choose. MoonBats never scans your photo library.",
            "4. Guest & Local Storage" to
                "Preferences, audio levels, recent notifications, and Guest progress are stored locally on your device and can be cleared by removing app data or uninstalling the app.",
            "5. Contact & Requests" to
                "If you have privacy questions or would like to request deletion of your synced game data, reach out through the Contact Us page in Settings.",
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CavernIndigo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .widthIn(max = 460.dp)
                .border(1.2.dp, StormViolet.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag(if (isTerms) "terms_dialog" else "privacy_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    fontFamily = ArcadeDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    letterSpacing = 1.5.sp,
                    color = MoonSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    sections.forEach { (heading, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = StormVioletLight,
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = MoonSilver.copy(alpha = 0.92f),
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StormViolet,
                        contentColor = VoidMidnight,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "CLOSE",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}
