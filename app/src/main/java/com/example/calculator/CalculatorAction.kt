package com.example.calculator

sealed class CalculatorAction {
    data class Number(val number: Int): CalculatorAction()
    object Clear: CalculatorAction()
    object Delete: CalculatorAction()
    object Decimal: CalculatorAction()
    object Calculate: CalculatorAction()
    object ToggleSign: CalculatorAction()
    object Percentage: CalculatorAction()
    object MemoryClear: CalculatorAction()
    object MemoryAdd: CalculatorAction()
    object MemorySubtract: CalculatorAction()
    object MemoryRecall: CalculatorAction()
    object SquareRoot: CalculatorAction()
    object OpenParenthesis: CalculatorAction()
    object CloseParenthesis: CalculatorAction()
    data class Operation(val operation: CalculatorOperation): CalculatorAction()
    
    // Scientific
    object Sin: CalculatorAction()
    object Cos: CalculatorAction()
    object Tan: CalculatorAction()
    object Log: CalculatorAction()
    object Ln: CalculatorAction()
    object Factorial: CalculatorAction()
    object Pi: CalculatorAction()
    object E: CalculatorAction()
    object ToggleDegreeRadian: CalculatorAction()

    // Modes
    data class ChangeMode(val mode: CalculatorMode): CalculatorAction()

    // Complex Numbers
    object ImaginaryI: CalculatorAction()

    // Statistics
    data class AddStatData(val value: Double): CalculatorAction()
    object CalculateStats: CalculatorAction()
    object CalculateRegression: CalculatorAction()

    // Matrix
    data class UpdateMatrixCell(val matrixIndex: Int, val row: Int, val col: Int, val value: String): CalculatorAction()
    object CalculateMatrixDet: CalculatorAction()
    object CalculateMatrixAdd: CalculatorAction()
    object CalculateMatrixMul: CalculatorAction()

    // Vectors
    data class UpdateVectorCell(val vectorIndex: Int, val index: Int, val value: String): CalculatorAction()
    object CalculateVectorDot: CalculatorAction()
    object CalculateVectorCross: CalculatorAction()

    // Unit Conversion
    data class UpdateUnitInput(val value: String): CalculatorAction()
    data class ChangeUnitCategory(val category: String): CalculatorAction()
    data class ChangeFromUnit(val unit: String): CalculatorAction()
    data class ChangeToUnit(val unit: String): CalculatorAction()

    // Currency
    data class UpdateCurrencyInput(val value: String): CalculatorAction()
    data class ChangeFromCurrency(val currency: String): CalculatorAction()
    data class ChangeToCurrency(val currency: String): CalculatorAction()

    // Time/Date
    data class UpdateDate1(val date: String): CalculatorAction()
    data class UpdateDate2(val date: String): CalculatorAction()
    object CalculateDateDiff: CalculatorAction()

    // Finance
    data class UpdateFinanceInput(val key: String, val value: String): CalculatorAction()
    object CalculateLoan: CalculatorAction()
    object CalculateCompoundInterest: CalculatorAction()
    object CalculateAnnuity: CalculatorAction()

    // New Utilities
    object ClearHistory: CalculatorAction()
    data class LoadFromHistory(val expression: String): CalculatorAction()
    object ToggleTheme: CalculatorAction()
    object SyncCloud: CalculatorAction()
    data class ParseVoiceInput(val text: String): CalculatorAction()
    object CalculateAge: CalculatorAction()
}

sealed class CalculatorOperation(val symbol: String) {
    object Add: CalculatorOperation("+")
    object Subtract: CalculatorOperation("-")
    object Multiply: CalculatorOperation("x")
    object Divide: CalculatorOperation("/")
    object Power: CalculatorOperation("^")
}

enum class CalculatorMode {
    SCIENTIFIC, GRAPH, MATRIX, VECTOR, STATISTICS, EQUATION, CONVERSION, CURRENCY, TIME_DATE, AGE, FINANCE, HISTORY
}
