package com.example.practica21_pavlenko

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val sharedViewModel: UserViewModel = viewModel()

            NavHost(navController = navController, startDestination = "list") {
                composable("list") {
                    UserListScreen(
                        navController = navController,
                        viewModel = sharedViewModel
                    )
                }
                composable(
                    "addEdit/{userId}",
                    arguments = listOf(navArgument("userId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getLong("userId") ?: 0L
                    AddEditUserScreen(
                        userId = userId,
                        navController = navController,
                        viewModel = sharedViewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(navController: NavController, viewModel: UserViewModel) {
    val users by viewModel.users.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Список пользователей") },
                actions = {
                    IconButton(onClick = { viewModel.loadUsers() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("addEdit/0") }) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(users) { user ->
                ListItem(
                    headlineContent = { Text(user.name) },
                    supportingContent = { Text("${user.year}") },
                    modifier = Modifier.clickable { navController.navigate("addEdit/${user.id}") }
                )
            }
        }
    }
}

@Composable
fun AddEditUserScreen(userId: Long, navController: NavController, viewModel: UserViewModel) {
    var name by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        if (userId > 0) {
            viewModel.getUserById(userId) { user ->
                user?.let {
                    name = it.name
                    year = it.year.toString()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя") })
        OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Год") })

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val yearInt = year.toIntOrNull() ?: 0
                if (userId > 0) {
                    viewModel.updateUser(userId, name, yearInt)
                } else {
                    viewModel.addUser(name, yearInt)
                }
                navController.popBackStack()
            }) {
                Text("Сохранить")
            }

            if (userId > 0) {
                Button(
                    onClick = {
                        viewModel.deleteUser(userId)
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Удалить")
                }
            }
        }
    }
}