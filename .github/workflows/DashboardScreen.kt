package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.InstitutionalDashboardHeader
import com.example.ui.components.InstitutionalFooter
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.theme.GovGoldAccent
import com.example.ui.theme.GovNavyPrimary
import com.example.ui.theme.GovRoyalBlue
import com.example.ui.theme.GovSuccess

private data class DashboardServiceItem(
    val testTag: String,
    val title: String,
    val description: String,
    val badge: String,
    val icon: ImageVector,
    val accentColor: Color,
    val actionLabel: String,
    val onClick: () -> Unit,
)

@Composable
fun DashboardScreen(
    isOnline: Boolean,
    onOpenMonthlyBudget: () -> Unit,
    onOpenGmailRegistration: () -> Unit,
    onOpenPositionCodeCheck: () -> Unit,
    onOpenPensionCalculator: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val services = listOf(
        DashboardServiceItem(
            testTag = "card_monthly_budget",
            title = stringResource(R.string.card_monthly_budget_title),
            description = stringResource(R.string.card_monthly_budget_desc),
            badge = stringResource(R.string.card_monthly_budget_badge),
            icon = Icons.Filled.AccountBalanceWallet,
            accentColor = GovRoyalBlue,
            actionLabel = "Open Portal",
            onClick = onOpenMonthlyBudget,
        ),
        DashboardServiceItem(
            testTag = "card_gmail_registration",
            title = stringResource(R.string.card_gmail_reg_title),
            description = stringResource(R.string.card_gmail_reg_desc),
            badge = stringResource(R.string.card_gmail_reg_badge),
            icon = Icons.Filled.MarkEmailRead,
            accentColor = GovNavyPrimary,
            actionLabel = "View Guide",
            onClick = onOpenGmailRegistration,
        ),
        DashboardServiceItem(
            testTag = "card_position_code",
            title = stringResource(R.string.card_position_code_title),
            description = stringResource(R.string.card_position_code_desc),
            badge = stringResource(R.string.card_position_code_badge),
            icon = Icons.Filled.Badge,
            accentColor = GovSuccess,
            actionLabel = "Check Code",
            onClick = onOpenPositionCodeCheck,
        ),
        DashboardServiceItem(
            testTag = "card_pension_calculator",
            title = stringResource(R.string.card_pension_calc_title),
            description = stringResource(R.string.card_pension_calc_desc),
            badge = stringResource(R.string.card_pension_calc_badge),
            icon = Icons.Filled.Calculate,
            accentColor = GovGoldAccent,
            actionLabel = "Calculate",
            onClick = onOpenPensionCalculator,
        ),
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { InstitutionalFooter() },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            InstitutionalDashboardHeader(isOnline = isOnline)

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val useTwoColumns = maxWidth >= 600.dp

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (!isOnline) {
                        item {
                            Box(modifier = Modifier.widthIn(max = 760.dp)) {
                                OfflineNoticeBanner(
                                    message = "Internet is offline. Web portals and live lookups require an active connection; Pension Calculator remains available offline."
                                )
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.dashboard_section_services),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(R.string.dashboard_section_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (useTwoColumns) {
                        val rows = services.chunked(2)
                        items(rows.size) { rowIndex ->
                            val pair = rows[rowIndex]
                            androidx.compose.animation.AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn() + slideInVertically { it / 6 },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 760.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    pair.forEach { item ->
                                        ServiceDashboardCard(
                                            item = item,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        items(services.size) { index ->
                            androidx.compose.animation.AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn() + slideInVertically { it / 5 },
                            ) {
                                ServiceDashboardCard(
                                    item = services[index],
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 600.dp),
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ServiceDashboardCard(
    item: DashboardServiceItem,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(item.testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = item.onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(item.accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.accentColor,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = item.accentColor.copy(alpha = 0.10f),
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = item.accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.size(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
