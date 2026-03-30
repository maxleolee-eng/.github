package com.example.calculator

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.calculator.databinding.ActivityMainBinding
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentInput = StringBuilder()
    private var firstOperand: Double? = null
    private var pendingOperator: String? = null
    private var justCalculated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNumberButtons()
        setupOperatorButtons()
        setupSpecialButtons()
    }

    private fun setupNumberButtons() {
        val numberButtons = mapOf(
            binding.btn0 to "0",
            binding.btn1 to "1",
            binding.btn2 to "2",
            binding.btn3 to "3",
            binding.btn4 to "4",
            binding.btn5 to "5",
            binding.btn6 to "6",
            binding.btn7 to "7",
            binding.btn8 to "8",
            binding.btn9 to "9"
        )

        for ((button, digit) in numberButtons) {
            button.setOnClickListener {
                if (justCalculated) {
                    currentInput.clear()
                    justCalculated = false
                }
                currentInput.append(digit)
                updateDisplay()
            }
        }

        binding.btnDot.setOnClickListener {
            if (justCalculated) {
                currentInput.clear()
                currentInput.append("0")
                justCalculated = false
            }
            if (!currentInput.contains('.')) {
                if (currentInput.isEmpty()) currentInput.append("0")
                currentInput.append('.')
            }
            updateDisplay()
        }
    }

    private fun setupOperatorButtons() {
        val operators = mapOf(
            binding.btnAdd to "+",
            binding.btnSubtract to "-",
            binding.btnMultiply to "×",
            binding.btnDivide to "÷"
        )

        for ((button, op) in operators) {
            button.setOnClickListener {
                handleOperator(op)
            }
        }
    }

    private fun setupSpecialButtons() {
        binding.btnEquals.setOnClickListener {
            calculate()
        }

        binding.btnClear.setOnClickListener {
            clearAll()
        }

        binding.btnToggleSign.setOnClickListener {
            toggleSign()
        }

        binding.btnPercent.setOnClickListener {
            applyPercent()
        }

        binding.btnBackspace.setOnClickListener {
            handleBackspace()
        }
    }

    private fun handleOperator(operator: String) {
        if (currentInput.isNotEmpty()) {
            if (firstOperand != null && pendingOperator != null) {
                calculate(keepOperator = true)
            } else {
                firstOperand = currentInput.toString().toDoubleOrNull()
                currentInput.clear()
            }
        }
        pendingOperator = operator
        justCalculated = false
        updateExpressionDisplay()
    }

    private fun calculate(keepOperator: Boolean = false) {
        val secondOperandStr = currentInput.toString()
        if (firstOperand == null || pendingOperator == null || secondOperandStr.isEmpty()) return

        val second = secondOperandStr.toDoubleOrNull() ?: return
        val first = firstOperand!!

        val result = when (pendingOperator) {
            "+" -> first + second
            "-" -> first - second
            "×" -> first * second
            "÷" -> if (second != 0.0) first / second else Double.NaN
            else -> return
        }

        val formatted = formatResult(result)
        currentInput.clear()
        currentInput.append(formatted)
        updateDisplay(showExpression = "${formatResult(first)} $pendingOperator ${formatResult(second)} =")

        if (keepOperator) {
            firstOperand = result
            currentInput.clear()
        } else {
            firstOperand = null
            pendingOperator = null
            justCalculated = true
        }
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN()) return "错误"
        if (value.isInfinite()) return if (value > 0) "无穷大" else "-无穷大"

        return try {
            val bd = BigDecimal(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
            val plain = bd.toPlainString()
            // Limit display to reasonable length
            if (plain.length > 12) {
                val formatted = String.format("%.6e", value)
                formatted
            } else {
                plain
            }
        } catch (e: Exception) {
            value.toString()
        }
    }

    private fun clearAll() {
        currentInput.clear()
        firstOperand = null
        pendingOperator = null
        justCalculated = false
        binding.tvExpression.text = ""
        binding.tvDisplay.text = "0"
    }

    private fun toggleSign() {
        if (currentInput.isEmpty() || currentInput.toString() == "0") return
        if (currentInput.startsWith('-')) {
            currentInput.deleteCharAt(0)
        } else {
            currentInput.insert(0, '-')
        }
        updateDisplay()
    }

    private fun applyPercent() {
        val value = currentInput.toString().toDoubleOrNull() ?: return
        val result = value / 100.0
        currentInput.clear()
        currentInput.append(formatResult(result))
        updateDisplay()
    }

    private fun handleBackspace() {
        if (justCalculated) {
            clearAll()
            return
        }
        if (currentInput.isNotEmpty()) {
            currentInput.deleteCharAt(currentInput.length - 1)
        }
        updateDisplay()
    }

    private fun updateDisplay(showExpression: String? = null) {
        binding.tvDisplay.text = if (currentInput.isEmpty()) "0" else currentInput.toString()
        if (showExpression != null) {
            binding.tvExpression.text = showExpression
        } else {
            updateExpressionDisplay()
        }
    }

    private fun updateExpressionDisplay() {
        if (firstOperand != null && pendingOperator != null) {
            binding.tvExpression.text = "${formatResult(firstOperand!!)} $pendingOperator"
        }
    }
}
