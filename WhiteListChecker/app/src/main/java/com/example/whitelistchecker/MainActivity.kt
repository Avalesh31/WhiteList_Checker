package com.example.whitelistchecker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.whitelistchecker.ui.theme.WhiteListCheckerTheme

object AppRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val CHECK_ANY = "check_any"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhiteListCheckerTheme {
                WhiteListCheckerApp()
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun WhiteListCheckerApp() {
    val navController = rememberNavController()
    val navItems = listOf(
        AppRoutes.HOME to "Home",
        AppRoutes.SETTINGS to "Settings",
        AppRoutes.CHECK_ANY to "Check Any"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("WhiteList Checker") })
        },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                navItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.first } == true
                    Button(
                        onClick = {
                            navController.navigate(item.first) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selected) "• ${item.second}" else item.second)
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) { HomeScreen() }
            composable(AppRoutes.SETTINGS) { SettingsScreen() }
            composable(AppRoutes.CHECK_ANY) { CheckAnySiteOrIpScreen() }
        }
    }
}

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Home", style = MaterialTheme.typography.headlineSmall)
        Text("PR-1 skeleton: быстрый доступ к основным сценариям.")
        Button(onClick = { }) { Text("Экспресс-проверка") }
        Button(onClick = { }) { Text("Проверка по настройкам") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Последний тест: пока нет данных.")
    }
}

@Composable
fun SettingsScreen() {
    var customTargets by rememberSaveable { mutableStateOf("") }
    var selectedOperator by rememberSaveable { mutableStateOf("Автоопределение") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("White list preset: Экспресс / Основная / Полная")
        Text("Black list preset: Базовый / Расширенный")
        OutlinedTextField(
            value = customTargets,
            onValueChange = { customTargets = it },
            label = { Text("Свой список (домены / URL / IP)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = selectedOperator,
            onValueChange = { selectedOperator = it },
            label = { Text("Оператор") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Переключатели: автообновление списков, предупреждение Wi-Fi/VPN")
    }
}

@Composable
fun CheckAnySiteOrIpScreen() {
    var target by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Check Any Site or IP", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = target,
            onValueChange = { target = it },
            label = { Text("Введите сайт или IP") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { }) {
            Text("Проверить")
        }
        Text("Результат (заглушка): статус, время и код ответа появятся здесь.")
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    WhiteListCheckerTheme {
        WhiteListCheckerApp()
    }
}