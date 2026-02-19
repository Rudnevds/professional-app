package com.justmaxiz.figmaproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;



import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


public class LanguageSelectActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private RadioGroup languageGroup;
    private RadioButton btnEnglish, btnRus, btnBelarus, btnChina, btnKazakh;
    private View btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge‑to‑Edge режим
        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );

        setContentView(R.layout.activity_language_select); // Ваш XML‑макет

        // Находим все элементы по ID
        toolbar = findViewById(R.id.toolbar);
        languageGroup = findViewById(R.id.languageGroup);
        btnEnglish = findViewById(R.id.btnEnglish);
        btnRus = findViewById(R.id.btnRus);
        btnBelarus = findViewById(R.id.btnBelarus);
        btnChina = findViewById(R.id.btnChina);
        btnKazakh = findViewById(R.id.btnKazakh);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Настройка Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Language select");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.backicon);
        }

        // Обработчик кнопки подтверждения
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedId = languageGroup.getCheckedRadioButtonId();

                if (selectedId != -1) {
                    String language;

                    // Замена switch-case на if-else
                    if (selectedId == R.id.btnEnglish) {
                        language = "en";
                    } else if (selectedId == R.id.btnRus) {
                        language = "ru";
                    } else if (selectedId == R.id.btnBelarus) {
                        language = "be";
                    } else if (selectedId == R.id.btnChina) {
                        language = "zh";
                    } else if (selectedId == R.id.btnKazakh) {
                        language = "kk";
                    } else {
                        // Резервный вариант (по умолчанию)
                        language = "en";
                    }

                    Intent intent = new Intent(LanguageSelectActivity.this, LoginActivity.class);
                    intent.putExtra("SELECTED_LANGUAGE", language);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(LanguageSelectActivity.this, "Choose language", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Обработка нажатия на кнопку "Up" (стрелка назад)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Закрываем активность
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}