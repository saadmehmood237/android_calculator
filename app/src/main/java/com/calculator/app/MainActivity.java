package com.calculator.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvDisplay;

    private final StringBuilder currentInput = new StringBuilder("0");
    private double firstOperand = 0;
    private String pendingOperator = null;
    private boolean waitingForSecondOperand = false;
    private boolean isError = false;
    private boolean resetInputOnNextDigit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.background));

        tvDisplay = findViewById(R.id.tv_display);

        int[] buttonIds = {
                R.id.btn_ac,
                R.id.btn_c,
                R.id.btn_sign_toggle,
                R.id.btn_percent,
                R.id.btn_7,
                R.id.btn_8,
                R.id.btn_9,
                R.id.btn_divide,
                R.id.btn_4,
                R.id.btn_5,
                R.id.btn_6,
                R.id.btn_multiply,
                R.id.btn_1,
                R.id.btn_2,
                R.id.btn_3,
                R.id.btn_subtract,
                R.id.btn_0,
                R.id.btn_decimal,
                R.id.btn_add,
                R.id.btn_equals
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }

        updateDisplay();
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();

        if (id == R.id.btn_ac) {
            onAllClearPressed();
        } else if (id == R.id.btn_c) {
            onClearPressed();
        } else if (id == R.id.btn_sign_toggle) {
            onSignTogglePressed();
        } else if (id == R.id.btn_percent) {
            onPercentPressed();
        } else if (id == R.id.btn_decimal) {
            onDecimalPressed();
        } else if (id == R.id.btn_equals) {
            onEqualsPressed();
        } else if (id == R.id.btn_add) {
            onOperatorPressed("+");
        } else if (id == R.id.btn_subtract) {
            onOperatorPressed("-");
        } else if (id == R.id.btn_multiply) {
            onOperatorPressed("×");
        } else if (id == R.id.btn_divide) {
            onOperatorPressed("÷");
        } else if (id == R.id.btn_0) {
            onDigitPressed("0");
        } else if (id == R.id.btn_1) {
            onDigitPressed("1");
        } else if (id == R.id.btn_2) {
            onDigitPressed("2");
        } else if (id == R.id.btn_3) {
            onDigitPressed("3");
        } else if (id == R.id.btn_4) {
            onDigitPressed("4");
        } else if (id == R.id.btn_5) {
            onDigitPressed("5");
        } else if (id == R.id.btn_6) {
            onDigitPressed("6");
        } else if (id == R.id.btn_7) {
            onDigitPressed("7");
        } else if (id == R.id.btn_8) {
            onDigitPressed("8");
        } else if (id == R.id.btn_9) {
            onDigitPressed("9");
        }
    }

    private void onDigitPressed(String digit) {
        if (isError) {
            resetAll();
        }

        if (resetInputOnNextDigit) {
            currentInput.setLength(0);
            currentInput.append(digit);
            resetInputOnNextDigit = false;
            waitingForSecondOperand = false;
            updateDisplay();
            return;
        }

        if (waitingForSecondOperand) {
            currentInput.setLength(0);
            currentInput.append(digit);
            waitingForSecondOperand = false;
        } else if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && !digit.equals("0")) {
            currentInput.setLength(0);
            currentInput.append(digit);
        } else if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && digit.equals("0")) {
            // keep single zero
        } else {
            currentInput.append(digit);
        }

        updateDisplay();
    }

    private void onOperatorPressed(String operator) {
        if (isError) {
            return;
        }

        resetInputOnNextDigit = false;
        double currentValue = parseCurrentInput();

        if (waitingForSecondOperand && pendingOperator != null) {
            pendingOperator = operator;
            return;
        }

        if (pendingOperator != null && !waitingForSecondOperand) {
            if (calculateResult()) {
                return;
            }
            currentValue = parseCurrentInput();
        }

        firstOperand = currentValue;
        pendingOperator = operator;
        waitingForSecondOperand = true;
        updateDisplay();
    }

    private void onEqualsPressed() {
        if (isError || pendingOperator == null) {
            return;
        }

        if (waitingForSecondOperand) {
            return;
        }

        if (calculateResult()) {
            return;
        }

        resetInputOnNextDigit = true;
        updateDisplay();
    }

    private void onAllClearPressed() {
        resetAll();
        updateDisplay();
    }

    private void onClearPressed() {
        if (isError) {
            resetAll();
        } else {
            currentInput.setLength(0);
            currentInput.append("0");
        }
        updateDisplay();
    }

    private void onDecimalPressed() {
        if (isError) {
            resetAll();
        }

        if (waitingForSecondOperand) {
            currentInput.setLength(0);
            currentInput.append("0.");
            waitingForSecondOperand = false;
        } else if (currentInput.indexOf(".") < 0) {
            currentInput.append(".");
        }

        updateDisplay();
    }

    private void onPercentPressed() {
        if (isError) {
            return;
        }

        double value = parseCurrentInput() / 100.0;
        setCurrentInputFromValue(value);
        waitingForSecondOperand = false;
        updateDisplay();
    }

    private void onSignTogglePressed() {
        if (isError) {
            return;
        }

        if (currentInput.length() == 0 || currentInput.toString().equals("0")) {
            return;
        }

        if (currentInput.charAt(0) == '-') {
            currentInput.deleteCharAt(0);
            if (currentInput.length() == 0 || currentInput.toString().equals("")) {
                currentInput.append("0");
            }
        } else {
            currentInput.insert(0, '-');
        }

        updateDisplay();
    }

    private boolean calculateResult() {
        double secondOperand = parseCurrentInput();
        double result;

        try {
            switch (pendingOperator) {
                case "+":
                    result = firstOperand + secondOperand;
                    break;
                case "-":
                    result = firstOperand - secondOperand;
                    break;
                case "×":
                    result = firstOperand * secondOperand;
                    break;
                case "÷":
                    if (secondOperand == 0) {
                        showError();
                        return true;
                    }
                    result = firstOperand / secondOperand;
                    break;
                default:
                    return false;
            }
        } catch (Exception e) {
            showError();
            return true;
        }

        setCurrentInputFromValue(result);
        firstOperand = result;
        pendingOperator = null;
        waitingForSecondOperand = false;
        return false;
    }

    private void showError() {
        isError = true;
        pendingOperator = null;
        waitingForSecondOperand = false;
        tvDisplay.setText(R.string.error);
    }

    private void resetAll() {
        currentInput.setLength(0);
        currentInput.append("0");
        firstOperand = 0;
        pendingOperator = null;
        waitingForSecondOperand = false;
        isError = false;
        resetInputOnNextDigit = false;
    }

    private double parseCurrentInput() {
        try {
            return Double.parseDouble(currentInput.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void setCurrentInputFromValue(double value) {
        currentInput.setLength(0);
        currentInput.append(formatResult(value));
    }

    private void updateDisplay() {
        if (isError) {
            return;
        }
        tvDisplay.setText(currentInput.toString());
    }

    private String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return getString(R.string.error);
        }

        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat format;

        if (Math.abs(value) >= 1_000_000_000_000L || (Math.abs(value) < 0.0000001 && value != 0)) {
            format = new DecimalFormat("0.####E0", symbols);
        } else {
            format = new DecimalFormat("#,##0.##########", symbols);
            format.setMaximumFractionDigits(10);
        }

        String text = format.format(value);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text;
    }
}
