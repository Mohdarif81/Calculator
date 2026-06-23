package com.example.calculator

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.Purple40

@Composable
fun Calculator(
    state: CalculatorState,
    modifier: Modifier = Modifier,
    buttonSpacing: Dp = 4.dp,
    onAction: (CalculatorAction) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                data?.get(0)?.let { spokenText ->
                    onAction(CalculatorAction.ParseVoiceInput(spokenText))
                }
            }
        }
    )

    Column(modifier = modifier.background(if (state.isDarkMode) Color.Black else Color.White)) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onAction(CalculatorAction.ToggleTheme) }) {
                Icon(if (state.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Theme", 
                    tint = if (state.isDarkMode) Color.White else Color.Black)
            }
            Row {
                IconButton(onClick = { 
                    clipboardManager.setText(AnnotatedString(state.expression))
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = if (state.isDarkMode) Color.White else Color.Black)
                }
                IconButton(onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, state.expression)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = if (state.isDarkMode) Color.White else Color.Black)
                }
                IconButton(onClick = { onAction(CalculatorAction.SyncCloud) }) {
                    Icon(Icons.Default.CloudSync, contentDescription = "Sync", tint = if (state.isDarkMode) Color.White else Color.Black)
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = state.mode.ordinal,
            edgePadding = 0.dp,
            containerColor = if (state.isDarkMode) Color.Black else Color.White,
            contentColor = if (state.isDarkMode) Color.White else Color.Black
        ) {
            CalculatorMode.values().forEach { mode ->
                Tab(
                    selected = state.mode == mode,
                    onClick = { onAction(CalculatorAction.ChangeMode(mode)) },
                    text = { Text(mode.name, fontSize = 10.sp) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (state.mode) {
                CalculatorMode.SCIENTIFIC -> ScientificMode(state, buttonSpacing, speechLauncher, onAction)
                CalculatorMode.GRAPH -> GraphMode(state, onAction)
                CalculatorMode.MATRIX -> MatrixMode(state, onAction)
                CalculatorMode.VECTOR -> VectorMode(state, onAction)
                CalculatorMode.STATISTICS -> StatisticsMode(state, onAction)
                CalculatorMode.EQUATION -> EquationMode(state, buttonSpacing, speechLauncher, onAction)
                CalculatorMode.CONVERSION -> ConversionMode(state, onAction)
                CalculatorMode.CURRENCY -> CurrencyMode(state, onAction)
                CalculatorMode.TIME_DATE -> TimeDateMode(state, onAction)
                CalculatorMode.AGE -> AgeMode(state, onAction)
                CalculatorMode.FINANCE -> FinanceMode(state, onAction)
                CalculatorMode.HISTORY -> HistoryMode(state, onAction)
            }
        }
    }
}

@Composable
fun AgeMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Age Calculator", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
        TextField(value = state.date1, onValueChange = { onAction(CalculatorAction.UpdateDate1(it)) }, label = { Text("Birth Date (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        TextField(value = state.date2, onValueChange = { onAction(CalculatorAction.UpdateDate2(it)) }, label = { Text("Today's Date (yyyy-MM-dd) - optional") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        Button(onClick = { onAction(CalculatorAction.CalculateAge) }, modifier = Modifier.fillMaxWidth()) { Text("Calculate Age") }
        Text(state.ageResult, color = Color.Green, fontSize = 24.sp, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
fun HistoryMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Calculation History", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
            TextButton(onClick = { onAction(CalculatorAction.ClearHistory) }) { Text("Clear") }
        }
        LazyColumn {
            items(state.history) { item ->
                Text(
                    text = item,
                    color = if (state.isDarkMode) Color.Gray else Color.DarkGray,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable {
                        onAction(CalculatorAction.LoadFromHistory(item.split("=")[0].trim()))
                    },
                    fontSize = 18.sp,
                    style = MaterialTheme.typography.bodyLarge
                )
                HorizontalDivider(color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun FinanceMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Financial Calculator", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
        FinanceInput("Principal", state.financeInputs["principal"] ?: "") { onAction(CalculatorAction.UpdateFinanceInput("principal", it)) }
        FinanceInput("Annual Rate (%)", state.financeInputs["rate"] ?: "") { onAction(CalculatorAction.UpdateFinanceInput("rate", it)) }
        FinanceInput("Time (Years)", state.financeInputs["time"] ?: "") { onAction(CalculatorAction.UpdateFinanceInput("time", it)) }
        FinanceInput("Monthly Payment (Annuity)", state.financeInputs["payment"] ?: "") { onAction(CalculatorAction.UpdateFinanceInput("payment", it)) }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onAction(CalculatorAction.CalculateLoan) }, modifier = Modifier.weight(1f)) { Text("EMI", fontSize = 10.sp) }
            Button(onClick = { onAction(CalculatorAction.CalculateCompoundInterest) }, modifier = Modifier.weight(1f)) { Text("Comp", fontSize = 10.sp) }
            Button(onClick = { onAction(CalculatorAction.CalculateAnnuity) }, modifier = Modifier.weight(1f)) { Text("Annuity", fontSize = 10.sp) }
        }
        Text(state.financeResult, color = Color.Green, fontSize = 20.sp)
    }
}

@Composable
fun FinanceInput(label: String, value: String, onUpdate: (String) -> Unit) {
    TextField(value = value, onValueChange = onUpdate, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
fun ScientificMode(state: CalculatorState, spacing: Dp, speechLauncher: androidx.activity.result.ActivityResultLauncher<Intent>, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { 
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your calculation...")
                }
                speechLauncher.launch(intent)
            }) {
                Icon(Icons.Default.Mic, contentDescription = "Voice", tint = if (state.isDarkMode) Color.White else Color.Black)
            }
            Text(if (state.isDegreeMode) "DEG" else "RAD", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
        }
        Text(
            text = state.error ?: state.expression,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 40.sp,
            color = if (state.error != null) Color.Red else (if (state.isDarkMode) Color.White else Color.Black),
            maxLines = 2,
            style = MaterialTheme.typography.displayMedium
        )
        val rows = listOf(
            listOf("sin", "cos", "tan", "log", "ln"),
            listOf("π", "e", "!", "D/R", "i"),
            listOf("MC", "MR", "M+", "M-", "("),
            listOf(")", "AC", "Del", "√", "^"),
            listOf("7", "8", "9", "/", "%"),
            listOf("4", "5", "6", "x", "+/-"),
            listOf("1", "2", "3", "-", "="),
            listOf("0", ".", "+")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                row.forEach { symbol ->
                    val weight = if (symbol == "0") 2f else 1f
                    CalculatorButton(
                        symbol = symbol,
                        modifier = Modifier.background(getButtonColor(symbol, state.isDarkMode)).weight(weight).aspectRatio(if(symbol == "0") 2.5f else 1.2f),
                        onClick = { handleSymbolClick(symbol, onAction) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing))
        }
    }
}

@Composable
fun ConversionMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Unit Conversion", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
        val categories = listOf("Length", "Weight", "Temperature")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                Button(onClick = { onAction(CalculatorAction.ChangeUnitCategory(cat)) }, 
                    colors = ButtonDefaults.buttonColors(containerColor = if(state.unitCategory == cat) Purple40 else Color.Gray)) {
                    Text(cat, fontSize = 10.sp)
                }
            }
        }
        val units = when(state.unitCategory) {
            "Length" -> listOf("Meters", "Kilometers", "Miles")
            "Weight" -> listOf("Kg", "Grams", "Pounds")
            "Temperature" -> listOf("Celsius", "Fahrenheit", "Kelvin")
            else -> emptyList()
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(value = state.conversionInput, onValueChange = { onAction(CalculatorAction.UpdateUnitInput(it)) }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text(" From: ", color = if (state.isDarkMode) Color.White else Color.Black)
            DropdownMenuUnit(state.fromUnit, units, state.isDarkMode) { onAction(CalculatorAction.ChangeFromUnit(it)) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(state.conversionResult, color = Color.Cyan, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Text(" To: ", color = if (state.isDarkMode) Color.White else Color.Black)
            DropdownMenuUnit(state.toUnit, units, state.isDarkMode) { onAction(CalculatorAction.ChangeToUnit(it)) }
        }
    }
}

@Composable
fun DropdownMenuUnit(current: String, options: List<String>, isDark: Boolean, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text(current, color = if (isDark) Color.White else Color.Black) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
}

@Composable
fun CurrencyMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    val currencies = listOf("USD", "INR", "EUR", "GBP")
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Currency Converter", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(value = state.currencyInput, onValueChange = { onAction(CalculatorAction.UpdateCurrencyInput(it)) }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            DropdownMenuUnit(state.fromCurrency, currencies, state.isDarkMode) { onAction(CalculatorAction.ChangeFromCurrency(it)) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(state.currencyResult, color = Color.Green, fontSize = 18.sp, modifier = Modifier.weight(1f))
            DropdownMenuUnit(state.toCurrency, currencies, state.isDarkMode) { onAction(CalculatorAction.ChangeToCurrency(it)) }
        }
    }
}

