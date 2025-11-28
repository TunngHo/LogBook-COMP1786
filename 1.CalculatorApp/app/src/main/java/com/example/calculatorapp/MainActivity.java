package com.example.calculatorapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    private TextView tvOutput;
    private String expression = "";
    private String currentInput = "";
    private BigDecimal operand = null;
    private String pendingOp = null;
    private boolean justCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvOutput = findViewById(R.id.tvOutput);

        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : digitIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> appendDigit(btn.getText().toString()));
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> appendDot());
        findViewById(R.id.btnAdd).setOnClickListener(v -> applyOperator("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> applyOperator("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> applyOperator("×"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> applyOperator("÷"));
        findViewById(R.id.btnPercent).setOnClickListener(v -> applyPercent());
        findViewById(R.id.btnC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnBack).setOnClickListener(v -> backspace());
        findViewById(R.id.btnEq).setOnClickListener(v -> calculateResult());

        updateDisplay();
    }

    private void appendDigit(String d) {
        if (justCalculated) {
            expression = "";
            currentInput = "";
            operand = null;
            pendingOp = null;
            justCalculated = false;
        }

        currentInput += d;
        expression += d;
        updateDisplay();
    }

    private void appendDot() {
        if (currentInput.contains(".")) return;
        if (currentInput.isEmpty()) currentInput = "0";
        currentInput += ".";
        expression += ".";
        updateDisplay();
    }

    private void applyOperator(String opSymbol) {
        try {
            if (expression.isEmpty() && operand == null) return;

            if (justCalculated) {
                expression = stripTrailingZeros(operand);
                justCalculated = false;
            }

            if (!currentInput.isEmpty()) {
                BigDecimal value = new BigDecimal(currentInput);
                if (operand == null) operand = value;
                else if (pendingOp != null) operand = compute(operand, value, pendingOp);
            }

            pendingOp = convertSymbolToOperator(opSymbol);
            currentInput = "";
            expression += opSymbol;
            updateDisplay();
        } catch (Exception e) {
            showError();
        }
    }

    private void applyPercent() {
        try {
            if (!currentInput.isEmpty()) {
                BigDecimal value = new BigDecimal(currentInput)
                        .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
                currentInput = stripTrailingZeros(value);
                expression = expression.substring(0, expression.length() - 1) + currentInput;
            } else if (operand != null) {
                operand = operand.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
            }
            updateDisplay();
        } catch (Exception e) {
            showError();
        }
    }

    private void calculateResult() {
        try {
            if (pendingOp == null) return;
            BigDecimal right = currentInput.isEmpty() ?
                    (operand != null ? operand : BigDecimal.ZERO)
                    : new BigDecimal(currentInput);

            if (operand == null) operand = BigDecimal.ZERO;
            BigDecimal result = compute(operand, right, pendingOp);

            expression += "=" + stripTrailingZeros(result);
            operand = result;
            pendingOp = null;
            currentInput = "";
            justCalculated = true;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError();
        } catch (Exception e) {
            showError();
        }
    }

    private BigDecimal compute(BigDecimal left, BigDecimal right, String op) {
        switch (op) {
            case "+":
                return left.add(right);
            case "-":
                return left.subtract(right);
            case "*":
                return left.multiply(right);
            case "/":
                if (right.compareTo(BigDecimal.ZERO) == 0)
                    throw new ArithmeticException("Division by zero");
                return left.divide(right, 10, RoundingMode.HALF_UP);
            default:
                return right;
        }
    }

    private String convertSymbolToOperator(String symbol) {
        switch (symbol) {
            case "×": return "*";
            case "÷": return "/";
            default: return symbol;
        }
    }

    private void clearAll() {
        expression = "";
        currentInput = "";
        operand = null;
        pendingOp = null;
        justCalculated = false;
        updateDisplay();
    }

    private void backspace() {
        if (!expression.isEmpty()) {
            expression = expression.substring(0, expression.length() - 1);
        }
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }
        updateDisplay();
    }

    private void updateDisplay() {
        if (expression.isEmpty()) {
            tvOutput.setText("0");
        } else {
            tvOutput.setText(expression);
        }
    }

    private String stripTrailingZeros(BigDecimal b) {
        BigDecimal n = b.stripTrailingZeros();
        return n.scale() <= 0 ? n.toPlainString() : n.toPlainString();
    }

    private void showError() {
        tvOutput.setText("Error");
        expression = "";
        currentInput = "";
        operand = null;
        pendingOp = null;
        justCalculated = false;
    }
}
