package com.justmaxiz.figmaproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class OnBoardingSecondActivity extends AppCompatActivity {
    private TextView skipButton;
    private Button nextButton;
    private ImageView dot1;
    private ImageView dot2;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Включаем Edge‑to‑Edge режим
        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );

        // Устанавливаем макет
        setContentView(R.layout.activity_on_boarding_second);

        // Находим все элементы по ID
        skipButton = findViewById(R.id.skip);
        nextButton = findViewById(R.id.next);
        dot1 = (ImageView) findViewById(R.id.dot1);
        dot2 = (ImageView) findViewById(R.id.dot2);

        // Обработчик для кнопки "Skip"
        skipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OnBoardingSecondActivity.this, LanguageSelectActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
            }
        });

        // Обработчик для кнопки "Next"
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OnBoardingSecondActivity.this, OnBoardingThirdActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
            }
        });

        // Настройка индикаторов (точек)
       dot1.setBackgroundResource(R.drawable.dot_unselected);
       dot2.setBackgroundResource(R.drawable.dot_selected);
    }
}