@Composable
fun TimeDateMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Date Calculator", color = if (state.isDarkMode) Color.White else Color.Black, fontSize = 20.sp)
        TextField(value = state.date1, onValueChange = { onAction(CalculatorAction.UpdateDate1(it)) }, label = { Text("Date 1 (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        TextField(value = state.date2, onValueChange = { onAction(CalculatorAction.UpdateDate2(it)) }, label = { Text("Date 2 (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        Button(onClick = { onAction(CalculatorAction.CalculateDateDiff) }, modifier = Modifier.fillMaxWidth()) { Text("Calculate Difference") }
        Text(state.dateResult, color = Color.Yellow, fontSize = 18.sp)
    }
}

@Composable
fun GraphMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        TextField(value = state.expression, onValueChange = {}, label = { Text("y = f(x)") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
        Button(onClick = { onAction(CalculatorAction.Calculate) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Text("Plot") }
        Canvas(modifier = Modifier.fillMaxSize().background(Color.DarkGray)) {
            val w = size.width; val h = size.height; val cx = w/2; val cy = h/2
            drawLine(Color.Gray, Offset(0f, cy), Offset(w, cy)); drawLine(Color.Gray, Offset(cx, 0f), Offset(cx, h))
            if (state.graphPoints.isNotEmpty()) {
                val path = Path()
                state.graphPoints.forEachIndexed { i, p ->
                    val x = cx + p.first * 30; val y = cy - p.second * 30
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, Color.Cyan, style = Stroke(width = 3f))
            }
        }
    }
}

@Composable
fun MatrixMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(8.dp).verticalScroll(rememberScrollState())) {
        Text("Matrices A & B", color = if (state.isDarkMode) Color.White else Color.Black)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MatrixInput(state.matrixA) { r, c, v -> onAction(CalculatorAction.UpdateMatrixCell(0, r, c, v)) }
            MatrixInput(state.matrixB) { r, c, v -> onAction(CalculatorAction.UpdateMatrixCell(1, r, c, v)) }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onAction(CalculatorAction.CalculateMatrixDet) }, modifier = Modifier.weight(1f)) { Text("Det(A)", fontSize = 10.sp) }
            Button(onClick = { onAction(CalculatorAction.CalculateMatrixAdd) }, modifier = Modifier.weight(1f)) { Text("A+B", fontSize = 10.sp) }
            Button(onClick = { onAction(CalculatorAction.CalculateMatrixMul) }, modifier = Modifier.weight(1f)) { Text("AxB", fontSize = 10.sp) }
        }
        Text(state.matrixResult, color = Color.Green, fontSize = 18.sp)
    }
}

