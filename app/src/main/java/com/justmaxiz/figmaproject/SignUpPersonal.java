package com.justmaxiz.figmaproject;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

public class SignUpPersonal extends AppCompatActivity {

    private EditText editFirstName, editLastName, editEmail;
    private Button btnConfirm;
    private TextView login;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge‑to‑Edge
        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        setContentView(R.layout.sign_up_personal);

        // Инициализация View
        editFirstName = findViewById(R.id.edit_first_name);
        editLastName = findViewById(R.id.edit_last_name);
        editEmail = findViewById(R.id.edit_email);
        btnConfirm = findViewById(R.id.btnConfirm);
        login = findViewById(R.id.login);
        toolbar = findViewById(R.id.toolbar);

        // Настройка Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Signup");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.backicon);
        }

        // Обработчик кнопки "Continue"
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String firstName = editFirstName.getText().toString().trim();
                String lastName = editLastName.getText().toString().trim();
                String email = editEmail.getText().toString().trim();

                // Валидация
                if (TextUtils.isEmpty(firstName)) {
                    editFirstName.setError("First name is required");
                    return;
                }
                if (TextUtils.isEmpty(lastName)) {
                    editLastName.setError("Last name is required");
                    return;
                }
                if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    editEmail.setError("Valid email is required");
                    return;
                }

                // Переход на второй экран с передачей данных
                Intent intent = new Intent(SignUpPersonal.this, SignUpPassword.class);
                intent.putExtra("firstName", firstName);
                intent.putExtra("lastName", lastName);
                intent.putExtra("email", email);
                startActivity(intent);
            }
        });

        // Текст "Already you member? Login" с кликабельным "Login"
        setupLoginLink();
    }

    private void setupLoginLink() {
        String fullText = "Already you member? Login";
        SpannableString spannableString = new SpannableString(fullText);

        int loginStart = fullText.indexOf("Login");
        int loginEnd = loginStart + "Login".length();

        spannableString.setSpan(
                new ForegroundColorSpan(ContextCompat.getColor(this, R.color.blue)),
                loginStart, loginEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(SignUpPersonal.this, LoginActivity.class));
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
            }
        };

        spannableString.setSpan(clickableSpan, loginStart, loginEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        login.setText(spannableString);
        login.setMovementMethod(LinkMovementMethod.getInstance());
        login.setHighlightColor(Color.TRANSPARENT);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}