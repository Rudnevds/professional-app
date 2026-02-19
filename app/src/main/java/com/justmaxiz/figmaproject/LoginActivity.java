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
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private EditText editEmail, editPassword;
    private Button btnConfirm;
    private TextView signup;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    private String name;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        setContentView(R.layout.activity_login);

        // Инициализация View
        toolbar = findViewById(R.id.toolbar);
        editEmail = findViewById(R.id.edit_email);
        editPassword = findViewById(R.id.edit_password);
        btnConfirm = findViewById(R.id.btnConfirm);
        signup = findViewById(R.id.signup);

        mAuth = FirebaseAuth.getInstance();

        usersRef = FirebaseDatabase.getInstance().getReference("users");

        // Настройка Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Login");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.backicon);
        }

        // Обработчик кнопки Login
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // Настройка кликабельного "Signup"
        setupSignupLink();

        // Проверка на авто-логин (если данные переданы из SignUpPassword)
        autoLoginIfDataAvailable();
    }

    private void autoLoginIfDataAvailable() {
        Intent intent = getIntent();
        String autoEmail = intent.getStringExtra("autoLoginEmail");
        String autoPassword = intent.getStringExtra("autoLoginPassword");

        if (!TextUtils.isEmpty(autoEmail) && !TextUtils.isEmpty(autoPassword)) {
            editEmail.setText(autoEmail);
            editPassword.setText(autoPassword);

            // Автоматически пытаемся войти
            loginUser();
        }
    }

    private void loginUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        // Валидация
        if (TextUtils.isEmpty(email)) {
            editEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            editPassword.setError("Password is required");
            return;
        }

        // Авторизация через Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                            FirebaseUser currentUser = mAuth.getCurrentUser();
                            DatabaseReference userRef = usersRef.child(currentUser.getUid());

                            // Проверяем, существует ли пользователь в базе
                            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    if (snapshot.exists()) {
                                        // Пользователь уже есть — НЕ меняем points
                                        // Обновляем только name (если нужно)
                                        String displayName = currentUser.getDisplayName();
                                        if (displayName != null && !displayName.isEmpty()) {
                                            userRef.child("name").setValue(displayName);
                                        }
                                    } else {
                                        // Новый пользователь — инициализируем
                                        userRef.child("name").setValue(
                                                currentUser.getDisplayName() != null
                                                        ? currentUser.getDisplayName()
                                                        : email
                                        );
                                        userRef.child("points").setValue(0);
                                    }

                                    // Переход на главный экран
                                    Intent mainIntent = new Intent(LoginActivity.this, MainMenuActivity.class);
                                    startActivity(mainIntent);
                                    finish();
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    Toast.makeText(LoginActivity.this,
                                            "Ошибка проверки пользователя: " + error.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            });

                        } else {
                            Exception exception = task.getException();
                            String errorMessage = (exception != null) ? exception.getMessage() : "Login failed";
                            Toast.makeText(LoginActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void setupSignupLink() {
        String fullText = "Not a member? Signup";
        SpannableString spannableString = new SpannableString(fullText);

        int signupStart = fullText.indexOf("Signup");
        int signupEnd = signupStart + "Signup".length();

        // Выделение "Signup" синим цветом
        spannableString.setSpan(
                new ForegroundColorSpan(ContextCompat.getColor(this, R.color.blue)),
                signupStart, signupEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Кликабельный span
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(LoginActivity.this, SignUpPersonal.class));
                finish(); // Закрываем LoginActivity при переходе к регистрации
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false); // Убираем подчёркивание
            }
        };

        spannableString.setSpan(clickableSpan, signupStart, signupEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        signup.setText(spannableString);
        signup.setMovementMethod(LinkMovementMethod.getInstance());
        signup.setHighlightColor(Color.TRANSPARENT); // Убираем выделение при клике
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