@Composable
fun MatrixInput(matrix: Array<Array<String>>, onUpdate: (Int, Int, String) -> Unit) {
    Column {
        matrix.forEachIndexed { r, row -> Row { row.forEachIndexed { c, v ->
            TextField(value = v, onValueChange = { onUpdate(r, c, it) }, modifier = Modifier.width(50.dp).padding(2.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }}}
    }
}

@Composable
fun VectorMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Text("Vectors A & B (3D)", color = if (state.isDarkMode) Color.White else Color.Black)
        Row(modifier = Modifier.fillMaxWidth()) {
            VectorInput(state.vectorA) { i, v -> onAction(CalculatorAction.UpdateVectorCell(0, i, v)) }
            Spacer(Modifier.width(16.dp))
            VectorInput(state.vectorB) { i, v -> onAction(CalculatorAction.UpdateVectorCell(1, i, v)) }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onAction(CalculatorAction.CalculateVectorDot) }, modifier = Modifier.weight(1f)) { Text("Dot") }
            Button(onClick = { onAction(CalculatorAction.CalculateVectorCross) }, modifier = Modifier.weight(1f)) { Text("Cross") }
        }
        Text(state.vectorResult, color = Color.Yellow, fontSize = 20.sp)
    }
}

@Composable
fun VectorInput(vector: Array<String>, onUpdate: (Int, String) -> Unit) {
    Column { vector.forEachIndexed { i, v -> TextField(value = v, onValueChange = { onUpdate(i, it) }, modifier = Modifier.width(70.dp).padding(2.dp)) } }
}

