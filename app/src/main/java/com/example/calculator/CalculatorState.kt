package com.example.calculator

data class CalculatorState(
    val expression: String = "",
    val memory: Double = 0.0,
    val error: String? = null,
    val isDegreeMode: Boolean = true,
    val mode: CalculatorMode = CalculatorMode.SCIENTIFIC,
    val isDarkMode: Boolean = true,
    
    // History
    val history: List<String> = emptyList(),

    // Matrix State
    val matrixA: Array<Array<String>> = Array(2) { Array(2) { "" } },
    val matrixB: Array<Array<String>> = Array(2) { Array(2) { "" } },
    val matrixResult: String = "",

    // Vector State
    val vectorA: Array<String> = Array(3) { "" },
    val vectorB: Array<String> = Array(3) { "" },
    val vectorResult: String = "",

    // Statistics State
    val statDataX: List<Double> = emptyList(),
    val statDataY: List<Double> = emptyList(),
    val statResult: String = "",

    // Graph State
    val graphPoints: List<Pair<Float, Float>> = emptyList(),

    // Conversion State
    val conversionInput: String = "",
    val unitCategory: String = "Length",
    val fromUnit: String = "Meters",
    val toUnit: String = "Kilometers",
    val conversionResult: String = "",

    // Currency State
    val currencyInput: String = "",
    val fromCurrency: String = "USD",
    val toCurrency: String = "INR",
    val currencyResult: String = "",

    // Time/Date State
    val date1: String = "",
    val date2: String = "",
    val dateResult: String = "",

    // Age State
    val ageResult: String = "",

    // Finance State
    val financeInputs: Map<String, String> = mapOf(
        "principal" to "",
        "rate" to "",
        "time" to "",
        "compounds" to "12",
        "payment" to ""
    ),
    val financeResult: String = ""
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CalculatorState
        return expression == other.expression &&
                memory == other.memory &&
                error == other.error &&
                isDegreeMode == other.isDegreeMode &&
                mode == other.mode &&
                isDarkMode == other.isDarkMode &&
                history == other.history &&
                matrixA.contentDeepEquals(other.matrixA) &&
                matrixB.contentDeepEquals(other.matrixB) &&
                matrixResult == other.matrixResult &&
                vectorA.contentDeepEquals(other.vectorA) &&
                vectorB.contentDeepEquals(other.vectorB) &&
                vectorResult == other.vectorResult &&
                statDataX == other.statDataX &&
                statDataY == other.statDataY &&
                statResult == other.statResult &&
                graphPoints == other.graphPoints &&
                conversionInput == other.conversionInput &&
                unitCategory == other.unitCategory &&
                fromUnit == other.fromUnit &&
                toUnit == other.toUnit &&
                conversionResult == other.conversionResult &&
                currencyInput == other.currencyInput &&
                fromCurrency == other.fromCurrency &&
                toCurrency == other.toCurrency &&
                currencyResult == other.currencyResult &&
                date1 == other.date1 &&
                date2 == other.date2 &&
                dateResult == other.dateResult &&
                ageResult == other.ageResult &&
                financeInputs == other.financeInputs &&
                financeResult == other.financeResult
    }

    override fun hashCode(): Int {
        var result = expression.hashCode()
        result = 31 * result + memory.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + isDegreeMode.hashCode()
        result = 31 * result + mode.hashCode()
        result = 31 * result + isDarkMode.hashCode()
        result = 31 * result + history.hashCode()
        result = 31 * result + matrixA.contentDeepHashCode()
        result = 31 * result + matrixB.contentDeepHashCode()
        result = 31 * result + matrixResult.hashCode()
        result = 31 * result + vectorA.contentDeepHashCode()
        result = 31 * result + vectorB.contentDeepHashCode()
        result = 31 * result + vectorResult.hashCode()
        result = 31 * result + statDataX.hashCode()
        result = 31 * result + statDataY.hashCode()
        result = 31 * result + statResult.hashCode()
        result = 31 * result + graphPoints.hashCode()
        result = 31 * result + conversionInput.hashCode()
        result = 31 * result + unitCategory.hashCode()
        result = 31 * result + fromUnit.hashCode()
        result = 31 * result + toUnit.hashCode()
        result = 31 * result + conversionResult.hashCode()
        result = 31 * result + currencyInput.hashCode()
        result = 31 * result + fromCurrency.hashCode()
        result = 31 * result + toCurrency.hashCode()
        result = 31 * result + currencyResult.hashCode()
        result = 31 * result + date1.hashCode()
        result = 31 * result + date2.hashCode()
        result = 31 * result + dateResult.hashCode()
        result = 31 * result + ageResult.hashCode()
        result = 31 * result + financeInputs.hashCode()
        result = 31 * result + financeResult.hashCode()
        return result
    }
}
