package com.porterdemo.ui.screens.wallet

import androidx.compose.animation.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.TransactionType
import com.porterdemo.ui.components.*
import com.porterdemo.viewmodel.WalletViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    navController: NavController,
    walletViewModel: WalletViewModel = hiltViewModel()
) {
    val uiState by walletViewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    val filters = listOf("All", "Credit", "Debit", "Bonus", "Withdrawal")

    val filteredTransactions = remember(uiState.transactions, selectedFilter, searchQuery) {
        uiState.transactions.filter { transaction ->
            val matchesFilter = when (selectedFilter) {
                "Credit" -> transaction.type == TransactionType.CREDIT
                "Debit" -> transaction.type == TransactionType.DEBIT
                "Bonus" -> transaction.type == TransactionType.BONUS
                "Withdrawal" -> transaction.type == TransactionType.WITHDRAWAL
                else -> true
            }
            val matchesSearch = if (searchQuery.isNotEmpty()) {
                transaction.description.contains(searchQuery, ignoreCase = true) ||
                        transaction.referenceNumber.contains(searchQuery, ignoreCase = true)
            } else true
            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Transactions",
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { /* Export */ }) {
                        Icon(
                            imageVector = Icons.Filled.FileDownload,
                            contentDescription = "Export"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search transactions...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Filter Chips
            ScrollableFilterChips(
                filters = filters,
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it },
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Summary Row
            TransactionSummaryRow(
                totalCount = filteredTransactions.size,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Transaction List
            if (filteredTransactions.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "No Transactions Found",
                    subtitle = "Try adjusting your filters or search query.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // Group by date
                    val groupedTransactions = filteredTransactions.groupBy { transaction ->
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            .format(Date(transaction.createdAt))
                    }

                    groupedTransactions.forEach { (date, transactions) ->
                        item {
                            DateHeader(date = date)
                        }

                        items(
                            items = transactions,
                            key = { it.id }
                        ) { transaction ->
                            TransactionItem(
                                transaction = transaction,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrollableFilterChips(
    filters: List<String>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { filter ->
            FilterChip(
                selected = filter == selectedFilter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = filter,
                        fontSize = 12.sp,
                        fontWeight = if (filter == selectedFilter) FontWeight.Bold
                        else FontWeight.Normal
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
fun TransactionSummaryRow(
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$totalCount transactions",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DateHeader(date: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
        Text(
            text = date,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun rememberScrollState() = androidx.compose.foundation.rememberScrollState()