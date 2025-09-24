package com.example.pz3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SolarProfitCalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarProfitCalculatorScreen() {
    // Вхідні дані
    var powerKw by remember { mutableStateOf("10") }       // встановлена потужність, кВт
    var sunHours by remember { mutableStateOf("5") }       // середня кількість сонячних годин, год/день
    var tariff by remember { mutableStateOf("6.0") }       // тариф, грн/кВт·год
    var efficiency by remember { mutableStateOf("0.8") }   // коеф. продуктивності (0-1)

    val focusManager = LocalFocusManager.current
    val df = DecimalFormat("#,##0.00")

    fun parseDoubleSafe(s: String): Double =
        s.replace(",", ".").trim().let { if (it.isEmpty()) 0.0 else it.toDoubleOrNull() ?: 0.0 }

    // Розрахунки
    val p = parseDoubleSafe(powerKw)
    val h = parseDoubleSafe(sunHours)
    val t = parseDoubleSafe(tariff)
    val e = parseDoubleSafe(efficiency)

    val energy = p * h * e                  // кВт·год/день
    val profit = energy * t                 // грн/день

    // Прогноз (±10%)
    val forecastFactor = 0.9 + Random.nextDouble(0.2)
    val forecastProfit = profit * forecastFactor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Калькулятор прибутку від СЕС", fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = powerKw,
            onValueChange = { powerKw = it },
            label = { Text("Потужність, кВт") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = sunHours,
            onValueChange = { sunHours = it },
            label = { Text("Сонячні години, год/день") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = tariff,
            onValueChange = { tariff = it },
            label = { Text("Тариф, грн/кВт·год") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = efficiency,
            onValueChange = { efficiency = it },
            label = { Text("Коеф. продуктивності (0-1)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Результати", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                Text("Добовий виробіток: ${df.format(energy)} кВт·год")
                Text("Добовий прибуток: ${df.format(profit)} грн")
                Spacer(Modifier.height(8.dp))
                Text("Прогнозований прибуток на завтра: ${df.format(forecastProfit)} грн")
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = { focusManager.clearFocus(true) }) {
                Text("Оновити")
            }
        }
    }
}

