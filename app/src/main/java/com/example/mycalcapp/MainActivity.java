package com.example.mycalcapp;

import android.content.Intent;
import android.util.Log;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private EditText etInput;
    private TextView tvResult;
    private Switch switchTheme;
    private double memoryValue = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnHistory = findViewById(R.id.btn_history);
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        etInput = findViewById(R.id.et_input);
        tvResult = findViewById(R.id.tv_result);
        switchTheme = findViewById(R.id.switchTheme);

        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        setupButtons();

        Button btnMC = findViewById(R.id.btn_mc);
        Button btnMR = findViewById(R.id.btn_mr);
        Button btnMPlus = findViewById(R.id.btn_mplus);
        Button btnMMinus = findViewById(R.id.btn_mminus);

        btnMC.setOnClickListener(v -> {
            memoryValue = 0.0;
            Toast.makeText(this, "Xotira tozalandi", Toast.LENGTH_SHORT).show();
        });

        btnMR.setOnClickListener(v -> etInput.setText(String.valueOf(memoryValue)));

        btnMPlus.setOnClickListener(v -> {
            try {
                double current = Double.parseDouble(etInput.getText().toString());
                memoryValue += current;
                Toast.makeText(this, "Xotiraga qo'shildi", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Noto‘g‘ri son", Toast.LENGTH_SHORT).show();
            }
        });

        btnMMinus.setOnClickListener(v -> {
            try {
                double current = Double.parseDouble(etInput.getText().toString());
                memoryValue -= current;
                Toast.makeText(this, "Xotiradan ayirildi", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Noto‘g‘ri son", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtons() {
        GridLayout gridLayout = findViewById(R.id.gridLayout);

        for (int i = 0; i < gridLayout.getChildCount(); i++) {
            View view = gridLayout.getChildAt(i);
            if (view instanceof Button) {
                Button button = (Button) view;
                button.setOnClickListener(v -> onCalculatorButtonClick(button));
            }
        }
    }

    private double calculateGeometricMean(String input) throws Exception {
        input = input.replaceAll("[^0-9.,\\s]", "").replaceAll("\\s+", "");
        String[] parts = input.split("[,\\s]+");
        if (parts.length == 0) throw new Exception("No input");

        double product = 1.0;
        int count = 0;

        for (String part : parts) {
            if (!part.isEmpty()) {
                double num = Double.parseDouble(part);
                if (num <= 0) throw new Exception("Son > 0 bo'lishi kerak");
                product *= num;
                count++;
            }
        }

        return Math.pow(product, 1.0 / count);
    }


    private void onCalculatorButtonClick(Button button) {
        String buttonText = button.getText().toString();
        if (buttonText.equals("geo")) {
            String inputText = etInput.getText().toString();
            try {
                double result = calculateGeometricMean(inputText);
                tvResult.setText(String.valueOf(result));
                saveToHistory(inputText + " geo = " + result);
            } catch (Exception e) {
                tvResult.setText("Xato");
            }
            return;  // bu tugma uchun boshqa amal qilmaymiz
        }

        switch (buttonText) {
            case "=":
                String inputText = etInput.getText().toString();
                tvResult.setText(calculateResult(inputText));
                break;
            case "C":
                etInput.setText("");
                tvResult.setText("");
                break;
            case "⌫":
                String current = etInput.getText().toString();
                if (current.length() > 0) {
                    etInput.setText(current.substring(0, current.length() - 1));
                }
                break;
            default:
                etInput.append(buttonText);
                break;
        }
    }

    private void saveToHistory(String entry) {
        SharedPreferences preferences = getSharedPreferences("calc_history", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        Set<String> historySet = preferences.getStringSet("history", new HashSet<>());

        historySet.add(entry);

        if (historySet.size() > 50) {
            historySet.remove(historySet.iterator().next());
        }

        editor.putStringSet("history", historySet);
        editor.apply();
    }
    private String replaceGeoFunctions(String input) {
        Pattern pattern = Pattern.compile("geo\\(([^()]+)\\)");
        Matcher matcher = pattern.matcher(input);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String argsStr = matcher.group(1);
            if (argsStr == null || argsStr.trim().isEmpty()) continue; // xavfsizlik uchun
            String[] args = argsStr.split(",");
            int count = args.length;
            String newFunc = "geo" + count + "(" + argsStr.trim() + ")";
            matcher.appendReplacement(sb, newFunc);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }



    private String calculateResult(String input) {
        try {
            Log.d("DEBUG", "Input before geo replacement: " + input);

            input = replaceGeoFunctions(input); // geo(1,4,8) ni geo3(1,4,8) ga aylantiradi

            Log.d("DEBUG", "Input after geo replacement: " + input);

            input = input.replace("π", String.valueOf(Math.PI))
                    .replace("e", String.valueOf(Math.E))
                    .replace("x²", "^2")
                    .replace("x³", "^3")
                    .replace("√", "sqrt")
                    .replace("ln", "log")
                    .replace("×", "*")
                    .replace("%", "/100")
                    .replace("x", "*");

            input = replaceFactorials(input); // 👈 Faktoriallarni tanib olish

            Function avg2 = new Function("avg2", 2) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1]) / 2;
                }
            };

            Function avg3 = new Function("avg3", 3) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2]) / 3;
                }
            };

            Function avg4 = new Function("avg4", 4) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3]) / 4;
                }
            };
            Function avg5 = new Function("avg5", 5) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4]) / 5;
                }
            };
            Function avg6 = new Function("avg6", 6) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4] + args[5]) / 6;
                }
            };
            Function avg7 = new Function("avg7", 7) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4] + args[5] + args[6]) / 7;
                }
            };

            Function avg8 = new Function("avg8", 8) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4] + args[5] + args[6] + args[7]) / 8;
                }
            };

            Function avg9 = new Function("avg9", 9) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4] + args[5] + args[6] + args[7] + args[8]) / 9;
                }
            };

            Function avg10 = new Function("avg10", 10) {
                @Override
                public double apply(double... args) {
                    return (args[0] + args[1] + args[2] + args[3] + args[4] + args[5] + args[6] + args[7] + args[8] + args[9]) / 10;
                }
            };


            Function factorial = new Function("fact", 1) {
                @Override
                public double apply(double... args) {
                    int n = (int) args[0];
                    if (n < 0) throw new IllegalArgumentException("Faktorial musbat bo'lishi kerak.");
                    double result = 1;
                    for (int i = 1; i <= n; i++) result *= i;
                    return result;
                }
            };
            Function rnd = new Function("rnd", 1) {
                @Override
                public double apply(double... args) {
                    return Math.round(args[0]);
                }
            };

            Function sin = new Function("sin", 1) {
                @Override
                public double apply(double... args) {
                    return Math.sin(Math.toRadians(args[0]));
                }
            };

            Function cos = new Function("cos", 1) {
                @Override
                public double apply(double... args) {
                    return Math.cos(Math.toRadians(args[0]));
                }
            };

            Function tan = new Function("tan", 1) {
                @Override
                public double apply(double... args) {
                    return Math.tan(Math.toRadians(args[0]));
                }
            };

            Function geo2 = new Function("geo2", 2) {
                @Override
                public double apply(double... args) {
                    return Math.pow(args[0] * args[1], 1.0 / 2);
                }
            };

            Function geo3 = new Function("geo3", 3) {
                @Override
                public double apply(double... args) {
                    return Math.pow(args[0] * args[1] * args[2], 1.0 / 3);
                }
            };

            Function geo4 = new Function("geo4", 4) {
                @Override
                public double apply(double... args) {
                    return Math.pow(args[0] * args[1] * args[2] * args[3], 1.0 / 4);
                }
            };

// Xohlaganingizcha davom ettirishingiz mumkin



            Expression expression = new ExpressionBuilder(input)
                    .functions(sin, cos, tan,rnd, factorial,avg2,avg3,avg4,avg5,avg6,avg7,avg8,avg9,avg10,geo2,geo3,geo4)
                    .build();

            double result = expression.evaluate();

            saveToHistory(input + " = " + result);

            return String.valueOf(result);

        } catch (Exception e) {
            return "Xato";
        }
    }

    // 👇 Faktorial belgilarini aniqlab almashtiruvchi yordamchi funksiya
    private String replaceFactorials(String expr) {
        Pattern pattern = Pattern.compile("(\\d+)!"); // 5!, 10!, va hokazo
        Matcher matcher = pattern.matcher(expr);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String num = matcher.group(1);
            matcher.appendReplacement(sb, "fact(" + num + ")");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
