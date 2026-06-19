package com.bakitool.notes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bakitool.notes.R
import com.bakitool.notes.data.Customer
import com.bakitool.notes.data.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    viewModel: BakiViewModel,
    onBackClick: () -> Unit
) {
    val customer by viewModel.getCustomer(customerId).collectAsState(initial = null)
    val transactions by viewModel.getTransactions(customerId).collectAsState(initial = emptyList())

    var showTransactionDialog by remember { mutableStateOf<String?>(null) }
    var showDeleteCustomerDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    var transactionToEdit by remember { mutableStateOf<Transaction?>(null) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: stringResource(R.string.customer_detail), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.go_back))
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteCustomerDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_customer), tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (customer == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val currentCustomer = customer!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (currentCustomer.phone.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.mobile_prefix, currentCustomer.phone),
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(
                            text = stringResource(R.string.total_due),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "৳ ${String.format("%.2f", currentCustomer.totalDue)}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (currentCustomer.totalDue > 0) Color(0xFFD32F2F) else Color(0xFF388E3C)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { showTransactionDialog = "DUE" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.add_due), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showTransactionDialog = "PAYMENT" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.add_payment), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.ledger_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = stringResource(R.string.no_transactions), color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(transactions, key = { it.id }) { trans ->
                            TransactionItem(
                                transaction = trans,
                                dateFormat = dateFormat,
                                onEditClick = { transactionToEdit = trans },
                                onDeleteClick = { transactionToDelete = trans }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransactionDialog != null) {
        val type = showTransactionDialog!!
        AddTransactionDialog(
            type = type,
            onDismiss = { showTransactionDialog = null },
            onConfirm = { amount, details, notes ->
                viewModel.addTransaction(customerId, amount, type, details, notes, null)
                showTransactionDialog = null
            }
        )
    }

    if (transactionToEdit != null) {
        val trans = transactionToEdit!!
        AddTransactionDialog(
            type = trans.type,
            initialAmount = trans.amount.toString(),
            initialDetails = trans.details,
            initialNotes = trans.notes,
            isEditMode = true,
            onDismiss = { transactionToEdit = null },
            onConfirm = { amount, details, notes ->
                viewModel.updateTransaction(trans.id, customerId, amount, trans.type, details, notes, trans.timestamp)
                transactionToEdit = null
            }
        )
    }

    if (showDeleteCustomerDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteCustomerDialog = false },
            title = { Text(stringResource(R.string.delete_customer_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_customer_confirm_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomer(customerId)
                        showDeleteCustomerDialog = false
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.yes_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCustomerDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text(stringResource(R.string.delete_transaction_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_transaction_confirm_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        transactionToDelete?.let { viewModel.deleteTransaction(it.id) }
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.yes_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    dateFormat: SimpleDateFormat,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isDue = transaction.type == "DUE"
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isDue) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isDue) stringResource(R.string.due) else stringResource(R.string.payment),
                            color = if (isDue) Color(0xFFC62828) else Color(0xFF2E7D32),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "৳ ${String.format("%.2f", transaction.amount)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isDue) Color(0xFFC62828) else Color(0xFF2E7D32)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (transaction.details.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.details_prefix, transaction.details),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                if (transaction.notes.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.note_prefix, transaction.notes),
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = dateFormat.format(Date(transaction.timestamp)),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_transaction),
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_transaction),
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddTransactionDialog(
    type: String,
    initialAmount: String = "",
    initialDetails: String = "",
    initialNotes: String = "",
    isEditMode: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, String) -> Unit
) {
    val isDue = type == "DUE"
    var amount by remember { mutableStateOf(initialAmount) }
    var details by remember { mutableStateOf(initialDetails) }
    var notes by remember { mutableStateOf(initialNotes) }
    var isAmountError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) {
                    if (isDue) stringResource(R.string.edit_due_title) else stringResource(R.string.edit_payment_title)
                } else {
                    if (isDue) stringResource(R.string.add_due_title) else stringResource(R.string.add_payment_title)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        isAmountError = false
                    },
                    label = { Text(stringResource(R.string.amount_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("0.00") },
                    isError = isAmountError,
                    supportingText = { if (isAmountError) Text(stringResource(R.string.enter_valid_amount), color = MaterialTheme.colorScheme.error) },
                    singleLine = true
                )
                if (isDue) {
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(stringResource(R.string.details_label)) },
                        placeholder = { Text(stringResource(R.string.example_due_details)) },
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes_label)) },
                    placeholder = { Text(if (isDue) stringResource(R.string.example_due_note) else stringResource(R.string.example_payment_note)) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountVal = amount.normalizeDigits().toDoubleOrNull()
                    if (amountVal == null || amountVal <= 0) {
                        isAmountError = true
                    } else {
                        onConfirm(amountVal, if (isDue) details.trim() else "", notes.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDue) Color(0xFFD32F2F) else Color(0xFF388E3C)
                )
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
