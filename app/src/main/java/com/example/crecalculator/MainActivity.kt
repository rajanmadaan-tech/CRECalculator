
package com.example.crecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CRECalculatorApp()
        }
    }
}

@Composable
fun CRECalculatorApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            MainScreen()
        }
    }
}

@Composable
fun MainScreen() {
    val tabs = listOf("ROI", "Rental", "Rent → BSP", "Loan/EMI")
    var selected by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("CRE Calculator", fontSize = 20.sp) },
            navigationIcon = {
                Icon(Icons.Default.Calculate, contentDescription = "calc", modifier = Modifier.padding(8.dp))
            }
        )

        TabRow(selectedTabIndex = selected) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selected == index, onClick = { selected = index }) {
                    Text(text = title, modifier = Modifier.padding(16.dp))
                }
            }
        }

        when (selected) {
            0 -> ROICalculator()
            1 -> RentalCalculator()
            2 -> ReverseCalculator()
            3 -> LoanCalculator()
        }
    }
}

@Composable
fun NumberInput(label: String, state: MutableState<String>, hint: String = "", keyboardType: KeyboardType = KeyboardType.Number) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = state.value,
        onValueChange = { value ->
            state.value = value.replace(",", "")
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        placeholder = { Text(hint) },
        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = keyboardType),
    )
}

fun parseDoubleOrZero(s: String): Double {
    return s.replace(",", "").takeIf { it.isNotBlank() }?.toDoubleOrNull() ?: 0.0
}

