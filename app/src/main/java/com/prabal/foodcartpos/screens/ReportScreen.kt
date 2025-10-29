package com.prabal.foodcartpos.screens

import SalesViewModelFactory
import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.prabal.foodcartpos.data.local.AppDatabase
import com.prabal.foodcartpos.data.local.SalesSummaryRow
import com.prabal.foodcartpos.data.repository.SalesRepository
import com.prabal.foodcartpos.ui.viewmodel.SalesViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val repo = remember { SalesRepository(db.posDao()) }
    val viewModel: SalesViewModel = viewModel(factory = SalesViewModelFactory(repo))

    var summary by remember { mutableStateOf<List<SalesSummaryRow>>(emptyList()) }

    var filter by remember { mutableStateOf("Today") }
    var startDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var endDate by remember { mutableStateOf(System.currentTimeMillis()) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    fun loadData() {
        val now = Calendar.getInstance()
        val start: Long
        val end: Long = now.timeInMillis

        when (filter) {
            "Today" -> {
                now.set(Calendar.HOUR_OF_DAY, 0)
                now.set(Calendar.MINUTE, 0)
                now.set(Calendar.SECOND, 0)
                start = now.timeInMillis
            }
            "Weekly" -> {
                now.set(Calendar.DAY_OF_WEEK, now.firstDayOfWeek)
                now.set(Calendar.HOUR_OF_DAY, 0)
                now.set(Calendar.MINUTE, 0)
                start = now.timeInMillis
            }
            "Monthly" -> {
                now.set(Calendar.DAY_OF_MONTH, 1)
                start = now.timeInMillis
            }
            "Yearly" -> {
                now.set(Calendar.DAY_OF_YEAR, 1)
                start = now.timeInMillis
            }
            "Custom" -> {
                start = startDate
            }
            else -> start = 0L
        }

        viewModel.getSalesSummaryBetween(start, end) { summary = it }
    }

    LaunchedEffect(filter, startDate, endDate) { loadData() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Sales Report") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Filter row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf("Today", "Weekly", "Monthly", "Yearly", "Custom")
                filters.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Custom date pickers if "Custom"
            if (filter == "Custom") {
                val calendar = Calendar.getInstance()
                val startPicker = DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        calendar.set(y, m, d, 0, 0, 0)
                        startDate = calendar.timeInMillis
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
                val endPicker = DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        calendar.set(y, m, d, 23, 59, 59)
                        endDate = calendar.timeInMillis
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = { startPicker.show() }) {
                        Text("Start: ${dateFormatter.format(Date(startDate))}")
                    }
                    OutlinedButton(onClick = { endPicker.show() }) {
                        Text("End: ${dateFormatter.format(Date(endDate))}")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (summary.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No sales found for this range.")
                }
            } else {
                LazyColumn {
                    items(summary) { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(row.itemName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Qty: ${row.totalQty} | ₹${row.totalCents / 100.0}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
