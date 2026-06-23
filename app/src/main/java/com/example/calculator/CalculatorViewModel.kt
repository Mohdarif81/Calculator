package com.example.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

class CalculatorViewModel: ViewModel() {
    var state by mutableStateOf(CalculatorState())
        private set

    fun onAction(action: CalculatorAction) {
        state = state.copy(error = null)
        when(action) {
            is CalculatorAction.ChangeMode -> state = state.copy(mode = action.mode)
            is CalculatorAction.Number -> state = state.copy(expression = state.expression + action.number)
            is CalculatorAction.Decimal -> state = state.copy(expression = state.expression + ".")
            is CalculatorAction.Clear -> state = CalculatorState(memory = state.memory, isDegreeMode = state.isDegreeMode, mode = state.mode, history = state.history)
            is CalculatorAction.Operation -> state = state.copy(expression = state.expression + action.operation.symbol)
            is CalculatorAction.Calculate -> {
                when(state.mode) {
                    CalculatorMode.GRAPH -> generateGraph()
                    CalculatorMode.EQUATION -> solveEquation()
                    else -> performCalculation()
                }
            }
            is CalculatorAction.Delete -> {
                if (state.expression.isNotBlank()) {
                    state = state.copy(expression = state.expression.dropLast(1))
                }
            }
            is CalculatorAction.ToggleSign -> state = state.copy(expression = if (state.expression.startsWith("-")) state.expression.substring(1) else "-${state.expression}")
            is CalculatorAction.Percentage -> state = state.copy(expression = state.expression + "/100")
            
            // Scientific
            is CalculatorAction.Sin -> state = state.copy(expression = state.expression + "sin(")
            is CalculatorAction.Cos -> state = state.copy(expression = state.expression + "cos(")
            is CalculatorAction.Tan -> state = state.copy(expression = state.expression + "tan(")
            is CalculatorAction.Log -> state = state.copy(expression = state.expression + "log(")
            is CalculatorAction.Ln -> state = state.copy(expression = state.expression + "ln(")
            is CalculatorAction.Factorial -> state = state.copy(expression = state.expression + "!")
            is CalculatorAction.Pi -> state = state.copy(expression = state.expression + "π")
            is CalculatorAction.E -> state = state.copy(expression = state.expression + "e")
            is CalculatorAction.ToggleDegreeRadian -> state = state.copy(isDegreeMode = !state.isDegreeMode)
            is CalculatorAction.OpenParenthesis -> state = state.copy(expression = state.expression + "(")
            is CalculatorAction.CloseParenthesis -> state = state.copy(expression = state.expression + ")")
            is CalculatorAction.SquareRoot -> state = state.copy(expression = state.expression + "sqrt(")

            // Complex
            is CalculatorAction.ImaginaryI -> state = state.copy(expression = state.expression + "i")

            // Stats
            is CalculatorAction.AddStatData -> state = state.copy(statDataX = state.statDataX + action.value)
            is CalculatorAction.CalculateStats -> performStats()
            is CalculatorAction.CalculateRegression -> performRegression()

            // Matrix
            is CalculatorAction.UpdateMatrixCell -> {
                val target = if (action.matrixIndex == 0) state.matrixA else state.matrixB
                val newMatrix = target.mapIndexed { r, row ->
                    if (r == action.row) row.mapIndexed { c, v -> if (c == action.col) action.value else v }.toTypedArray()
                    else row
                }.toTypedArray()
                state = if (action.matrixIndex == 0) state.copy(matrixA = newMatrix) else state.copy(matrixB = newMatrix)
            }
            is CalculatorAction.CalculateMatrixDet -> calculateMatrixDet()
            is CalculatorAction.CalculateMatrixAdd -> calculateMatrixAdd()
            is CalculatorAction.CalculateMatrixMul -> calculateMatrixMul()

            // Vectors
            is CalculatorAction.UpdateVectorCell -> {
                val target = if (action.vectorIndex == 0) state.vectorA else state.vectorB
                val newVector = target.mapIndexed { i, v -> if (i == action.index) action.value else v }.toTypedArray()
                state = if (action.vectorIndex == 0) state.copy(vectorA = newVector) else state.copy(vectorB = newVector)
            }
            is CalculatorAction.CalculateVectorDot -> calculateVectorDot()
            is CalculatorAction.CalculateVectorCross -> calculateVectorCross()

            // Unit Conversion
            is CalculatorAction.UpdateUnitInput -> { state = state.copy(conversionInput = action.value); performUnitConversion() }
            is CalculatorAction.ChangeUnitCategory -> { state = state.copy(unitCategory = action.category); performUnitConversion() }
            is CalculatorAction.ChangeFromUnit -> { state = state.copy(fromUnit = action.unit); performUnitConversion() }
            is CalculatorAction.ChangeToUnit -> { state = state.copy(toUnit = action.unit); performUnitConversion() }

            // Currency
            is CalculatorAction.UpdateCurrencyInput -> { state = state.copy(currencyInput = action.value); performCurrencyConversion() }
            is CalculatorAction.ChangeFromCurrency -> { state = state.copy(fromCurrency = action.currency); performCurrencyConversion() }
            is CalculatorAction.ChangeToCurrency -> { state = state.copy(toCurrency = action.currency); performCurrencyConversion() }

            // Time/Date
            is CalculatorAction.UpdateDate1 -> state = state.copy(date1 = action.date)
            is CalculatorAction.UpdateDate2 -> state = state.copy(date2 = action.date)
            is CalculatorAction.CalculateDateDiff -> calculateDateDifference()
            is CalculatorAction.CalculateAge -> calculateAge()

            // Finance
            is CalculatorAction.UpdateFinanceInput -> {
                val newInputs = state.financeInputs.toMutableMap(); newInputs[action.key] = action.value; state = state.copy(financeInputs = newInputs)
            }
            is CalculatorAction.CalculateLoan -> calculateLoan()
            is CalculatorAction.CalculateCompoundInterest -> calculateCompoundInterest()
            is CalculatorAction.CalculateAnnuity -> calculateAnnuity()

            // History
            is CalculatorAction.ClearHistory -> state = state.copy(history = emptyList())
            is CalculatorAction.LoadFromHistory -> state = state.copy(expression = action.expression, mode = CalculatorMode.SCIENTIFIC)

            // Utilities
            is CalculatorAction.ToggleTheme -> state = state.copy(isDarkMode = !state.isDarkMode)
            is CalculatorAction.SyncCloud -> syncToCloud()
            is CalculatorAction.ParseVoiceInput -> parseVoiceInput(action.text)
            
            else -> {}
        }
    }

