package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RewardEntity
import com.example.domain.GamificationEngine
import com.example.ui.state.StudyUiState
import com.example.ui.theme.LocalStudyPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewardsScreen(
    state: StudyUiState,
    onOpenMysteryBox: () -> Unit,
    onClaimReward: (RewardEntity) -> Unit,
    onToggleEditMode: () -> Unit,
    onDeleteReward: (Long) -> Unit,
    onAddCustomReward: (emoji: String, title: String, cost: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val studyPalette = LocalStudyPalette.current
    val coins = state.stats.coins
    val availableBoxes = state.stats.availableChests

    val nextTarget = remember(state.rewards, coins) {
        state.rewards
            .filter { it.cost > coins }
            .minByOrNull { it.cost }
    }

    var selectedEmoji by remember { mutableStateOf("🎁") }
    var customTitle by remember { mutableStateOf("") }
    var customCostText by remember { mutableStateOf("") }

    val bottomClearance = if (state.activeStopwatch != null) 96.dp else 20.dp

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Coin Balance + Next Target Hero Card
            item(key = "coin_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = studyPalette.gold.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, studyPalette.gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text("🪙", fontSize = 40.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${GamificationEngine.toBengaliDigits(coins)} কয়েন",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    nextTarget != null -> "পরের টার্গেট: ${nextTarget.emoji} ${nextTarget.title} — আর ${GamificationEngine.toBengaliDigits(nextTarget.cost - coins)} কয়েন"
                                    state.rewards.isNotEmpty() -> "সব রিওয়ার্ড নেওয়ার মতো কয়েন আছে! 🎉"
                                    else -> "নিচে নিজের পছন্দের রিওয়ার্ড বানাও"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onToggleEditMode,
                            modifier = Modifier.testTag("toggle_reward_edit_button")
                        ) {
                            Icon(
                                imageVector = if (state.isRewardEditMode) Icons.Filled.Check else Icons.Filled.Edit,
                                contentDescription = if (state.isRewardEditMode) "এডিট শেষ" else "রিওয়ার্ড এডিট"
                            )
                        }
                    }
                }
            }

            // 2. Mystery Box Card
            item(key = "mystery_box_card") {
                val boxProgress = ((state.stats.xp % 60) / 60f).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (availableBoxes > 0) 1.5.dp else 1.dp,
                        color = if (availableBoxes > 0) studyPalette.gold else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("🎁", fontSize = 36.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "মিস্ট্রি বক্স",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (availableBoxes > 0) {
                                Text(
                                    text = "${GamificationEngine.toBengaliDigits(availableBoxes)}টা বক্স খোলার জন্য রেডি!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = studyPalette.gold
                                )
                            } else {
                                Text(
                                    text = "আর ${GamificationEngine.toBengaliDigits(state.stats.xpToNextChest)} ⭐ পয়েন্টে নতুন বক্স",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { boxProgress },
                                    color = studyPalette.gold,
                                    trackColor = studyPalette.gold.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                            }
                        }
                        if (availableBoxes > 0) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = onOpenMysteryBox,
                                colors = ButtonDefaults.buttonColors(containerColor = studyPalette.gold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_chest_button")
                            ) {
                                Text("খোলো!", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Reward Shop Grid (2-column pairs)
            if (state.rewards.isNotEmpty()) {
                item(key = "shop_header") {
                    Text(
                        text = "🛍️ রিওয়ার্ড দোকান",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                val rows = state.rewards.chunked(2)
                items(
                    count = rows.size,
                    key = { idx -> "reward_row_${rows[idx].first().id}" }
                ) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEachIndexed { colIdx, reward ->
                            val globalIdx = rowIdx * 2 + colIdx
                            RewardShopCard(
                                reward = reward,
                                coins = coins,
                                accentColor = studyPalette.subjectColor(globalIdx),
                                isEditMode = state.isRewardEditMode,
                                onClaim = { onClaimReward(reward) },
                                onDelete = { onDeleteReward(reward.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 4. Custom Reward Creator
            item(key = "custom_reward_creator") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "✨ নিজের রিওয়ার্ড বানাও",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GamificationEngine.rewardEmojiOptions.forEach { emoji ->
                                val selected = emoji == selectedEmoji
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) studyPalette.gold.copy(alpha = 0.2f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) studyPalette.gold else MaterialTheme.colorScheme.outline,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedEmoji = emoji }
                                ) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                placeholder = { Text("যেমন: ১ ঘণ্টা ঘুরতে যাওয়া") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_reward_name_input")
                            )
                            OutlinedTextField(
                                value = customCostText,
                                onValueChange = { value ->
                                    customCostText = value.filter { it.isDigit() }
                                },
                                placeholder = { Text("কয়েন") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .width(96.dp)
                                    .testTag("custom_reward_cost_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        val parsedCost = customCostText.toIntOrNull() ?: 0
                        val canAdd = customTitle.isNotBlank() && parsedCost > 0
                        Button(
                            onClick = {
                                if (canAdd) {
                                    onAddCustomReward(selectedEmoji, customTitle, parsedCost)
                                    customTitle = ""
                                    customCostText = ""
                                }
                            },
                            enabled = canAdd,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_custom_reward_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিওয়ার্ড যোগ করো")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardShopCard(
    reward: RewardEntity,
    coins: Int,
    accentColor: Color,
    isEditMode: Boolean,
    onClaim: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyPalette = LocalStudyPalette.current
    val affordable = coins >= reward.cost
    val progress = (coins.toFloat() / reward.cost.coerceAtLeast(1)).coerceIn(0f, 1f)

    val pulseTransition = rememberInfiniteTransition(label = "claim_pulse_${reward.id}")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (affordable) 1.04f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (affordable) 1.5.dp else 1.dp,
            color = if (affordable) accentColor else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (affordable) 3.dp else 0.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (affordable) 0.14f else 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            if (isEditMode) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "রিওয়ার্ড মুছুন",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reward.emoji,
                    fontSize = 40.sp,
                    modifier = Modifier.alpha(if (affordable) 1f else 0.65f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(40.dp)
                )
                Text(
                    text = "🪙 ${GamificationEngine.toBengaliDigits(reward.cost)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = studyPalette.gold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = accentColor,
                    trackColor = accentColor.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (affordable) {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .scale(pulseScale)
                            .testTag("claim_reward_${reward.id}")
                    ) {
                        Text(
                            text = "🎉 নাও!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "🔒 আর ${GamificationEngine.toBengaliDigits(reward.cost - coins)} কয়েন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                if (reward.claimCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✅ ${GamificationEngine.toBengaliDigits(reward.claimCount)} বার নিয়েছ",
                        style = MaterialTheme.typography.labelSmall,
                        color = studyPalette.emerald
                    )
                }
            }
        }
    }
}
