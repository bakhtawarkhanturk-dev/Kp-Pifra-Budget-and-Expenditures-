package com.example

import com.example.data.PositionCodeRepository
import com.example.domain.PensionCalculationState
import com.example.domain.PensionCalculator
import com.example.domain.PensionFormulaMode
import com.example.domain.PensionInput
import com.example.domain.PensionRuleConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `pension calculator requires configured rule rates before computing`() {
        val state = PensionCalculator.calculate(
            input = PensionInput(
                lastBasicPay = 100000.0,
                serviceYears = 25,
                serviceMonths = 0,
                retirementDateDisplay = "01 Jan 2027",
                commutationPercent = 35.0,
            ),
            rules = PensionRuleConfig(),
        )
        assertTrue(state is PensionCalculationState.NeedsRuleConfiguration)
    }

    @Test
    fun `pension calculator computes gross commuted net and lump sum accurately with configured percent rules`() {
        val rules = PensionRuleConfig(
            formulaMode = PensionFormulaMode.PERCENT_PER_YEAR,
            accrualRatePercentPerYear = 2.0,
            maxQualifyingYears = 30.0,
            maxGrossPensionPercent = 70.0,
            maxCommutationPercent = 35.0,
            commutationFactor = 10.0,
            roundSixMonthsUp = true,
        )
        val input = PensionInput(
            lastBasicPay = 100000.0,
            serviceYears = 24,
            serviceMonths = 7, // rounds up to 25
            retirementDateDisplay = "31 Dec 2026",
            commutationPercent = 35.0,
        )
        val result = PensionCalculator.calculate(input, rules)
        assertTrue(result is PensionCalculationState.Computed)
        val summary = (result as PensionCalculationState.Computed).summary
        assertEquals(25.0, summary.effectiveServiceYears, 0.001)
        assertEquals(50000.0, summary.grossPension, 0.01)
        assertEquals(17500.0, summary.commutedMonthlyPension, 0.01)
        assertEquals(32500.0, summary.netMonthlyPension, 0.01)
        assertEquals(2100000.0, summary.lumpSumCommutation ?: 0.0, 0.01)
    }

    @Test
    fun `position code repository substitutes code placeholder cleanly`() {
        val repo = PositionCodeRepository()
        val url = repo.buildTargetUrl("https://portal.example.gov.pk/check?code={code}", "PE 102")
        assertEquals("https://portal.example.gov.pk/check?code=PE+102", url)
    }
}