@Composable
fun StatisticsMode(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f)); Button(onClick = { input.toDoubleOrNull()?.let { onAction(CalculatorAction.AddStatData(it)) }; input = "" }, Modifier.padding(start = 4.dp)) { Text("Add") }
        }
        Text("Data: ${state.statDataX.joinToString(", ")}", color = if (state.isDarkMode) Color.White else Color.Black)
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onAction(CalculatorAction.CalculateStats) }, modifier = Modifier.weight(1f)) { Text("Mean/SD") }
            Button(onClick = { onAction(CalculatorAction.CalculateRegression) }, modifier = Modifier.weight(1f)) { Text("Regression") }
        }
        Text(state.statResult, color = Color.Cyan, fontSize = 18.sp)
    }
}

@Composable
fun EquationMode(state: CalculatorState, spacing: Dp, speechLauncher: androidx.activity.result.ActivityResultLauncher<Intent>, onAction: (CalculatorAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("ax^2+bx+c=0 Solver", color = if (state.isDarkMode) Color.White else Color.Black, modifier = Modifier.padding(8.dp))
        ScientificMode(state, spacing, speechLauncher, onAction)
    }
}

private fun getButtonColor(symbol: String, isDark: Boolean): Color {
    return when {
        symbol in listOf("AC", "Del", "√") -> if (isDark) Color.LightGray else Color.Gray
        symbol in listOf("/", "x", "-", "+", "=", "^", "%") -> Purple40
        symbol.all { it.isDigit() || it == '.' } -> if (isDark) Color.DarkGray else Color.LightGray
        else -> if (isDark) Color.Gray else Color.DarkGray
    }
}

private fun handleSymbolClick(symbol: String, onAction: (CalculatorAction) -> Unit) {
    when (symbol) {
        "sin" -> onAction(CalculatorAction.Sin); "cos" -> onAction(CalculatorAction.Cos); "tan" -> onAction(CalculatorAction.Tan)
        "log" -> onAction(CalculatorAction.Log); "ln" -> onAction(CalculatorAction.Ln)
        "π" -> onAction(CalculatorAction.Pi); "e" -> onAction(CalculatorAction.E); "!" -> onAction(CalculatorAction.Factorial)
        "D/R" -> onAction(CalculatorAction.ToggleDegreeRadian); "i" -> onAction(CalculatorAction.ImaginaryI)
        "MC" -> onAction(CalculatorAction.MemoryClear); "MR" -> onAction(CalculatorAction.MemoryRecall)
        "M+" -> onAction(CalculatorAction.MemoryAdd); "M-" -> onAction(CalculatorAction.MemorySubtract)
        "(" -> onAction(CalculatorAction.OpenParenthesis); ")" -> onAction(CalculatorAction.CloseParenthesis)
        "AC" -> onAction(CalculatorAction.Clear); "Del" -> onAction(CalculatorAction.Delete); "√" -> onAction(CalculatorAction.SquareRoot)
        "^" -> onAction(CalculatorAction.Operation(CalculatorOperation.Power)); "/" -> onAction(CalculatorAction.Operation(CalculatorOperation.Divide))
        "x" -> onAction(CalculatorAction.Operation(CalculatorOperation.Multiply)); "-" -> onAction(CalculatorAction.Operation(CalculatorOperation.Subtract))
        "+" -> onAction(CalculatorAction.Operation(CalculatorOperation.Add)); "=" -> onAction(CalculatorAction.Calculate)
        "+/-" -> onAction(CalculatorAction.ToggleSign); "%" -> onAction(CalculatorAction.Percentage)
        else -> symbol.toIntOrNull()?.let { onAction(CalculatorAction.Number(it)) } ?: onAction(CalculatorAction.Decimal)
    }
}
