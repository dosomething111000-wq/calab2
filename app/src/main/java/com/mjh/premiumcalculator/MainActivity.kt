package com.mjh.premiumcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Key = Color(0xFF202B45)
private val Accent = Color(0xFF8B7CFF)
private val Mint = Color(0xFF45D6B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorScreen() }
    }
}

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("0") }
    var justEvaluated by remember { mutableStateOf(false) }
    val rows = listOf(
        listOf("AC", "DEL", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("±", "0", ".", "=")
    )
    fun input(key: String) {
        when (key) {
            "AC" -> { expression = "0"; result = "0"; justEvaluated = false }
            "DEL" -> { expression = if (expression.length <= 1) "0" else expression.dropLast(1); justEvaluated = false }
            "=" -> { result = calculate(expression); if (result != "Error") { expression = result }; justEvaluated = true }
            "±" -> { expression = if (expression.startsWith("-")) expression.drop(1) else if (expression == "0") "0" else "-$expression"; justEvaluated = false }
            else -> {
                if (justEvaluated && key.firstOrNull()?.isDigit() == true) expression = "0"
                justEvaluated = false
                expression = if (expression == "0" && key !in listOf(".", "+", "−", "×", "÷", "%")) key else expression + key
            }
        }
    }
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("CALCULATOR", color = Color.White.copy(.55f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Premium", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(Modifier.background(Panel, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 9.dp)) { Text("●  BASIC", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                    Spacer(Modifier.height(34.dp))
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(26.dp)).padding(22.dp), horizontalAlignment = Alignment.End) {
                        Text(expression, color = Color.White.copy(.58f), fontSize = 22.sp, textAlign = TextAlign.End, maxLines = 2)
                        Spacer(Modifier.height(14.dp))
                        Text(if (result == "0") "0" else result, color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.End, maxLines = 1)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { key ->
                                val color = when (key) { "=" -> Accent; "AC", "DEL", "%", "÷", "×", "−", "+" -> Color(0xFF293653); else -> Key }
                                val textColor = if (key == "=") Color.White else if (key in listOf("AC", "DEL", "%", "÷", "×", "−", "+")) Mint else Color.White
                                Box(Modifier.weight(1f).height(66.dp).background(color, RoundedCornerShape(20.dp)).clickable { input(key) }, contentAlignment = Alignment.Center) {
                                    Text(key, color = textColor, fontSize = if (key.length > 2) 17.sp else 24.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                Text("Developed by MJH", Modifier.fillMaxWidth(), color = Color.White.copy(.35f), fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun calculate(raw: String): String {
    return try {
        val s = raw.replace("×", "*").replace("÷", "/").replace("−", "-").replace("%", "/100")
        val tokens = Regex("(?<=[+\\-*/])|(?=[+\\-*/])").split(s).filter { it.isNotBlank() }.toMutableList()
        if (tokens.isEmpty()) return "0"
        val values = mutableListOf<Double>()
        val ops = mutableListOf<Char>()
        var i = 0
        while (i < tokens.size) {
            val t = tokens[i]
            if (t.length == 1 && t[0] in "+-*/" && !(i == 0 && t[0] == '-')) ops.add(t[0])
            else values.add(t.toDouble())
            i++
        }
        var j = 0
        while (j < ops.size) {
            if (ops[j] == '*' || ops[j] == '/') {
                val v = if (ops[j] == '*') values[j] * values[j + 1] else values[j] / values[j + 1]
                values[j] = v; values.removeAt(j + 1); ops.removeAt(j)
            } else j++
        }
        var answer = values.first()
        ops.forEachIndexed { index, op -> answer = if (op == '+') answer + values[index + 1] else answer - values[index + 1] }
        if (!answer.isFinite()) "Error" else BigDecimal(answer).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    } catch (_: Exception) { "Error" }
}
