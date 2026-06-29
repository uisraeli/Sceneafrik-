package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppScreen
import com.example.ui.LoanViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.pow

data class CalculatorScheduleItem(
    val installmentNumber: Int,
    val dueDate: Date,
    val principalPayment: Double,
    val interestPayment: Double,
    val totalPayment: Double,
    val remainingBalance: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorView(viewModel: LoanViewModel) {
    val context = LocalContext.current
    val appSettings by viewModel.settings.collectAsState()
    val currency = appSettings.currency

    // Inputs state
    var principalStr by remember { mutableStateOf("") }
    var interestRateStr by remember { mutableStateOf("") }
    var termLengthStr by remember { mutableStateOf("12") }
    var interestType by remember { mutableStateOf("Percentage") } // "Percentage" or "Flat"
    var calculationMethod by remember { mutableStateOf("Flat") } // "Flat" (Simple) or "Reducing" (Amortized)
    var termFrequency by remember { mutableStateOf("Monthly") } // "Daily", "Weekly", "Monthly", "Bi-Weekly"
    var startDate by remember { mutableStateOf(Date()) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Parse numeric inputs safely
    val principal = principalStr.toDoubleOrNull() ?: 0.0
    val interestRate = interestRateStr.toDoubleOrNull() ?: 0.0
    val termLength = termLengthStr.toIntOrNull() ?: 1

    // Calculation results
    var totalInterest by remember { mutableStateOf(0.0) }
    var totalRepayment by remember { mutableStateOf(0.0) }
    var installmentAmount by remember { mutableStateOf(0.0) }
    val schedule = remember { mutableStateListOf<CalculatorScheduleItem>() }

    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Recalculate logic
    LaunchedEffect(principal, interestRate, termLength, interestType, calculationMethod, termFrequency, startDate) {
        if (principal <= 0.0 || termLength <= 0) {
            totalInterest = 0.0
            totalRepayment = 0.0
            installmentAmount = 0.0
            schedule.clear()
            return@LaunchedEffect
        }

        schedule.clear()
        val calendar = Calendar.getInstance()

        if (calculationMethod == "Flat") {
            // Flat Interest (Simple calculation)
            val interestVal = if (interestType == "Percentage") {
                principal * (interestRate / 100.0)
            } else {
                interestRate // Treat as flat cash amount
            }
            val totalRepayVal = principal + interestVal
            val instPayVal = totalRepayVal / termLength

            totalInterest = interestVal
            totalRepayment = totalRepayVal
            installmentAmount = instPayVal

            val principalPerInst = principal / termLength
            val interestPerInst = interestVal / termLength

            var currentBalance = totalRepayVal
            for (i in 1..termLength) {
                calendar.time = startDate
                when (termFrequency) {
                    "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, i)
                    "Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i)
                    "Bi-Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i * 2)
                    "Monthly" -> calendar.add(Calendar.MONTH, i)
                }
                currentBalance -= instPayVal

                schedule.add(
                    CalculatorScheduleItem(
                        installmentNumber = i,
                        dueDate = calendar.time,
                        principalPayment = principalPerInst,
                        interestPayment = interestPerInst,
                        totalPayment = instPayVal,
                        remainingBalance = if (currentBalance < 0.01) 0.0 else currentBalance
                    )
                )
            }
        } else {
            // Reducing Balance (Amortized calculation)
            // If interest is specified as flat amount, we convert it to percentage rate per period for amortized formula
            val ratePerPeriod = if (interestType == "Flat") {
                if (principal > 0) (interestRate / principal) else 0.0
            } else {
                interestRate / 100.0
            }

            if (ratePerPeriod <= 0.0) {
                val instPayVal = principal / termLength
                totalInterest = 0.0
                totalRepayment = principal
                installmentAmount = instPayVal

                var currentBalance = principal
                for (i in 1..termLength) {
                    calendar.time = startDate
                    when (termFrequency) {
                        "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, i)
                        "Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i)
                        "Bi-Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i * 2)
                        "Monthly" -> calendar.add(Calendar.MONTH, i)
                    }
                    currentBalance -= instPayVal

                    schedule.add(
                        CalculatorScheduleItem(
                            installmentNumber = i,
                            dueDate = calendar.time,
                            principalPayment = instPayVal,
                            interestPayment = 0.0,
                            totalPayment = instPayVal,
                            remainingBalance = if (currentBalance < 0.01) 0.0 else currentBalance
                        )
                    )
                }
            } else {
                // Amortization (EMI formula)
                // E = P * r * (1+r)^N / ((1+r)^N - 1)
                val rateFactor = (1.0 + ratePerPeriod).pow(termLength)
                val instPayVal = principal * ratePerPeriod * rateFactor / (rateFactor - 1.0)

                var remainingPrincipal = principal
                var accumulatedInterest = 0.0

                for (i in 1..termLength) {
                    calendar.time = startDate
                    when (termFrequency) {
                        "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, i)
                        "Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i)
                        "Bi-Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, i * 2)
                        "Monthly" -> calendar.add(Calendar.MONTH, i)
                    }

                    val interestPortion = remainingPrincipal * ratePerPeriod
                    val principalPortion = instPayVal - interestPortion
                    remainingPrincipal -= principalPortion
                    accumulatedInterest += interestPortion

                    schedule.add(
                        CalculatorScheduleItem(
                            installmentNumber = i,
                            dueDate = calendar.time,
                            principalPayment = principalPortion,
                            interestPayment = interestPortion,
                            totalPayment = instPayVal,
                            remainingBalance = if (remainingPrincipal < 0.01) 0.0 else remainingPrincipal
                        )
                    )
                }

                totalInterest = accumulatedInterest
                totalRepayment = principal + accumulatedInterest
                installmentAmount = instPayVal
            }
        }
    }

    // Share calculation function
    fun shareCalculation(context: Context) {
        val shareBody = buildString {
            appendLine("=== LOAN CALCULATOR REPORT ===")
            appendLine("Principal: $currency${String.format("%,.2f", principal)}")
            appendLine("Interest Rate: $interestRate% ($interestType)")
            appendLine("Calculation Method: $calculationMethod Rate")
            appendLine("Term Length: $termLength $termFrequency payments")
            appendLine("Disbursement Date: ${sdf.format(startDate)}")
            appendLine("-----------------------------------")
            appendLine("Total Interest: $currency${String.format("%,.2f", totalInterest)}")
            appendLine("Total Repayment: $currency${String.format("%,.2f", totalRepayment)}")
            appendLine("Repayment per Installment: $currency${String.format("%,.2f", installmentAmount)}")
            appendLine("-----------------------------------")
            appendLine("REPAYMENT SCHEDULE:")
            schedule.forEach { item ->
                appendLine(
                    "Inst #${item.installmentNumber} | Due: ${sdf.format(item.dueDate)} | " +
                    "Pay: $currency${String.format("%,.2f", item.totalPayment)} " +
                    "(Prin: $currency${String.format("%,.2f", item.principalPayment)}, " +
                    "Int: $currency${String.format("%,.2f", item.interestPayment)}) | " +
                    "Bal: $currency${String.format("%,.2f", item.remainingBalance)}"
                )
            }
            appendLine("-----------------------------------")
            appendLine("Calculated on Loan Manager Pro")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareBody)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Loan Calculation")
        context.startActivity(shareIntent)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth > 768.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Interactive Loan Calculator",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                if (principal > 0 && schedule.isNotEmpty()) {
                    IconButton(onClick = { shareCalculation(context) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Calculation")
                    }
                }
            }

            if (isTablet) {
                // Side-by-Side Dual Column Layout for Tablets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column - Inputs
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            CalculatorInputsSection(
                                currency = currency,
                                principalStr = principalStr,
                                onPrincipalChange = { principalStr = it },
                                interestRateStr = interestRateStr,
                                onInterestRateChange = { interestRateStr = it },
                                interestType = interestType,
                                onInterestTypeChange = { interestType = it },
                                calculationMethod = calculationMethod,
                                onCalculationMethodChange = { calculationMethod = it },
                                termFrequency = termFrequency,
                                onTermFrequencyChange = { termFrequency = it },
                                termLengthStr = termLengthStr,
                                onTermLengthChange = { termLengthStr = it },
                                startDate = startDate,
                                onPickDateClick = { showDatePicker = true },
                                sdf = sdf
                            )
                        }
                    }

                    // Right Column - Outputs
                    Card(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        CalculatorOutputsSection(
                            currency = currency,
                            principal = principal,
                            totalInterest = totalInterest,
                            totalRepayment = totalRepayment,
                            installmentAmount = installmentAmount,
                            termLength = termLength,
                            termFrequency = termFrequency,
                            schedule = schedule,
                            sdf = sdf,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                // Single Column Scrollable Layout for Mobile
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Inputs Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            CalculatorInputsSection(
                                currency = currency,
                                principalStr = principalStr,
                                onPrincipalChange = { principalStr = it },
                                interestRateStr = interestRateStr,
                                onInterestRateChange = { interestRateStr = it },
                                interestType = interestType,
                                onInterestTypeChange = { interestType = it },
                                calculationMethod = calculationMethod,
                                onCalculationMethodChange = { calculationMethod = it },
                                termFrequency = termFrequency,
                                onTermFrequencyChange = { termFrequency = it },
                                termLengthStr = termLengthStr,
                                onTermLengthChange = { termLengthStr = it },
                                startDate = startDate,
                                onPickDateClick = { showDatePicker = true },
                                sdf = sdf
                            )
                        }
                    }

                    // Outputs Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp)
                    ) {
                        CalculatorOutputsSection(
                            currency = currency,
                            principal = principal,
                            totalInterest = totalInterest,
                            totalRepayment = totalRepayment,
                            installmentAmount = installmentAmount,
                            termLength = termLength,
                            termFrequency = termFrequency,
                            schedule = schedule,
                            sdf = sdf,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }

    // Material 3 Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.time
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            startDate = Date(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun CalculatorInputsSection(
    currency: String,
    principalStr: String,
    onPrincipalChange: (String) -> Unit,
    interestRateStr: String,
    onInterestRateChange: (String) -> Unit,
    interestType: String,
    onInterestTypeChange: (String) -> Unit,
    calculationMethod: String,
    onCalculationMethodChange: (String) -> Unit,
    termFrequency: String,
    onTermFrequencyChange: (String) -> Unit,
    termLengthStr: String,
    onTermLengthChange: (String) -> Unit,
    startDate: Date,
    onPickDateClick: () -> Unit,
    sdf: SimpleDateFormat
) {
    Text(
        text = "Calculation Settings",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    // Principal
    OutlinedTextField(
        value = principalStr,
        onValueChange = { onPrincipalChange(it) },
        label = { Text("Principal Amount ($currency)") },
        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calc_principal_input"),
        shape = RoundedCornerShape(16.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Interest Type (Percentage vs Flat Amount)
    Text(
        text = "Interest Rate Type",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val options = listOf("Percentage", "Flat")
        options.forEach { option ->
            val isSelected = interestType == option
            OutlinedButton(
                onClick = { onInterestTypeChange(option) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(option, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Interest Rate Field
    OutlinedTextField(
        value = interestRateStr,
        onValueChange = { onInterestRateChange(it) },
        label = {
            Text(
                if (interestType == "Percentage") "Interest Rate (% per period)"
                else "Flat Interest Fee ($currency)"
            )
        },
        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calc_interest_rate_input"),
        shape = RoundedCornerShape(16.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Calculation Method (Flat vs Reducing Balance)
    Text(
        text = "Interest Calculation Method",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val methods = listOf("Flat", "Reducing")
        methods.forEach { method ->
            val isSelected = calculationMethod == method
            val label = if (method == "Flat") "Flat (Simple)" else "Reducing Balance (Amortized)"
            OutlinedButton(
                onClick = { onCalculationMethodChange(method) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Term Frequency
    Text(
        text = "Repayment Frequency",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val frequencies = listOf("Daily", "Weekly", "Bi-Weekly", "Monthly")
        frequencies.forEach { freq ->
            val isSelected = termFrequency == freq
            OutlinedButton(
                onClick = { onTermFrequencyChange(freq) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Text(freq, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Term Length (Number of Installments)
    OutlinedTextField(
        value = termLengthStr,
        onValueChange = { onTermLengthChange(it) },
        label = { Text("Number of Installments ($termFrequency)") },
        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calc_term_input"),
        shape = RoundedCornerShape(16.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Disbursement Date Picker Trigger
    Text(
        text = "Disbursement/Start Date",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    OutlinedCard(
        onClick = onPickDateClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = sdf.format(startDate),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.Edit, contentDescription = "Edit Date", modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun CalculatorOutputsSection(
    currency: String,
    principal: Double,
    totalInterest: Double,
    totalRepayment: Double,
    installmentAmount: Double,
    termLength: Int,
    termFrequency: String,
    schedule: List<CalculatorScheduleItem>,
    sdf: SimpleDateFormat,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Calculation Output Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (principal <= 0.0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Enter a principal amount greater than 0 to calculate terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            // Main Output Panel
            Column(modifier = Modifier.weight(1f)) {
                // Key highlight numbers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Installment Pay",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "$currency${String.format("%,.2f", installmentAmount)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "per $termFrequency",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Total Interest",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "$currency${String.format("%,.2f", totalInterest)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Repayment Amount:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "$currency${String.format("%,.2f", totalRepayment)}",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Schedule list header
                Text(
                    text = "Repayment Schedule Breakdown ($termLength payments)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(schedule) { item ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Payment #${item.installmentNumber}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = sdf.format(item.dueDate),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Divider(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            "Installment Amount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "$currency${String.format("%,.2f", item.totalPayment)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "Prin / Int Portion",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "$currency${String.format("%,.2f", item.principalPayment)} / $currency${String.format("%,.2f", item.interestPayment)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Remaining Bal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "$currency${String.format("%,.2f", item.remainingBalance)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
