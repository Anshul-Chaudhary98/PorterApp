package com.porterdemo.ui.screens.wallet

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.WalletViewModel

@Composable
fun WithdrawScreen(
    navController: NavController,
    walletViewModel: WalletViewModel = hiltViewModel()
) {
    val uiState by walletViewModel.uiState.collectAsState()
    var amount by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("HDFC Bank") }
    var showBankSelector by remember { mutableStateOf(false) }
    val quickAmounts = listOf(500, 1000, 2000, 5000)
    val banks = listOf(
        "HDFC Bank" to "XXXX XXXX 4523",
        "State Bank" to "XXXX XXXX 7891",
        "ICICI Bank" to "XXXX XXXX 3456"
    )

    LaunchedEffect(uiState.withdrawSuccess) {
        if (uiState.withdrawSuccess) {
            walletViewModel.clearWithdrawSuccess()
        }
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Withdraw Funds",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { padding ->
        AnimatedContent(
            targetState = uiState.withdrawSuccess,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith
                        fadeOut(animationSpec = tween(300))
            },
            label = "withdraw_content"
        ) { isSuccess ->
            if (isSuccess) {
                WithdrawSuccessContent(
                    amount = amount.toDoubleOrNull() ?: 0.0,
                    bank = selectedBank,
                    onDone = {
                        walletViewModel.clearWithdrawSuccess()
                        navController.popBackStack()
                    }
                )
            } else {
                WithdrawFormContent(
                    padding = padding,
                    balance = uiState.balance,
                    amount = amount,
                    onAmountChange = { amount = it },
                    quickAmounts = quickAmounts,
                    selectedBank = selectedBank,
                    banks = banks,
                    showBankSelector = showBankSelector,
                    onShowBankSelector = { showBankSelector = it },
                    onBankSelected = { selectedBank = it },
                    isLoading = uiState.isLoading,
                    onWithdraw = {
                        val withdrawAmount = amount.toDoubleOrNull()
                        if (withdrawAmount != null && withdrawAmount > 0 && withdrawAmount <= uiState.balance) {
                            walletViewModel.withdraw(withdrawAmount)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun WithdrawFormContent(
    padding: PaddingValues,
    balance: Double,
    amount: String,
    onAmountChange: (String) -> Unit,
    quickAmounts: List<Int>,
    selectedBank: String,
    banks: List<Pair<String, String>>,
    showBankSelector: Boolean,
    onShowBankSelector: (Boolean) -> Unit,
    onBankSelected: (String) -> Unit,
    isLoading: Boolean,
    onWithdraw: () -> Unit
) {
    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
    val isValidAmount = parsedAmount > 0 && parsedAmount <= balance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Balance Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Available Balance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = balance.toRupees(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Amount Input
        Text(
            text = "Enter Amount",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { value ->
                if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                    onAmountChange(value)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            prefix = {
                Text(
                    text = "₹ ",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            placeholder = {
                Text(
                    text = "0.00",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            isError = parsedAmount > balance && amount.isNotEmpty(),
            supportingText = if (parsedAmount > balance && amount.isNotEmpty()) {
                { Text("Amount exceeds available balance") }
            } else null
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Amount Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickAmounts.forEach { quickAmount ->
                val isSelected = amount == quickAmount.toString()
                OutlinedButton(
                    onClick = { onAmountChange(quickAmount.toString()) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "₹$quickAmount",
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bank Selection
        Text(
            text = "Withdraw To",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        banks.forEach { (bankName, accountNumber) ->
            val isSelected = selectedBank == bankName
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onBankSelected(bankName) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = if (isSelected) BorderStroke(
                    1.5.dp, MaterialTheme.colorScheme.primary
                ) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = bankName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = accountNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { onBankSelected(bankName) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Withdraw Summary
        AnimatedVisibility(visible = isValidAmount) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    LabelValueRow(
                        label = "Withdraw Amount",
                        value = "₹${amount}"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LabelValueRow(
                        label = "Processing Fee",
                        value = "₹0.00"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LabelValueRow(
                        label = "Total",
                        value = "₹${amount}",
                        valueColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Withdraw Button
        PorterPrimaryButton(
            text = "Withdraw ₹${amount.ifEmpty { "0" }}",
            onClick = onWithdraw,
            isLoading = isLoading,
            enabled = isValidAmount,
            leadingIcon = Icons.Filled.ArrowForward
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Funds will be credited to your bank account within 24 hours.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun WithdrawSuccessContent(
    amount: Double,
    bank: String,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Success animation
        var visible by remember { mutableStateOf(false) }
        val scale by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "success_scale"
        )

        LaunchedEffect(Unit) { visible = true }

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(StatusActive.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(StatusActive.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = StatusActive,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Withdrawal Successful!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = amount.toRupees(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "will be transferred to $bank\nwithin 24 hours.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Reference Number",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "WDR${System.currentTimeMillis().toString().takeLast(8)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        PorterPrimaryButton(
            text = "Done",
            onClick = onDone,
            leadingIcon = Icons.Filled.Done
        )
    }
}
