package com.ejemplo.calculadoraimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Calculadora() } }
    }
}

@Composable
fun Calculadora() {
    var embarazo by remember { mutableStateOf(false) }
    var talla by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var previo by remember { mutableStateOf("") }
    var semanas by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    var detalle by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CALCULADORA DE IMC", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!embarazo, { embarazo = false }, label = { Text("Adulto") })
            FilterChip(embarazo, { embarazo = true }, label = { Text("Embarazo") })
        }

        OutlinedTextField(talla, { talla = it }, label = { Text("Talla en cm") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (embarazo) {
            OutlinedTextField(previo, { previo = it }, label = { Text("Peso antes del embarazo (kg)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(peso, { peso = it }, label = { Text("Peso actual (kg)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(semanas, { semanas = it }, label = { Text("Semanas de embarazo") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        } else {
            OutlinedTextField(peso, { peso = it }, label = { Text("Peso en kg") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }

        Button(onClick = {
            val h = talla.replace(",", ".").toDoubleOrNull()?.div(100)
            val w = peso.replace(",", ".").toDoubleOrNull()
            val p = previo.replace(",", ".").toDoubleOrNull()
            val s = semanas.toIntOrNull()

            if (h == null || h <= 0 || w == null || w <= 0 || (embarazo && (p == null || p <= 0 || s == null || s !in 0..42))) {
                resultado = "Datos inválidos"
                detalle = "Revisa los valores ingresados."
            } else {
                val imc = (if (embarazo) p!! else w) / (h * h)
                val categoria = when {
                    imc < 18.5 -> "Bajo peso"
                    imc < 25 -> "Peso normal"
                    imc < 30 -> "Sobrepeso"
                    imc < 35 -> "Obesidad grado I"
                    imc < 40 -> "Obesidad grado II"
                    else -> "Obesidad grado III"
                }
                resultado = "IMC: ${String.format(Locale.getDefault(), "%.1f", imc)}"
                detalle = "Clasificación: $categoria" +
                    if (embarazo) "\nSemanas: $s\nCambio de peso: ${String.format(Locale.getDefault(), "%.1f", w-p!!)} kg\nEl IMC corresponde al peso pregestacional." else ""
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("CALCULAR IMC")
        }

        OutlinedButton(onClick = {
            talla = ""; peso = ""; previo = ""; semanas = ""; resultado = ""; detalle = ""
        }, modifier = Modifier.fillMaxWidth()) {
            Text("LIMPIAR")
        }

        if (resultado.isNotEmpty()) {
            HorizontalDivider()
            Text(resultado, style = MaterialTheme.typography.headlineSmall)
            Text(detalle)
        }

        Text(
            "Aviso: herramienta orientativa para adultos. En embarazo se utiliza el IMC previo al embarazo; la ganancia de peso requiere valoración prenatal.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}