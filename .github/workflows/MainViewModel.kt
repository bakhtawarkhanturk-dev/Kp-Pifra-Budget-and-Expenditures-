package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferencesRepository
import com.example.data.ConnectivityObserver
import com.example.data.PortalSettings
import com.example.data.PositionCheckResult
import com.example.data.PositionCodeRepository
import com.example.data.PositionCodeServiceMode
import com.example.domain.PensionCalculationState
import com.example.domain.PensionCalculator
import com.example.domain.PensionFormulaMode
import com.example.domain.PensionInput
import com.example.domain.PensionRuleConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GmailRegistrationUiState(
    val portalUrlInput: String = "",
    val savedPortalUrl: String = "",
    val urlError: String? = null,
    val statusBanner: String? = null,
)

data class PositionCodeUiState(
    val positionCodeInput: String = "",
    val serviceUrlInput: String = "",
    val savedServiceUrl: String = "",
    val selectedMode: PositionCodeServiceMode = PositionCodeServiceMode.WEB_PORTAL,
    val savedMode: PositionCodeServiceMode = PositionCodeServiceMode.WEB_PORTAL,
    val urlError: String? = null,
    val codeError: String? = null,
    val statusBanner: String? = null,
    val checkResult: PositionCheckResult = PositionCheckResult.Idle,
)

