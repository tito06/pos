package com.prabal.foodcartpos.screens

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.prabal.foodcartpos.data.local.AppDatabase
import com.prabal.foodcartpos.data.local.MenuItemEntity
import com.prabal.foodcartpos.data.repository.MenuRepository
import com.prabal.foodcartpos.ui.theme.TealPrimary
import com.prabal.foodcartpos.ui.viewmodel.MenuViewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PosScreen(navController: NavHostController) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val repository = remember { MenuRepository(database.posDao()) }
    val viewModel: MenuViewModel = viewModel(factory = MenuViewModel.Factory(repository))

    val showDialog = remember { mutableStateOf(false) }
    val menuItems by viewModel.menuItems.collectAsState()
    val selectedItems = remember { mutableStateMapOf<Long, Int>() }

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline POS") },
                actions = {
                    IconButton(onClick = { showDialog.value = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Item")
                    }
                    IconButton(onClick = {
                        navController.navigate(Screen.ReportScreen.route)
                    }) {
                        Icon(Icons.Default.Assessment, contentDescription = "Reports")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .padding(bottom = 60.dp) // leave space for bottom button
            ) {
                Text(
                    text = "Menu Items",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(8.dp)
                )

                if (menuItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No items yet. Tap + to add.")
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(menuItems) { item ->
                            MenuCard(
                                item = item,
                                quantity = selectedItems[item.id] ?: 0,
                                onIncrease = {
                                    selectedItems[item.id] = (selectedItems[item.id] ?: 0) + 1
                                },
                                onDecrease = {
                                    val current = selectedItems[item.id] ?: 0
                                    if (current > 0) selectedItems[item.id] = current - 1
                                }
                            )
                        }
                    }
                }
            }

            // ✅ Confirm Order button only if any item is added
            val hasItems = selectedItems.values.any { it > 0 }

            if (hasItems) {
                Button(
                    onClick = {
                        val selectedList = menuItems.filter { selectedItems[it.id] ?: 0 > 0 }
                            .map {
                                it.copy(price = it.price * (selectedItems[it.id] ?: 1))
                            }

                        try {
                            val orderJson = Json.encodeToString(selectedList)
                            navController.currentBackStackEntry?.savedStateHandle?.set("orderJson", orderJson)
                            navController.navigate(Screen.SalesScreen.route)

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Confirm Order")
                }
            }

            if (showDialog.value) {
                AddMenuItemDialog(
                    showDialog = showDialog,
                    name = name,
                    price = price,
                    category = category,
                    onNameChange = { name = it },
                    onPriceChange = { price = it },
                    onCategoryChange = { category = it },
                    onSave = {
                        if (name.isNotBlank() && price.isNotBlank() && category.isNotBlank()) {
                            viewModel.addMenuItem(name, price.toDoubleOrNull() ?: 0.0, category)
                            name = ""
                            price = ""
                            category = ""
                            showDialog.value = false
                        }
                    }
                )
            }
        }
    }
}


@Composable
fun MenuCard(item: MenuItemEntity, quantity: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            Text("₹${item.price}", color = Color.Gray)
            Text(item.category, color = Color.Gray)

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDecrease) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
                Text(quantity.toString(), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onIncrease) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }
    }
}

@Composable
fun AddMenuItemDialog(
    showDialog: MutableState<Boolean>,
    name: String,
    price: String,
    category: String,
    onNameChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { showDialog.value = false },
        confirmButton = {
            TextButton(onClick = onSave) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = { showDialog.value = false }) { Text("Cancel") }
        },
        title = { Text("Add New Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Item Name") })
                OutlinedTextField(value = price, onValueChange = onPriceChange, label = { Text("Price (₹)") })
                OutlinedTextField(value = category, onValueChange = onCategoryChange, label = { Text("Category") })
            }
        }
    )
}
