package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.PositionCheckResult
import com.example.data.PositionCodeServiceMode
import com.example.ui.PositionCodeUiState
import com.example.ui.components.InstitutionalFooter
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.components.PifraSubScreenTopBar
import com.example.ui.theme.GovErrorContainer
import com.example.ui.theme.GovSuccess
import com.example.ui.theme.GovSuccessContainer
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PositionCodeCheckScreen(
    uiState: PositionCodeUiState,
    isOnline: Boolean,
    onPositionCodeChange: (String) -> Unit,
    onServiceUrlChange: (String) -> Unit,
    onServiceModeChange: (PositionCodeServiceMode) -> Unit,
    onSaveServiceConfig: () -> Unit,
    onBuildWebPortalUrl: () -> String?,
    onOpenInWebView: (String) -> Unit,
    onCheckViaApi: () -> Unit,
    onClearResult: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun executeLookup() {
        when (uiState.selectedMode) {
            PositionCodeServiceMode.WEB_PORTAL -> {
                val targetUrl = onBuildWebPortalUrl()
                if (targetUrl != null) {
                    copyToClipboard("Position Code", uiState.positionCodeInput.trim())
                    onOpenInWebView(targetUrl)
                }
            }
            PositionCodeServiceMode.API_ENDPOINT -> {
                onCheckViaApi()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PifraSubScreenTopBar(
                title = "Position Code Check",
                subtitle = "Verified Official Service Lookup",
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
                        OfflineNoticeBanner()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Enter Employee Position Code",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedTextField(
                            value = uiState.positionCodeInput,
                            onValueChange = onPositionCodeChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("position_code_input"),
                            label = { Text("Position Code") },
                            placeholder = { Text("e.g., PE123456") },
                            singleLine = true,
                            isError = uiState.codeError != null,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Search,
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { executeLookup() },
                            ),
                            trailingIcon = {
                                if (uiState.positionCodeInput.isNotEmpty()) {
                                    IconButton(onClick = { onPositionCodeChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Clear position code",
                                        )
                                    }
                                }
                            },
                            supportingText = {
                                if (uiState.codeError != null) {
                                    Text(
                                        text = uiState.codeError,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
                        )

                        Button(
                            onClick = { executeLookup() },
                            enabled = uiState.checkResult !is PositionCheckResult.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("check_position_code_button"),
                        ) {
                            if (uiState.checkResult is PositionCheckResult.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Checking Official Service...")
                            } else {
                                Icon(
                                    imageVector = if (uiState.selectedMode == PositionCodeServiceMode.WEB_PORTAL) {
                                        Icons.Filled.Language
                                    } else {
                                        Icons.Filled.Search
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    if (uiState.selectedMode == PositionCodeServiceMode.WEB_PORTAL) {
                                        "Check on Official Web Portal"
                                    } else {
                                        "Verify via Official API"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Live Result / Error Card (Never fake results!)
            when (val result = uiState.checkResult) {
                is PositionCheckResult.Success -> {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .testTag("position_code_success_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, GovSuccess.copy(alpha = 0.5f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = GovSuccess,
                                        )
                                        Text(
                                            text = "Live Server Response (HTTP ${result.httpStatusCode})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GovSuccess,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            copyToClipboard("Position Code Response", result.responseBody)
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy response",
                                        )
                                    }
                                }

                                Text(
                                    text = "Position Code: ${result.positionCode}  •  Checked: ${result.checkedAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = result.queriedUrl,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                HorizontalDivider()
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = result.responseBody,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                    )
                                }
                                OutlinedButton(
                                    onClick = onClearResult,
                                    modifier = Modifier.align(Alignment.End),
                                ) {
                                    Text("Clear Response")
                                }
                            }
                        }
                    }
                }
                is PositionCheckResult.Error -> {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .testTag("position_code_error_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = GovErrorContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = "Lookup Could Not Complete",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                                Text(
                                    text = result.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                if (!result.queriedUrl.isNullOrBlank()) {
                                    Text(
                                        text = result.queriedUrl,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }

            // Official Service Configuration Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Official Service URL / API Configuration",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Text(
                            text = "No mock data or unverified endpoints are bundled. Configure the official verified URL or REST endpoint issued for KPK PIFRA position verification. Include {code} in the URL to substitute the entered position code automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = uiState.selectedMode == PositionCodeServiceMode.WEB_PORTAL,
                                onClick = { onServiceModeChange(PositionCodeServiceMode.WEB_PORTAL) },
                                label = { Text("Official Web Portal") },
                                modifier = Modifier.testTag("mode_web_portal_chip"),
                            )
                            FilterChip(
                                selected = uiState.selectedMode == PositionCodeServiceMode.API_ENDPOINT,
                                onClick = { onServiceModeChange(PositionCodeServiceMode.API_ENDPOINT) },
                                label = { Text("Official API Endpoint") },
                                modifier = Modifier.testTag("mode_api_endpoint_chip"),
                            )
                        }

                        OutlinedTextField(
                            value = uiState.serviceUrlInput,
                            onValueChange = onServiceUrlChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("position_service_url_input"),
                            label = {
                                Text(
                                    if (uiState.selectedMode == PositionCodeServiceMode.WEB_PORTAL) {
                                        "Verified Portal URL (optional {code})"
                                    } else {
                                        "Verified API Endpoint URL (use {code})"
                                    }
                                )
                            },
                            placeholder = { Text("https://.../position?code={code}") },
                            singleLine = true,
                            isError = uiState.urlError != null,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            trailingIcon = {
                                if (uiState.serviceUrlInput.isNotEmpty()) {
                                    IconButton(onClick = { onServiceUrlChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Clear service URL",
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

                        OutlinedButton(
                            onClick = onSaveServiceConfig,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_position_service_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Save Service Configuration")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
