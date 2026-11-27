package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.PensionCalculationState
import com.example.domain.PensionCalculationSummary
import com.example.domain.PensionCalculator
import com.example.domain.PensionFormulaMode
import com.example.ui.PensionUiState
import com.example.ui.components.InstitutionalFooter
import com.example.ui.components.PifraSubScreenTopBar
import com.example.ui.theme.GovErrorContainer
import com.example.ui.theme.GovGoldAccent
import com.example.ui.theme.GovGoldContainer
import com.example.ui.theme.GovNavyPrimary
import com.example.ui.theme.GovOnGoldContainer
import com.example.ui.theme.GovSuccess
import com.example.ui.theme.GovSuccessContainer
import com.example.ui.theme.GovWarning
import com.example.ui.theme.GovWarningContainer
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PensionCalculatorScreen(
    uiState: PensionUiState,
    onLastBasicPayChange: (String) -> Unit,
    onServiceYearsChange: (String) -> Unit,
    onServiceMonthsChange: (String) -> Unit,
    onRetirementDateChange: (Long?) -> Unit,
    onCommutationPercentChange: (String) -> Unit,
    onFormulaModeChange: (PensionFormulaMode) -> Unit,
    onAccrualRatePercentChange: (String) -> Unit,
    onFractionNumeratorChange: (String) -> Unit,
    onFractionDenominatorChange: (String) -> Unit,
    onMaxQualifyingYearsChange: (String) -> Unit,
    onMaxGrossPensionPercentChange: (String) -> Unit,
    onMaxCommutationPercentChange: (String) -> Unit,
    onCommutationFactorChange: (String) -> Unit,
    onMinimumMonthlyPensionChange: (String) -> Unit,
    onRoundSixMonthsUpChange: (Boolean) -> Unit,
    onSaveRules: () -> Unit,
    onClearRules: () -> Unit,
    onResetInputs: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var rulesExpanded by remember(uiState.calculationState) {
        mutableStateOf(
            uiState.calculationState is PensionCalculationState.NeedsRuleConfiguration ||
                (uiState.accrualRatePercentInput.isBlank() &&
                    uiState.fractionNumeratorInput.isBlank())
        )
    }
    var copiedBanner by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.retirementDateMillis,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRetirementDateChange(datePickerState.selectedDateMillis)
                        showDatePicker = false
                    },
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    fun copySummary(summary: PensionCalculationSummary) {
        val text = buildString {
            appendLine("KPK PIFRA Pension Calculation Summary")
            appendLine("-----------------------------------")
            appendLine("Last Basic Pay: PKR ${PensionCalculator.formatCurrency(summary.lastBasicPay)}")
            appendLine("Total Qualifying Service: ${summary.rawServiceYears} yrs ${summary.rawServiceMonths} mos (Effective: ${PensionCalculator.formatDecimal(summary.effectiveServiceYears)} yrs)")
            appendLine("Date of Retirement: ${summary.retirementDateDisplay}")
            appendLine("Commutation Percentage: ${PensionCalculator.formatPercent(summary.appliedCommutationPercent)}%")
            appendLine("Gross Pension: PKR ${PensionCalculator.formatCurrency(summary.grossPension)} / month")
            appendLine("Commuted Pension: PKR ${PensionCalculator.formatCurrency(summary.commutedMonthlyPension)} / month")
            appendLine("Net Monthly Pension: PKR ${PensionCalculator.formatCurrency(summary.netMonthlyPension)} / month")
            if (summary.lumpSumCommutation != null) {
                appendLine("Lump-Sum Commutation Value: PKR ${PensionCalculator.formatCurrency(summary.lumpSumCommutation)}")
            }
            appendLine("Formula Applied: ${summary.formulaExplanation}")
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KPK Pension Summary", text))
        copiedBanner = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PifraSubScreenTopBar(
                title = "Pension Calculator",
                subtitle = "Configurable KPK Pension Rules",
                onBackClick = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = {
                            copiedBanner = false
                            onResetInputs()
                        },
                        modifier = Modifier.testTag("pension_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset inputs",
                            tint = Color.White,
                        )
                    }
                },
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
            // Employee Service Input Card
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
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Employee & Service Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedTextField(
                            value = uiState.lastBasicPayInput,
                            onValueChange = {
                                copiedBanner = false
                                onLastBasicPayChange(it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_last_basic_pay"),
                            label = { Text("Last Basic Pay (PKR)") },
                            placeholder = { Text("e.g., 95000") },
                            prefix = { Text("PKR ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next,
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                        )

                        Text(
                            text = "Total Qualifying Service",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = uiState.serviceYearsInput,
                                onValueChange = {
                                    copiedBanner = false
                                    onServiceYearsChange(it)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_service_years"),
                                label = { Text("Years") },
                                placeholder = { Text("e.g., 25") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                            )
                            OutlinedTextField(
                                value = uiState.serviceMonthsInput,
                                onValueChange = {
                                    copiedBanner = false
                                    onServiceMonthsChange(it)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_service_months"),
                                label = { Text("Months (0–11)") },
                                placeholder = { Text("0") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                            )
                        }

                        // Date of Retirement Picker Field
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true },
                        ) {
                            OutlinedTextField(
                                value = uiState.retirementDateDisplay.ifBlank { "Tap to select Date of Retirement" },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_retirement_date"),
                                label = { Text("Date of Retirement") },
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = "Select Date of Retirement",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                },
                            )
                        }

                        OutlinedTextField(
                            value = uiState.commutationPercentInput,
                            onValueChange = {
                                copiedBanner = false
                                onCommutationPercentChange(it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_commutation_percent"),
                            label = { Text("Commutation Percentage (%)") },
                            placeholder = { Text("e.g., 35") },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                        )
                    }
                }
            }

            // Pension Calculation Summary Card
            item {
                PensionSummaryCard(
                    state = uiState.calculationState,
                    copiedBanner = copiedBanner,
                    onOpenRuleConfig = { rulesExpanded = true },
                    onCopySummary = { summary -> copySummary(summary) },
                )
            }

            // Configurable KPK Pension Rule Formula Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .testTag("pension_rules_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { rulesExpanded = !rulesExpanded },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column {
                                    Text(
                                        text = "Configurable KPK Pension Rules",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Set formula rates per applicable Finance Dept. rules",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { rulesExpanded = !rulesExpanded },
                                modifier = Modifier.testTag("toggle_rules_button"),
                            ) {
                                Icon(
                                    imageVector = if (rulesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (rulesExpanded) "Collapse rules" else "Expand rules",
                                )
                            }
                        }

                        AnimatedVisibility(visible = rulesExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GovGoldContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = null,
                                            tint = GovOnGoldContainer,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "No official rates or commutation factors are pre-assumed. Enter the exact accrual rate, service cap, and commutation factor from your applicable KPK Government pension rules.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GovOnGoldContainer,
                                        )
                                    }
                                }

                                Text(
                                    text = "Formula Mode",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChip(
                                        selected = uiState.formulaMode == PensionFormulaMode.PERCENT_PER_YEAR,
                                        onClick = { onFormulaModeChange(PensionFormulaMode.PERCENT_PER_YEAR) },
                                        label = { Text("Rate % / Year") },
                                        modifier = Modifier.testTag("rule_mode_percent_chip"),
                                    )
                                    FilterChip(
                                        selected = uiState.formulaMode == PensionFormulaMode.FRACTION_PER_YEAR,
                                        onClick = { onFormulaModeChange(PensionFormulaMode.FRACTION_PER_YEAR) },
                                        label = { Text("Fraction (N / D)") },
                                        modifier = Modifier.testTag("rule_mode_fraction_chip"),
                                    )
                                }

                                if (uiState.formulaMode == PensionFormulaMode.PERCENT_PER_YEAR) {
                                    OutlinedTextField(
                                        value = uiState.accrualRatePercentInput,
                                        onValueChange = onAccrualRatePercentChange,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("rule_accrual_rate_input"),
                                        label = { Text("Accrual Rate per Qualifying Year (%) *") },
                                        placeholder = { Text("Enter rate % from applicable rules") },
                                        suffix = { Text("% / yr") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                        ),
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.fractionNumeratorInput,
                                            onValueChange = onFractionNumeratorChange,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("rule_fraction_numerator_input"),
                                            label = { Text("Numerator *") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                            ),
                                        )
                                        OutlinedTextField(
                                            value = uiState.fractionDenominatorInput,
                                            onValueChange = onFractionDenominatorChange,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("rule_fraction_denominator_input"),
                                            label = { Text("Denominator *") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                            ),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = uiState.maxQualifyingYearsInput,
                                        onValueChange = onMaxQualifyingYearsChange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rule_max_years_input"),
                                        label = { Text("Service Cap (Yrs)") },
                                        placeholder = { Text("Optional") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    )
                                    OutlinedTextField(
                                        value = uiState.maxGrossPensionPercentInput,
                                        onValueChange = onMaxGrossPensionPercentChange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rule_max_gross_percent_input"),
                                        label = { Text("Max Gross (%)") },
                                        placeholder = { Text("Optional") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = uiState.maxCommutationPercentInput,
                                        onValueChange = onMaxCommutationPercentChange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rule_max_commutation_input"),
                                        label = { Text("Max Commut. (%)") },
                                        placeholder = { Text("Optional") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    )
                                    OutlinedTextField(
                                        value = uiState.commutationFactorInput,
                                        onValueChange = onCommutationFactorChange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rule_commutation_factor_input"),
                                        label = { Text("Age Factor (Lump)") },
                                        placeholder = { Text("Optional") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    )
                                }

                                OutlinedTextField(
                                    value = uiState.minimumMonthlyPensionInput,
                                    onValueChange = onMinimumMonthlyPensionChange,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("rule_min_pension_input"),
                                    label = { Text("Minimum Monthly Pension Floor (PKR, Optional)") },
                                    placeholder = { Text("Optional") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Round 6+ Months Up by 1 Year",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Text(
                                            text = "Disable to use exact fractional years (months / 12).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = uiState.roundSixMonthsUp,
                                        onCheckedChange = onRoundSixMonthsUpChange,
                                        modifier = Modifier.testTag("rule_round_months_switch"),
                                    )
                                }

                                if (uiState.rulesError != null) {
                                    Text(
                                        text = uiState.rulesError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }

                                if (uiState.rulesSavedBanner != null) {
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
                                                text = uiState.rulesSavedBanner,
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
                                        onClick = onClearRules,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("clear_rules_button"),
                                    ) {
                                        Text("Clear Rules")
                                    }
                                    Button(
                                        onClick = onSaveRules,
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .testTag("save_rules_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Save,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Save Formula Rules")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun PensionSummaryCard(
    state: PensionCalculationState,
    copiedBanner: Boolean,
    onOpenRuleConfig: () -> Unit,
    onCopySummary: (PensionCalculationSummary) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .testTag("pension_summary_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.5.dp,
            color = when (state) {
                is PensionCalculationState.Computed -> GovNavyPrimary
                is PensionCalculationState.ValidationError -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outline
            },
        ),
    ) {
        when (state) {
            PensionCalculationState.NeedsInput -> {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Pension Calculation Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Enter Last Basic Pay, Total Qualifying Service, Date of Retirement, and Commutation Percentage above, and ensure your applicable KPK pension rules are configured below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            PensionCalculationState.NeedsRuleConfiguration -> {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = GovWarning,
                        )
                        Text(
                            text = "Formula Rules Required",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GovWarning,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GovWarningContainer,
                    ) {
                        Text(
                            text = "Enter the applicable KPK Government accrual rate (or fraction) in the Configurable KPK Pension Rules card below to compute Gross Pension, Commuted Pension, and Net Monthly Pension.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5D3700),
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    OutlinedButton(onClick = onOpenRuleConfig) {
                        Text("Configure Pension Rules")
                    }
                }
            }

            is PensionCalculationState.ValidationError -> {
                Surface(color = GovErrorContainer) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Check Input Values",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }

            is PensionCalculationState.Computed -> {
                val summary = state.summary
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pension Calculation Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { onCopySummary(summary) },
                            modifier = Modifier.testTag("copy_pension_summary_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy pension summary",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    if (copiedBanner) {
                        Text(
                            text = "Summary copied to clipboard.",
                            style = MaterialTheme.typography.labelSmall,
                            color = GovSuccess,
                        )
                    }

                    // Highlighted Net Monthly Pension Hero Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "NET MONTHLY PENSION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "PKR ${PensionCalculator.formatCurrency(summary.netMonthlyPension)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("summary_net_pension"),
                            )
                        }
                    }

                    SummaryRow(
                        label = "Gross Pension (Monthly)",
                        value = "PKR ${PensionCalculator.formatCurrency(summary.grossPension)}",
                        valueTag = "summary_gross_pension",
                    )
                    SummaryRow(
                        label = "Commuted Pension (${PensionCalculator.formatPercent(summary.appliedCommutationPercent)}% Monthly)",
                        value = "PKR ${PensionCalculator.formatCurrency(summary.commutedMonthlyPension)}",
                        valueTag = "summary_commuted_pension",
                    )
                    if (summary.lumpSumCommutation != null) {
                        SummaryRow(
                            label = "Lump-Sum Commutation Value",
                            value = "PKR ${PensionCalculator.formatCurrency(summary.lumpSumCommutation)}",
                            valueTag = "summary_lump_sum",
                            highlightColor = GovGoldAccent,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    SummaryRow(
                        label = "Last Basic Pay",
                        value = "PKR ${PensionCalculator.formatCurrency(summary.lastBasicPay)}",
                    )
                    SummaryRow(
                        label = "Qualifying Service",
                        value = "${summary.rawServiceYears} yrs ${summary.rawServiceMonths} mos (Eff: ${PensionCalculator.formatDecimal(summary.effectiveServiceYears)} yrs)",
                    )
                    SummaryRow(
                        label = "Date of Retirement",
                        value = summary.retirementDateDisplay,
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Applied Formula",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = summary.formulaExplanation,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (summary.capAppliedNote != null) {
                                Text(
                                    text = summary.capAppliedNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GovWarning,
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
private fun SummaryRow(
    label: String,
    value: String,
    valueTag: String? = null,
    highlightColor: Color? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
            ),
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface,
            modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
        )
    }
}
