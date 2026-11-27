package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.GmailRegistrationUiState
import com.example.ui.components.InstitutionalFooter
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.components.PifraSubScreenTopBar
import com.example.ui.theme.GovSuccess
import com.example.ui.theme.GovSuccessContainer
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun GmailRegistrationScreen(
    uiState: GmailRegistrationUiState,
    isOnline: Boolean,
    onPortalUrlChange: (String) -> Unit,
    onSavePortalUrl: () -> Unit,
    onOpenOfficialPortal: (String) -> Unit,
    onValidateAndGetPortalUrl: () -> String?,
    onNavigateBack: () -> Unit,
) {
    val steps = listOf(
        "Prepare Service Credentials" to
            "Keep your PIFRA Personnel Number, DDO Code, CNIC, Date of Birth, and active Gmail address ready.",
        "Use Only Verified Official Links" to
            "Enter the official PIFRA employee email registration portal URL issued by your department, Accountant General (AG) Office, or PIFRA.",
        "Complete Registration on the Official Portal" to
            "Open the portal link below in the built-in browser and submit your official request directly on the government website.",
        "Confirm Activation in Your Gmail Inbox" to
            "Check your Gmail Inbox and Spam folder for official PIFRA salary slip / email confirmation notices.",
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PifraSubScreenTopBar(
                title = "Gmail Registration",
                subtitle = "PIFRA Employee Email Guidance",
                onBackClick = onNavigateBack,
            )
        },
        bottomBar = { InstitutionalFooter() },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!isOnline) {
                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        OfflineNoticeBanner(
                            message = "You are offline. You can read instructions and save your official portal URL now, then connect to the internet to open it."
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Official Portal Verification Notice",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "This app does not submit or register Gmail accounts locally and never simulates registration status. Registration must be completed directly on the official PIFRA registration portal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MarkEmailRead,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Employee Email Registration Steps",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        steps.forEachIndexed { index, (title, detail) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Official Registration Portal Link",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Paste the verified official PIFRA Gmail registration portal URL (HTTPS) to save it and open it securely inside the app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedTextField(
                            value = uiState.portalUrlInput,
                            onValueChange = onPortalUrlChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gmail_portal_url_input"),
                            label = { Text("Official Registration Portal URL") },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            isError = uiState.urlError != null,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            trailingIcon = {
                                if (uiState.portalUrlInput.isNotEmpty()) {
                                    IconButton(onClick = { onPortalUrlChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Clear URL",
                                        )
                                    }
                                }
                            },
                            supportingText = {
                                if (uiState.urlError != null) {
                                    Text(
                                        text = uiState.urlError,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
                        )

                        if (uiState.statusBanner != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GovSuccessContainer,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = GovSuccess,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = uiState.statusBanner,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GovSuccess,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onSavePortalUrl,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_gmail_portal_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Save Link")
                            }

                            Button(
                                onClick = {
                                    val validUrl = onValidateAndGetPortalUrl()
                                    if (validUrl != null) {
                                        onOpenOfficialPortal(validUrl)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("open_gmail_portal_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Open Official Portal")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
