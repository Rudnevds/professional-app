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
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignUpPassword extends AppCompatActivity {

    private EditText editPassword, editConfirmPassword;
    private CheckBox checkboxPolicy;
    private Button btnConfirm;
    private TextView login;
    private Toolbar toolbar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge‑to‑Edge
        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        setContentView(R.layout.sign_up_password);

        // Инициализация View
        editPassword = findViewById(R.id.edit_password);
        editConfirmPassword = findViewById(R.id.edit_confirm_password);
        checkboxPolicy = findViewById(R.id.checkbox_policy);
        btnConfirm = findViewById(R.id.btnConfirm);
        login = findViewById(R.id.login);
        toolbar = findViewById(R.id.toolbar);

        mAuth = FirebaseAuth.getInstance();

        // Настройка Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Signup");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.backicon);
        }

        // Обработчик кнопки "Continue"
        btnConfirm.setOnClickListener(v -> registerUser());

        // Текст "Already you member? Login"
        setupLoginLink();
    }

    private void registerUser() {
        // Получение данных с предыдущего экрана
        String email = getIntent().getStringExtra("email");
        String firstName = getIntent().getStringExtra("firstName");
        String lastName = getIntent().getStringExtra("lastName");

        String password = editPassword.getText().toString().trim();
        String confirmPassword = editConfirmPassword.getText().toString().trim();

        // Валидация
        if (!checkboxPolicy.isChecked()) {
            Toast.makeText(this, "Please accept the Terms and Conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            editPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            editConfirmPassword.setError("Passwords do not match");
            return;
        }
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Регистрация прошла успешно
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null) {
                            // Можно дополнительно обновить профиль пользователя
                            updateUserProfile(firstName, lastName);

                            // Передаём данные в LoginActivity для автоматической авторизации
                            Intent loginIntent = new Intent(SignUpPassword.this, LoginActivity.class);
                            loginIntent.putExtra("autoLoginEmail", email);
                            loginIntent.putExtra("autoLoginPassword", password);
                            startActivity(loginIntent);
                            finish();

                            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                            // Переход в главное Activity (например, MainActivity)
                            Intent intent = new Intent(SignUpPassword.this, LoginActivity.class);
                            startActivity(intent);
                            finish(); // Закрываем экран регистрации
                        }
                    } else {
                        // Ошибка регистрации
                        Exception exception = task.getException();
                        String errorMessage = (exception != null) ? exception.getMessage() : "Registration failed";
                        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateUserProfile(String firstName, String lastName) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            // Создаём объект профиля
            com.google.firebase.auth.UserProfileChangeRequest profileUpdates =
                    new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(firstName + " " + lastName)
                            .build();

            // Применяем изменения
            user.updateProfile(profileUpdates)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()) {
                            Log.w("SignUpPassword", "Failed to update profile: " + task.getException());
                        }
                    });
        }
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
                startActivity(new Intent(SignUpPassword.this, LoginActivity.class));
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