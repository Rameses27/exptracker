package com.aro.expensetracker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aro.expensetracker.data.EXPENSE_CATEGORIES
import com.aro.expensetracker.data.Expense
import com.aro.expensetracker.data.CsvExporter
import com.aro.expensetracker.ui.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    AppRoot(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expensesThisMonth.collectAsState()
    val categoryTotals by viewModel.categoryTotalsThisMonth.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val overBudget by viewModel.overBudgetCategories.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val totalThisMonth = expenses.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Expense Tracker") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add expense")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // ---- Monthly summary card ----
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("This month's spending", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "₦%.2f".format(totalThisMonth),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (overBudget.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Over budget: ${overBudget.joinToString(", ")}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ---- Category breakdown ----
            if (categoryTotals.isNotEmpty()) {
                Text("By category", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                val maxTotal = categoryTotals.maxOf { it.total }
                categoryTotals.sortedByDescending { it.total }.forEach { ct ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text(ct.category, modifier = Modifier.width(100.dp))
                        LinearProgressIndicator(
                            progress = (ct.total / maxTotal).toFloat(),
                            modifier = Modifier.weight(1f).height(10.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("₦%.0f".format(ct.total))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { showBudgetDialog = true }) { Text("Set budgets") }
                TextButton(onClick = {
                    val uri = CsvExporter.export(context, expenses)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export report"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Export CSV")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // ---- Expense list ----
            Text("Recent expenses", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(expenses, key = { it.id }) { expense ->
                    ExpenseRow(expense, onDelete = { viewModel.deleteExpense(expense) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { amount, category, note ->
                viewModel.addExpense(amount, category, note, System.currentTimeMillis())
                showAddDialog = false
            }
        )
    }

    if (showBudgetDialog) {
        BudgetDialog(
            currentBudgets = budgets.associate { it.category to it.monthlyLimit },
            onDismiss = { showBudgetDialog = false },
            onSave = { category, limit -> viewModel.setBudget(category, limit) }
        )
    }
}

@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(expense.category, fontWeight = FontWeight.Bold)
            if (expense.note.isNotBlank()) Text(expense.note, style = MaterialTheme.typography.bodySmall)
            Text(dateFormat.format(Date(expense.dateMillis)), style = MaterialTheme.typography.bodySmall)
        }
        Text("₦%.2f".format(expense.amount), fontWeight = FontWeight.Bold)
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}

@Composable
fun AddExpenseDialog(onDismiss: () -> Unit, onAdd: (Double, String, String) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EXPENSE_CATEGORIES.first()) }
    var note by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(Modifier.padding(20.dp)) {
                Text("Add expense", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        EXPENSE_CATEGORIES.forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = { category = c; expanded = false })
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount != null && amount > 0) onAdd(amount, category, note)
                    }) { Text("Save") }
                }
            }
        }
    }
}

@Composable
fun BudgetDialog(
    currentBudgets: Map<String, Double>,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            EXPENSE_CATEGORIES.forEach { c -> put(c, currentBudgets[c]?.toString() ?: "") }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(Modifier.padding(20.dp).fillMaxWidth()) {
                Text("Monthly budgets", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                EXPENSE_CATEGORIES.forEach { c ->
                    OutlinedTextField(
                        value = values[c] ?: "",
                        onValueChange = { values[c] = it },
                        label = { Text(c) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        values.forEach { (c, v) -> v.toDoubleOrNull()?.let { if (it > 0) onSave(c, it) } }
                        onDismiss()
                    }) { Text("Save") }
                }
            }
        }
    }
}