    private fun parseVoiceInput(text: String) {
        // Simple word to symbol mapping
        val result = text.lowercase()
            .replace("plus", "+")
            .replace("minus", "-")
            .replace("multiply", "x")
            .replace("multiplied by", "x")
            .replace("times", "x")
            .replace("divided by", "/")
            .replace("over", "/")
            .replace("point", ".")
            .replace("equal", "=")
            .replace("equals", "=")
            .replace("root", "sqrt")
            .replace("square root of", "sqrt")
            .replace("to the power of", "^")
            .replace(" ", "")

        if (result.contains("=")) {
            state = state.copy(expression = result.substringBefore("="))
            performCalculation()
        } else {
            state = state.copy(expression = state.expression + result)
        }
    }

    private fun syncToCloud() {
        // Mocking cloud sync by just refreshing history
        state = state.copy(financeResult = "Synced with Cloud!")
    }

    private fun addToHistory(expr: String, res: String) {
        val entry = "$expr = $res"
        state = state.copy(history = listOf(entry) + state.history.take(49))
    }

    private fun performCalculation() {
        val result = evaluateExpression(state.expression)
        if (result != null) {
            val resStr = result.toString()
            addToHistory(state.expression, resStr)
            state = state.copy(expression = resStr)
        } else {
            state = state.copy(error = "Error")
        }
    }

