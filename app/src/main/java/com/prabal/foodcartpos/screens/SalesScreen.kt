package com.prabal.foodcartpos.screens


import SalesViewModelFactory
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
import com.prabal.foodcartpos.data.local.MenuItemEntity
import com.prabal.foodcartpos.data.local.SalesEntity
import com.prabal.foodcartpos.data.repository.SalesRepository
import com.prabal.foodcartpos.ui.viewmodel.SalesViewModel
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(navController: NavHostController, orderJson: String) {
    val orderItems = remember { Json.decodeFromString<List<MenuItemEntity>>(orderJson) }
    val total = orderItems.sumOf { it.price }

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val repo = remember { SalesRepository(db.posDao()) }
    val salesViewModel: SalesViewModel = viewModel(factory = SalesViewModelFactory(repo))


    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Sales Summary") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(orderItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text("₹${item.price}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Divider()
            Text(
                text = "Total: ₹$total",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.End).padding(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = {
                    val salesList = orderItems.map { item ->
                        SalesEntity(
                            menuItemId = item.id,
                            itemName = item.name,
                            unitPriceCents = (item.price * 100).toLong(),
                            quantity = 1, // or actual quantity if available
                            taxCents = 0,
                            tipCents = 0,
                            timestamp = System.currentTimeMillis()
                        )
                    }

                    salesViewModel.insertSales(salesList)
                    navController.popBackStack()

                }) {
                    Text("Save")
                }
                OutlinedButton(onClick = { navController.popBackStack() }) {
                    Text("Cancel")
                }
            }
        }
    }
}