data class PensionUiState(
    val lastBasicPayInput: String = "",
    val serviceYearsInput: String = "",
    val serviceMonthsInput: String = "0",
    val retirementDateMillis: Long? = null,
    val retirementDateDisplay: String = "",
    val commutationPercentInput: String = "0",
    val formulaMode: PensionFormulaMode = PensionFormulaMode.PERCENT_PER_YEAR,
    val accrualRatePercentInput: String = "",
    val fractionNumeratorInput: String = "",
    val fractionDenominatorInput: String = "",
    val maxQualifyingYearsInput: String = "",
    val maxGrossPensionPercentInput: String = "",
    val maxCommutationPercentInput: String = "",
    val commutationFactorInput: String = "",
    val minimumMonthlyPensionInput: String = "",
    val roundSixMonthsUp: Boolean = true,
    val rulesSavedBanner: String? = null,
    val rulesError: String? = null,
    val calculationState: PensionCalculationState = PensionCalculationState.NeedsInput,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = AppPreferencesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)
    private val positionCodeRepo = PositionCodeRepository()

    val isOnline: StateFlow<Boolean> = connectivityObserver.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), connectivityObserver.isCurrentlyConnected())

    val portalSettings: StateFlow<PortalSettings> = prefsRepo.portalSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortalSettings())

    private val _gmailState = MutableStateFlow(GmailRegistrationUiState())
    val gmailState: StateFlow<GmailRegistrationUiState> = _gmailState.asStateFlow()

    private val _positionCodeState = MutableStateFlow(PositionCodeUiState())
    val positionCodeState: StateFlow<PositionCodeUiState> = _positionCodeState.asStateFlow()

    private val _pensionState = MutableStateFlow(PensionUiState())
    val pensionState: StateFlow<PensionUiState> = _pensionState.asStateFlow()

    private var gmailInitializedFromPrefs = false
    private var positionInitializedFromPrefs = false
    private var pensionRulesInitializedFromPrefs = false

    init {
        viewModelScope.launch {
            prefsRepo.portalSettingsFlow.collect { settings ->
                _gmailState.update { current ->
                    current.copy(
                        savedPortalUrl = settings.gmailRegistrationPortalUrl,
                        portalUrlInput = if (!gmailInitializedFromPrefs) {
                            gmailInitializedFromPrefs = true
                            settings.gmailRegistrationPortalUrl
                        } else {
                            current.portalUrlInput
                        },
                    )
                }
                _positionCodeState.update { current ->
                    current.copy(
                        savedServiceUrl = settings.positionCodeServiceUrl,
                        savedMode = settings.positionCodeMode,
                        serviceUrlInput = if (!positionInitializedFromPrefs) {
                            positionInitializedFromPrefs = true
                            settings.positionCodeServiceUrl
                        } else {
                            current.serviceUrlInput
                        },
                        selectedMode = if (!positionInitializedFromPrefs) {
                            settings.positionCodeMode
                        } else {
                            current.selectedMode
                        },
                    )
                }
            }
        }

        viewModelScope.launch {
            prefsRepo.pensionRuleConfigFlow.collect { rules ->
                if (!pensionRulesInitializedFromPrefs) {
                    pensionRulesInitializedFromPrefs = true
                    _pensionState.update { current ->
                        current.copy(
                            formulaMode = rules.formulaMode,
                            accrualRatePercentInput = rules.accrualRatePercentPerYear?.let(PensionCalculator::formatDecimal) ?: "",
                            fractionNumeratorInput = rules.fractionNumerator?.let(PensionCalculator::formatDecimal) ?: "",
                            fractionDenominatorInput = rules.fractionDenominator?.let(PensionCalculator::formatDecimal) ?: "",
                            maxQualifyingYearsInput = rules.maxQualifyingYears?.let(PensionCalculator::formatDecimal) ?: "",
                            maxGrossPensionPercentInput = rules.maxGrossPensionPercent?.let(PensionCalculator::formatDecimal) ?: "",
                            maxCommutationPercentInput = rules.maxCommutationPercent?.let(PensionCalculator::formatDecimal) ?: "",
                            commutationFactorInput = rules.commutationFactor?.let(PensionCalculator::formatDecimal) ?: "",
                            minimumMonthlyPensionInput = rules.minimumMonthlyPension?.let(PensionCalculator::formatDecimal) ?: "",
                            roundSixMonthsUp = rules.roundSixMonthsUp,
                        )
                    }
                    recalculatePension()
                }
            }
        }
    }

    // --- Gmail Registration Actions ---

    fun updateGmailPortalUrlInput(value: String) {
        _gmailState.update {
            it.copy(portalUrlInput = value, urlError = null, statusBanner = null)
        }
    }

    fun saveGmailPortalUrl() {
        val raw = _gmailState.value.portalUrlInput.trim()
        if (raw.isEmpty()) {
            viewModelScope.launch {
                prefsRepo.saveGmailRegistrationUrl("")
                _gmailState.update {
                    it.copy(
                        urlError = null,
                        statusBanner = "Official registration portal URL cleared.",
                    )
                }
            }
            return
        }
        if (!AppPreferencesRepository.isValidHttpUrl(raw)) {
            _gmailState.update {
                it.copy(urlError = "Enter a valid URL starting with https:// or http://")
            }
            return
        }
        viewModelScope.launch {
            prefsRepo.saveGmailRegistrationUrl(raw)
            _gmailState.update {
                it.copy(
                    portalUrlInput = raw,
                    urlError = null,
                    statusBanner = "Official registration portal link saved.",
                )
            }
        }
    }

    fun validateGmailPortalUrlForLaunch(): String? {
        val candidate = _gmailState.value.portalUrlInput.trim()
        if (candidate.isEmpty()) {
            _gmailState.update {
                it.copy(urlError = "Please enter the official PIFRA Gmail registration portal URL first.")
            }
            return null
        }
        if (!AppPreferencesRepository.isValidHttpUrl(candidate)) {
            _gmailState.update {
                it.copy(urlError = "Enter a valid URL starting with https:// or http://")
            }
            return null
        }
        if (candidate != _gmailState.value.savedPortalUrl) {
            viewModelScope.launch { prefsRepo.saveGmailRegistrationUrl(candidate) }
        }
        return candidate
    }

    // --- Position Code Check Actions ---

    fun updatePositionCodeInput(value: String) {
        _positionCodeState.update {
            it.copy(positionCodeInput = value, codeError = null)
        }
    }

    fun updatePositionServiceUrlInput(value: String) {
        _positionCodeState.update {
            it.copy(serviceUrlInput = value, urlError = null, statusBanner = null)
        }
    }

    fun updatePositionServiceMode(mode: PositionCodeServiceMode) {
        _positionCodeState.update {
            it.copy(selectedMode = mode, statusBanner = null, checkResult = PositionCheckResult.Idle)
        }
    }

    fun savePositionServiceConfig() {
        val url = _positionCodeState.value.serviceUrlInput.trim()
        val mode = _positionCodeState.value.selectedMode
        if (url.isEmpty()) {
            viewModelScope.launch {
                prefsRepo.savePositionCodeService("", mode)
                _positionCodeState.update {
                    it.copy(
                        urlError = null,
                        statusBanner = "Position code service configuration cleared.",
                    )
                }
            }
            return
        }
        if (!AppPreferencesRepository.isValidHttpUrl(url)) {
            _positionCodeState.update {
                it.copy(urlError = "Enter a valid official URL starting with https:// or http://")
            }
            return
        }
        viewModelScope.launch {
            prefsRepo.savePositionCodeService(url, mode)
            _positionCodeState.update {
                it.copy(
                    serviceUrlInput = url,
                    urlError = null,
                    statusBanner = "Verified service URL saved.",
                )
            }
        }
    }

    fun buildPositionWebPortalUrl(): String? {
        val state = _positionCodeState.value
        val code = state.positionCodeInput.trim()
        val url = state.serviceUrlInput.trim()
        if (code.isEmpty()) {
            _positionCodeState.update { it.copy(codeError = "Enter a position code to check.") }
            return null
        }
        if (url.isEmpty() || !AppPreferencesRepository.isValidHttpUrl(url)) {
            _positionCodeState.update {
                it.copy(
                    urlError = "Configure a valid verified official Position Code URL first.",
                    checkResult = PositionCheckResult.Error(
                        "No verified official Position Code service URL is configured. Enter an official URL above before running a lookup."
                    ),
                )
            }
            return null
        }
        if (url != state.savedServiceUrl || state.selectedMode != state.savedMode) {
            viewModelScope.launch { prefsRepo.savePositionCodeService(url, state.selectedMode) }
        }
        return positionCodeRepo.buildTargetUrl(url, code)
    }

    fun checkPositionCodeViaApi() {
        val state = _positionCodeState.value
        val code = state.positionCodeInput.trim()
        val url = state.serviceUrlInput.trim()
        if (code.isEmpty()) {
            _positionCodeState.update { it.copy(codeError = "Enter a position code to check.") }
            return
        }
        if (url.isEmpty() || !AppPreferencesRepository.isValidHttpUrl(url)) {
            _positionCodeState.update {
                it.copy(
                    urlError = "Configure a valid verified official API endpoint URL first.",
                    checkResult = PositionCheckResult.Error(
                        "No verified official API endpoint is configured. Enter an official API URL above."
                    ),
                )
            }
            return
        }
        if (!connectivityObserver.isCurrentlyConnected()) {
            _positionCodeState.update {
                it.copy(
                    checkResult = PositionCheckResult.Error(
                        "No internet connection detected. Connect to Wi-Fi or mobile data and try again.",
                        queriedUrl = positionCodeRepo.buildTargetUrl(url, code),
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            if (url != state.savedServiceUrl || state.selectedMode != state.savedMode) {
                prefsRepo.savePositionCodeService(url, state.selectedMode)
            }
            _positionCodeState.update { it.copy(checkResult = PositionCheckResult.Loading) }
            val result = positionCodeRepo.fetchFromVerifiedApi(url, code)
            _positionCodeState.update { it.copy(checkResult = result) }
        }
    }

    fun clearPositionResult() {
        _positionCodeState.update { it.copy(checkResult = PositionCheckResult.Idle) }
    }

    // --- Pension Calculator Actions ---

    fun updateLastBasicPay(value: String) {
        _pensionState.update { it.copy(lastBasicPayInput = sanitizeDecimalInput(value)) }
        recalculatePension()
    }

    fun updateServiceYears(value: String) {
        _pensionState.update { it.copy(serviceYearsInput = value.filter { ch -> ch.isDigit() }.take(2)) }
        recalculatePension()
    }

    fun updateServiceMonths(value: String) {
        _pensionState.update { it.copy(serviceMonthsInput = value.filter { ch -> ch.isDigit() }.take(2)) }
        recalculatePension()
    }

    fun updateRetirementDate(millis: Long?) {
        val formatted = if (millis != null) {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.format(Date(millis))
        } else {
            ""
        }
        _pensionState.update {
            it.copy(retirementDateMillis = millis, retirementDateDisplay = formatted)
        }
        recalculatePension()
    }

    fun updateCommutationPercent(value: String) {
        _pensionState.update { it.copy(commutationPercentInput = sanitizeDecimalInput(value)) }
        recalculatePension()
    }

    fun updateFormulaMode(mode: PensionFormulaMode) {
        _pensionState.update { it.copy(formulaMode = mode, rulesSavedBanner = null, rulesError = null) }
        recalculatePension()
    }

    fun updateAccrualRatePercent(value: String) {
        _pensionState.update {
            it.copy(accrualRatePercentInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateFractionNumerator(value: String) {
        _pensionState.update {
            it.copy(fractionNumeratorInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateFractionDenominator(value: String) {
        _pensionState.update {
            it.copy(fractionDenominatorInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateMaxQualifyingYears(value: String) {
        _pensionState.update {
            it.copy(maxQualifyingYearsInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateMaxGrossPensionPercent(value: String) {
        _pensionState.update {
            it.copy(maxGrossPensionPercentInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateMaxCommutationPercent(value: String) {
        _pensionState.update {
            it.copy(maxCommutationPercentInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateCommutationFactor(value: String) {
        _pensionState.update {
            it.copy(commutationFactorInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateMinimumMonthlyPension(value: String) {
        _pensionState.update {
            it.copy(minimumMonthlyPensionInput = sanitizeDecimalInput(value), rulesSavedBanner = null, rulesError = null)
        }
        recalculatePension()
    }

    fun updateRoundSixMonthsUp(enabled: Boolean) {
        _pensionState.update { it.copy(roundSixMonthsUp = enabled, rulesSavedBanner = null) }
        recalculatePension()
    }

    fun savePensionRules() {
        val config = buildRuleConfigFromState(_pensionState.value)
        if (!config.hasValidRateFormula()) {
            _pensionState.update {
                it.copy(
                    rulesError = "Enter a positive accrual rate % (or numerator and denominator) before saving.",
                    rulesSavedBanner = null,
                )
            }
            return
        }
        viewModelScope.launch {
            prefsRepo.savePensionRules(config)
            _pensionState.update {
                it.copy(
                    rulesError = null,
                    rulesSavedBanner = "Pension formula rules saved to device.",
                )
            }
            recalculatePension()
        }
    }

    fun clearPensionRules() {
        viewModelScope.launch {
            prefsRepo.clearPensionRules()
            _pensionState.update {
                it.copy(
                    accrualRatePercentInput = "",
                    fractionNumeratorInput = "",
                    fractionDenominatorInput = "",
                    maxQualifyingYearsInput = "",
                    maxGrossPensionPercentInput = "",
                    maxCommutationPercentInput = "",
                    commutationFactorInput = "",
                    minimumMonthlyPensionInput = "",
                    roundSixMonthsUp = true,
                    rulesSavedBanner = "Formula rules cleared.",
                    rulesError = null,
                )
            }
            recalculatePension()
        }
    }

    fun resetPensionInputs() {
        _pensionState.update {
            it.copy(
                lastBasicPayInput = "",
                serviceYearsInput = "",
                serviceMonthsInput = "0",
                retirementDateMillis = null,
                retirementDateDisplay = "",
                commutationPercentInput = "0",
                calculationState = PensionCalculationState.NeedsInput,
            )
        }
    }

    fun recalculatePension() {
        val state = _pensionState.value
        val pay = state.lastBasicPayInput.toDoubleOrNull()
        val years = state.serviceYearsInput.toIntOrNull()
        val months = state.serviceMonthsInput.ifBlank { "0" }.toIntOrNull()
        val commPct = state.commutationPercentInput.ifBlank { "0" }.toDoubleOrNull()

        if (pay == null && years == null) {
            _pensionState.update { it.copy(calculationState = PensionCalculationState.NeedsInput) }
            return
        }

        if (pay == null || years == null || months == null || commPct == null) {
            _pensionState.update {
                it.copy(
                    calculationState = PensionCalculationState.ValidationError(
                        "Complete Last Basic Pay, Qualifying Service Years, and Commutation % to compute."
                    )
                )
            }
            return
        }

        val input = PensionInput(
            lastBasicPay = pay,
            serviceYears = years,
            serviceMonths = months,
            retirementDateDisplay = state.retirementDateDisplay.ifBlank { "Not specified" },
            commutationPercent = commPct,
        )
        val rules = buildRuleConfigFromState(state)
        val result = PensionCalculator.calculate(input, rules)
        _pensionState.update { it.copy(calculationState = result) }
    }

    private fun buildRuleConfigFromState(state: PensionUiState): PensionRuleConfig {
        return PensionRuleConfig(
            formulaMode = state.formulaMode,
            accrualRatePercentPerYear = state.accrualRatePercentInput.toDoubleOrNull(),
            fractionNumerator = state.fractionNumeratorInput.toDoubleOrNull(),
            fractionDenominator = state.fractionDenominatorInput.toDoubleOrNull(),
            maxQualifyingYears = state.maxQualifyingYearsInput.toDoubleOrNull(),
            maxGrossPensionPercent = state.maxGrossPensionPercentInput.toDoubleOrNull(),
            maxCommutationPercent = state.maxCommutationPercentInput.toDoubleOrNull(),
            commutationFactor = state.commutationFactorInput.toDoubleOrNull(),
            minimumMonthlyPension = state.minimumMonthlyPensionInput.toDoubleOrNull(),
            roundSixMonthsUp = state.roundSixMonthsUp,
        )
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        return if (firstDot == -1) {
            filtered
        } else {
            val before = filtered.substring(0, firstDot + 1)
            val after = filtered.substring(firstDot + 1).replace(".", "")
            before + after
        }
    }
}