    private fun calculateLoan() {
        try {
            val p = state.financeInputs["principal"]?.toDouble() ?: 0.0
            val r = (state.financeInputs["rate"]?.toDouble() ?: 0.0) / 100.0 / 12.0
            val n = (state.financeInputs["time"]?.toDouble() ?: 0.0) * 12.0
            val emi = if (r == 0.0) p / n else p * r * (1 + r).pow(n) / ((1 + r).pow(n) - 1)
            state = state.copy(financeResult = "EMI: ${"%.2f".format(emi)}")
        } catch (e: Exception) { state = state.copy(financeResult = "Error") }
    }

    private fun calculateCompoundInterest() {
        try {
            val p = state.financeInputs["principal"]?.toDouble() ?: 0.0
            val r = (state.financeInputs["rate"]?.toDouble() ?: 0.0) / 100.0
            val t = state.financeInputs["time"]?.toDouble() ?: 0.0
            val n = state.financeInputs["compounds"]?.toDouble() ?: 12.0
            val a = p * (1 + r/n).pow(n * t)
            state = state.copy(financeResult = "Total: ${"%.2f".format(a)}")
        } catch (e: Exception) { state = state.copy(financeResult = "Error") }
    }

    private fun calculateAnnuity() {
        try {
            val pmt = state.financeInputs["payment"]?.toDouble() ?: 0.0
            val r = (state.financeInputs["rate"]?.toDouble() ?: 0.0) / 100.0 / 12.0
            val n = (state.financeInputs["time"]?.toDouble() ?: 0.0) * 12.0
            val fv = pmt * ((1 + r).pow(n) - 1) / r
            state = state.copy(financeResult = "Future Value: ${"%.2f".format(fv)}")
        } catch (e: Exception) { state = state.copy(financeResult = "Error") }
    }

    private fun performUnitConversion() {
        val input = state.conversionInput.toDoubleOrNull() ?: return
        val result = when (state.unitCategory) {
            "Length" -> convertLength(input, state.fromUnit, state.toUnit)
            "Weight" -> convertWeight(input, state.fromUnit, state.toUnit)
            "Temperature" -> convertTemperature(input, state.fromUnit, state.toUnit)
            else -> 0.0
        }
        state = state.copy(conversionResult = "Result: ${"%.4f".format(result)}")
    }

    private fun convertLength(v: Double, from: String, to: String): Double {
        val meters = when(from) { "Meters" -> v; "Kilometers" -> v * 1000.0; "Miles" -> v * 1609.34; else -> v }
        return when(to) { "Meters" -> meters; "Kilometers" -> meters / 1000.0; "Miles" -> meters / 1609.34; else -> meters }
    }

    private fun convertWeight(v: Double, from: String, to: String): Double {
        val kg = when(from) { "Kg" -> v; "Grams" -> v / 1000.0; "Pounds" -> v * 0.453592; else -> v }
        return when(to) { "Kg" -> kg; "Grams" -> kg * 1000.0; "Pounds" -> kg / 0.453592; else -> kg }
    }

    private fun convertTemperature(v: Double, from: String, to: String): Double {
        val celsius = when(from) { "Celsius" -> v; "Fahrenheit" -> (v - 32) * 5/9; "Kelvin" -> v - 273.15; else -> v }
        return when(to) { "Celsius" -> celsius; "Fahrenheit" -> (celsius * 9/5) + 32; "Kelvin" -> celsius + 273.15; else -> celsius }
    }

    private fun performCurrencyConversion() {
        val input = state.currencyInput.toDoubleOrNull() ?: return
        val rates = mapOf("USD" to 1.0, "INR" to 83.0, "EUR" to 0.92, "GBP" to 0.79)
        val usd = input / (rates[state.fromCurrency] ?: 1.0)
        val result = usd * (rates[state.toCurrency] ?: 1.0)
        state = state.copy(currencyResult = "Result: ${"%.2f".format(result)}")
    }

