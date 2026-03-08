package com.example.calculator1;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.mozilla.javascript.Scriptable;

public class MainActivity extends AppCompatActivity {
 private TextView input,output;
private Button all_clear,clear;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
            input = findViewById(R.id.input);
            output=findViewById(R.id.output);
            all_clear=findViewById(R.id.AC);
            clear=findViewById(R.id.btn_c);

            all_clear.setOnClickListener(v -> {
                input.setText("");
                output.setText("");

            });

            clear.setOnClickListener(v -> {
                String text = input.getText().toString();
                if (!text.isEmpty()) {
                    input.setText(text.substring(0, text.length() - 1));
                }
            });


            findViewById(R.id.equal).setOnClickListener(v -> {
                String data = input.getText().toString();
                if (data.isEmpty()) return;

                // Replace display symbols with math operators for Rhino
                data = data.replace("÷", "/");
                data = data.replace("×", "*");

                org.mozilla.javascript.Context rhinoContext = org.mozilla.javascript.Context.enter();
                try {
                    rhinoContext.setOptimizationLevel(-1);
                    Scriptable scriptable = rhinoContext.initStandardObjects();
                    Object result = rhinoContext.evaluateString(scriptable, data, "javascript", 1, null);

                    String finalResult = org.mozilla.javascript.Context.toString(result);

                    if (finalResult.endsWith(".0")) {
                        finalResult = finalResult.substring(0, finalResult.length() - 2);
                    }
                    output.setText(finalResult);
                } catch (Exception e) {
                    output.setText("Error");
                } finally {
                    org.mozilla.javascript.Context.exit();
                }
            });

            int[] buttonIds = {
                    R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                    R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                    R.id.add, R.id.sub, R.id.multiply, R.id.plusminus ,R.id.div
            };

            View.OnClickListener numberClickListener = view -> {
                Button btn = (Button) view;
                String btnText = btn.getText().toString();
                String currentText = input.getText().toString();
                input.setText(String.format("%s%s", currentText, btnText));
            };

            for (int id : buttonIds) {
                View button = findViewById(id);
                if (button != null) {
                    button.setOnClickListener(numberClickListener);
                }
            }
    }
    }