@Composable
fun ROICalculator() {
    val purchasePrice = remember { mutableStateOf("") }
    val otherInvestment = remember { mutableStateOf("") }
    val monthlyRent = remember { mutableStateOf("") }
    val annualExpenses = remember { mutableStateOf("") }
    val appreciationPercent = remember { mutableStateOf("") }
    val holdingYears = remember { mutableStateOf("5") }
    val loanPrincipal = remember { mutableStateOf("") }
    val loanInterest = remember { mutableStateOf("") }
    val loanYears = remember { mutableStateOf("") }

    var results by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("ROI Calculator", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))

        NumberInput("BSP / Purchase Price (₹)", purchasePrice)
        NumberInput("Other Investment (stamp, fit-out) (₹)", otherInvestment)
        NumberInput("Monthly Rent (₹)", monthlyRent)
        NumberInput("Annual Expenses (₹)", annualExpenses)
        NumberInput("Expected Annual Appreciation (%)", appreciationPercent, hint = "e.g., 3")
        NumberInput("Holding Period (years)", holdingYears, keyboardType = KeyboardType.Number)
        NumberInput("Loan Principal (₹) (optional)", loanPrincipal)
        NumberInput("Loan Interest (%) (annual) (optional)", loanInterest)
        NumberInput("Loan Tenure (years) (optional)", loanYears, keyboardType = KeyboardType.Number)

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = {
            val bsp = parseDoubleOrZero(purchasePrice.value)
            val other = parseDoubleOrZero(otherInvestment.value)
            val monthly = parseDoubleOrZero(monthlyRent.value)
            val expenses = parseDoubleOrZero(annualExpenses.value)
            val appPct = parseDoubleOrZero(appreciationPercent.value) / 100.0
            val years = parseDoubleOrZero(holdingYears.value)
            val loanP = parseDoubleOrZero(loanPrincipal.value)
            val loanR = parseDoubleOrZero(loanInterest.value) / 100.0
            val loanT = parseDoubleOrZero(loanYears.value)

            val annualRent = monthly * 12.0
            val downPayment = if (loanP > 0 && bsp > 0) (bsp - loanP) else 0.0
            val totalOutlay = bsp + other
            val totalExpenses = expenses * years

            val futureBsp = bsp * (1 + appPct).pow(years)
            val capitalGain = futureBsp - bsp

            val (totalEmiPaid, totalInterestPaid) = if (loanP > 0 && loanR > 0 && loanT > 0) {
                val monthlyRate = loanR / 12.0
                val n = loanT * 12.0
                val emi = if (monthlyRate == 0.0) loanP / n else loanP * monthlyRate * (1 + monthlyRate).pow(n) / ((1 + monthlyRate).pow(n) - 1)
                val totalPaid = emi * n
                val interestPaid = totalPaid - loanP
                Pair(totalPaid, interestPaid)
            } else {
                Pair(0.0, 0.0)
            }

            val netRentalIncomeTotal = (annualRent - expenses) * years
            val totalProfit = netRentalIncomeTotal + capitalGain - totalInterestPaid
            val annualizedRoiPct = if (totalOutlay > 0 && years > 0) (totalProfit / totalOutlay) / years * 100.0 else 0.0
            val annualCashFlow = (annualRent - expenses) - (if (totalEmiPaid > 0) totalEmiPaid / loanT.coerceAtLeast(1.0) else 0.0)
            val cashOnCashPct = if (downPayment > 0) (annualCashFlow / downPayment) * 100.0 else 0.0

            val sb = StringBuilder()
            sb.appendLine("Results:")
            sb.appendLine("Annual Rent (₹): ${format(annualRent)}")
            sb.appendLine("Future BSP after ${years.toInt()} years (₹): ${format(futureBsp)}")
            sb.appendLine("Capital Gain (₹): ${format(capitalGain)}")
            sb.appendLine("Total Net Rental (₹): ${format(netRentalIncomeTotal)}")
            sb.appendLine("Total Interest Paid (₹): ${format(totalInterestPaid)}")
            sb.appendLine("Total Profit (₹): ${format(totalProfit)}")
            sb.appendLine("Annualized ROI (%): ${format(annualizedRoiPct)}")
            if (downPayment > 0) {
                sb.appendLine("Cash-on-cash yield (%): ${format(cashOnCashPct)}")
            }
            results = sb.toString()
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate ROI")
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (results.isNotBlank()) {
            Text(results, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun RentalCalculator() {
    val bsp = remember { mutableStateOf("") }
    val monthlyRent = remember { mutableStateOf("") }
    val vacancyPct = remember { mutableStateOf("0") }
    val maintenanceAnnual = remember { mutableStateOf("0") }
    val calcPeriodYears = remember { mutableStateOf("1") }
    val results = remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Rental Calculator", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))

        NumberInput("BSP / Market Price (₹)", bsp)
        NumberInput("Monthly Rent (₹)", monthlyRent)
        NumberInput("Vacancy (%)", vacancyPct)
        NumberInput("Annual Maintenance / Taxes (₹)", maintenanceAnnual)
        NumberInput("Period (years) for total return", calcPeriodYears, keyboardType = KeyboardType.Number)

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val p = parseDoubleOrZero(bsp.value)
            val m = parseDoubleOrZero(monthlyRent.value)
            val vPct = parseDoubleOrZero(vacancyPct.value) / 100.0
            val maintenance = parseDoubleOrZero(maintenanceAnnual.value)
            val yrs = parseDoubleOrZero(calcPeriodYears.value)

            val annualGross = m * 12.0
            val effectiveAnnual = annualGross * (1.0 - vPct) - maintenance
            val annualYieldPct = if (p > 0) (effectiveAnnual / p) * 100 else 0.0
            val totalReturn = effectiveAnnual * yrs

            val sb = StringBuilder()
            sb.appendLine("Annual Gross Rent (₹): ${format(annualGross)}")
            sb.appendLine("Effective Annual Rent after vacancy & maintenance (₹): ${format(effectiveAnnual)}")
            sb.appendLine("Annual Yield (%): ${format(annualYieldPct)}")
            sb.appendLine("Total Rental Return over ${yrs.toInt()} years (₹): ${format(totalReturn)}")
            results.value = sb.toString()
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate Rental")
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (results.value.isNotBlank()) Text(results.value)
    }
}

@Composable
fun ReverseCalculator() {
    val monthlyRent = remember { mutableStateOf("") }
    val yieldPct = remember { mutableStateOf("8") }
    val vacancyPct = remember { mutableStateOf("0") }
    val maintenanceAnnual = remember { mutableStateOf("0") }
    val results = remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Reverse: Rental → BSP", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))

        NumberInput("Monthly Rent (₹)", monthlyRent)
        NumberInput("Expected Yield / Cap Rate (%)", yieldPct)
        NumberInput("Vacancy (%)", vacancyPct)
        NumberInput("Annual Maintenance / Taxes (₹)", maintenanceAnnual)

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val m = parseDoubleOrZero(monthlyRent.value)
            val y = parseDoubleOrZero(yieldPct.value) / 100.0
            val v = parseDoubleOrZero(vacancyPct.value) / 100.0
            val maintenance = parseDoubleOrZero(maintenanceAnnual.value)

            val annualGross = m * 12.0
            val effectiveAnnual = annualGross * (1.0 - v) - maintenance
            val bsp = if (y > 0) effectiveAnnual / y else 0.0

            val sb = StringBuilder()
            sb.appendLine("Annual Gross Rent (₹): ${format(annualGross)}")
            sb.appendLine("Effective Annual Rent after vacancy & maintenance (₹): ${format(effectiveAnnual)}")
            sb.appendLine("Calculated BSP (₹) at ${yieldPct.value}% yield: ${format(bsp)}")
            results.value = sb.toString()
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate BSP from Rent")
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (results.value.isNotBlank()) Text(results.value)
    }
}

@Composable
fun LoanCalculator() {
    val principal = remember { mutableStateOf("") }
    val annualRate = remember { mutableStateOf("") }
    val tenureYears = remember { mutableStateOf("") }
    val results = remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Loan / EMI Calculator", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))

        NumberInput("Loan Principal (₹)", principal)
        NumberInput("Annual Interest Rate (%)", annualRate)
        NumberInput("Tenure (years)", tenureYears, keyboardType = KeyboardType.Number)

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val p = parseDoubleOrZero(principal.value)
            val r = parseDoubleOrZero(annualRate.value) / 100.0
            val years = parseDoubleOrZero(tenureYears.value)
            val n = years * 12.0

            val monthlyRate = r / 12.0
            val emi = if (monthlyRate == 0.0) {
                if (n > 0) p / n else 0.0
            } else {
                p * monthlyRate * (1 + monthlyRate).pow(n) / ((1 + monthlyRate).pow(n) - 1)
            }
            val totalPaid = emi * n
            val totalInterest = totalPaid - p

            val sb = StringBuilder()
            sb.appendLine("EMI (₹): ${format(emi)}")
            sb.appendLine("Total Payment (₹): ${format(totalPaid)}")
            sb.appendLine("Total Interest (₹): ${format(totalInterest)}")
            results.value = sb.toString()
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate EMI")
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (results.value.isNotBlank()) Text(results.value)
    }
}

fun format(d: Double): String {
    return if (d == 0.0) "0" else "%,.2f".format(d)
}