    private fun calculateDateDifference() {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val d1 = sdf.parse(state.date1); val d2 = sdf.parse(state.date2)
            if (d1 != null && d2 != null) {
                val diff = abs(d2.time - d1.time); val days = diff / (1000 * 60 * 60 * 24)
                state = state.copy(dateResult = "Difference: $days days")
            }
        } catch (e: Exception) { state = state.copy(dateResult = "Use yyyy-MM-dd") }
    }

    private fun calculateAge() {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val birthDate = sdf.parse(state.date1)
            val todayDate = if (state.date2.isBlank()) Date() else sdf.parse(state.date2)
            
            if (birthDate != null && todayDate != null) {
                val birth = Calendar.getInstance().apply { time = birthDate }
                val today = Calendar.getInstance().apply { time = todayDate }
                
                var years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
                var months = today.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
                var days = today.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)
                
                if (days < 0) {
                    months--
                    days += today.getActualMaximum(Calendar.DAY_OF_MONTH)
                }
                if (months < 0) {
                    years--
                    months += 12
                }
                
                state = state.copy(ageResult = "Age: $years Y, $months M, $days D")
            }
        } catch (e: Exception) { state = state.copy(ageResult = "Error: Use yyyy-MM-dd") }
    }

    private fun performRegression() {
        if (state.statDataX.size < 2) return
        val x = state.statDataX; val y = List(x.size) { it.toDouble() }
        val n = x.size; val sumX = x.sum(); val sumY = y.sum()
        val sumXY = x.zip(y).sumOf { it.first * it.second }; val sumX2 = x.sumOf { it * it }
        val m = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX); val b = (sumY - m * sumX) / n
        state = state.copy(statResult = "y = ${"%.2f".format(m)}x + ${"%.2f".format(b)}")
    }

    private fun calculateMatrixDet() {
        try {
            val a = state.matrixA[0][0].toDouble(); val b = state.matrixA[0][1].toDouble()
            val c = state.matrixA[1][0].toDouble(); val d = state.matrixA[1][1].toDouble()
            state = state.copy(matrixResult = "Det(A): ${a*d - b*c}")
        } catch (e: Exception) { state = state.copy(matrixResult = "Error") }
    }

    private fun calculateMatrixAdd() {
        try {
            val res = Array(2) { r -> Array(2) { c -> (state.matrixA[r][c].toDouble() + state.matrixB[r][c].toDouble()).toString() }}
            state = state.copy(matrixResult = "A+B: [${res[0][0]}, ${res[0][1]} | ${res[1][0]}, ${res[1][1]}]")
        } catch (e: Exception) { state = state.copy(matrixResult = "Error") }
    }

    private fun calculateMatrixMul() {
        try {
            val a11 = state.matrixA[0][0].toDouble(); val a12 = state.matrixA[0][1].toDouble()
            val a21 = state.matrixA[1][0].toDouble(); val a22 = state.matrixA[1][1].toDouble()
            val b11 = state.matrixB[0][0].toDouble(); val b12 = state.matrixB[0][1].toDouble()
            val b21 = state.matrixB[1][0].toDouble(); val b22 = state.matrixB[1][1].toDouble()
            val r11 = a11*b11 + a12*b21; val r12 = a11*b12 + a12*b22
            val r21 = a21*b11 + a22*b21; val r22 = a21*b12 + a22*b22
            state = state.copy(matrixResult = "AxB: [$r11, $r12 | $r21, $r22]")
        } catch (e: Exception) { state = state.copy(matrixResult = "Error") }
    }

    private fun calculateVectorDot() {
        try {
            val dot = state.vectorA.zip(state.vectorB).sumOf { it.first.toDouble() * it.second.toDouble() }
            state = state.copy(vectorResult = "Dot: $dot")
        } catch (e: Exception) { state = state.copy(vectorResult = "Error") }
    }

    private fun calculateVectorCross() {
        try {
            val a = state.vectorA.map { it.toDouble() }; val b = state.vectorB.map { it.toDouble() }
            val x = a[1]*b[2] - a[2]*b[1]; val y = a[2]*b[0] - a[0]*b[2]; val z = a[0]*b[1] - a[1]*b[0]
            state = state.copy(vectorResult = "Cross: [$x, $y, $z]")
        } catch (e: Exception) { state = state.copy(vectorResult = "Error") }
    }

    private fun solveEquation() {
        try {
            val expr = state.expression.replace(" ", "")
            val regex = """(-?\d*)x\^2([+-]\d*)x([+-]\d*)""".toRegex()
            val match = regex.find(expr)
            if (match != null) {
                val (asrt, bsrt, csrt) = match.destructured
                val a = if (asrt.isEmpty() || asrt == "+") 1.0 else if (asrt == "-") -1.0 else asrt.toDouble()
                val b = if (bsrt.isEmpty() || bsrt == "+") 1.0 else if (bsrt == "-") -1.0 else bsrt.toDouble()
                val c = csrt.toDouble(); val disc = b*b - 4*a*c
                if (disc < 0) {
                    val real = -b / (2*a); val imag = sqrt(-disc) / (2*a)
                    state = state.copy(expression = "x = $real ± ${"%.2f".format(imag)}i")
                } else {
                    val x1 = (-b + sqrt(disc)) / (2*a); val x2 = (-b - sqrt(disc)) / (2*a)
                    state = state.copy(expression = "x1=$x1, x2=$x2")
                }
            } else { state = state.copy(error = "Format: ax^2+bx+c") }
        } catch (e: Exception) { state = state.copy(error = "Error") }
    }

    private fun generateGraph() {
        val points = mutableListOf<Pair<Float, Float>>()
        for (i in -100..100) {
            val x = i / 10.0; val res = evaluateExpression(state.expression.replace("x", "($x)"))
            if (res != null) points.add(x.toFloat() to res.toFloat())
        }
        state = state.copy(graphPoints = points)
    }

    private fun performStats() {
        if (state.statDataX.isEmpty()) return
        val mean = state.statDataX.average()
        val stdDev = sqrt(state.statDataX.map { (it - mean).pow(2) }.average())
        state = state.copy(statResult = "Mean: ${"%.2f".format(mean)}, SD: ${"%.2f".format(stdDev)}")
    }

    private fun evaluateExpression(expr: String): Double? {
        return try {
            val sanitized = expr.replace("x", "*").replace("π", PI.toString()).replace("e", E.toString()).replace("i", "0") 
            ExpressionParser(sanitized, state.isDegreeMode).parse()
        } catch (e: Exception) { null }
    }

    private class ExpressionParser(val input: String, val isDegreeMode: Boolean) {
        var pos = -1; var ch = 0
        fun nextChar() { ch = if (++pos < input.length) input[pos].code else -1 }
        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) { nextChar(); return true }
            return false
        }
        fun parse(): Double { nextChar(); return parseExpression() }
        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm() else if (eat('-'.code)) x -= parseTerm() else return x
            }
        }
        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor() else if (eat('/'.code)) x /= parseFactor() else return x
            }
        }
        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            var x: Double; val startPos = pos
            if (eat('('.code)) { x = parseExpression(); eat(')'.code) }
            else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = input.substring(startPos, pos).toDouble()
            } else if (ch >= 'a'.code && ch <= 'z'.code) {
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = input.substring(startPos, pos)
                if (func == "sqrt") x = sqrt(parseFactor())
                else if (func == "sin") { x = parseFactor(); if (isDegreeMode) x = Math.toRadians(x); x = sin(x) }
                else if (func == "cos") { x = parseFactor(); if (isDegreeMode) x = Math.toRadians(x); x = cos(x) }
                else if (func == "tan") { x = parseFactor(); if (isDegreeMode) x = Math.toRadians(x); x = tan(x) }
                else if (func == "log") x = log10(parseFactor())
                else if (func == "ln") x = ln(parseFactor())
                else throw RuntimeException("Unknown")
            } else throw RuntimeException("Unexpected")
            if (eat('^'.code)) x = x.pow(parseFactor())
            if (eat('!'.code)) { var f = 1.0; for (i in 1..x.toInt()) f *= i; x = f }
            return x
        }
    }
}
