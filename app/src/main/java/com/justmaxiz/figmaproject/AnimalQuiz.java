package com.justmaxiz.figmaproject;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimalQuiz extends AppCompatActivity {

    private ImageView imageView;
    private EditText answerInput;
    private Button checkButton;
    private TextView resultText;

    private List<Question> questions = new ArrayList<>();
    private Question currentQuestion;
    private int currentIndex = 0;

    // Firebase
    private DatabaseReference questionsRef;
    private DatabaseReference usersRef;
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animal_quiz);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        userId = currentUser.getUid();

        if (userId == null) {
            Toast.makeText(this, "Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Инициализация UI
        imageView = findViewById(R.id.imageView);
        answerInput = findViewById(R.id.answerInput);
        checkButton = findViewById(R.id.checkButton);
        resultText = findViewById(R.id.resultText);


        questionsRef = FirebaseDatabase.getInstance().getReference("questions");
        usersRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        loadQuestionsFromFirebase();


        checkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswerAndLoadNext();
            }
        });

        // Регистрация broadcast-приёмника
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(pointsUpdateReceiver, new IntentFilter("POINTS_UPDATED"));
    }

    @Override
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(pointsUpdateReceiver);
        super.onDestroy();
    }

    private void loadQuestionsFromFirebase() {
        questionsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                questions.clear();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    Question question = childSnapshot.getValue(Question.class);
                    if (question != null) {
                        questions.add(question);
                    }
                }
                if (!questions.isEmpty()) {
                    loadNextQuestion();
                } else {
                    Toast.makeText(AnimalQuiz.this, "Нет вопросов в базе!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AnimalQuiz.this, "Ошибка загрузки: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadNextQuestion() {
        if (currentIndex >= questions.size()) {
            resultText.setText("Викторина завершена!");
            checkButton.setVisibility(View.GONE);
            return;
        }
        currentQuestion = questions.get(currentIndex);
        displayQuestion();
        answerInput.setText("");
        resultText.setText("");
        currentIndex++;
    }

    private void displayQuestion() {
        Picasso.get()
                .load(currentQuestion.getImageUrl())
                .into(new Target() {
                    @Override
                    public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                        imageView.setImageBitmap(bitmap);
                        imageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                        resultText.setText("Ошибка загрузки изображения. Проверьте интернет.");
                        resultText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
                    }

                    @Override
                    public void onPrepareLoad(Drawable placeHolderDrawable) {
                        // Ничего не делаем
                    }
                });
    }

    private void checkAnswerAndLoadNext() {
        String userAnswer = answerInput.getText().toString().trim().toLowerCase();
        String correctAnswer = currentQuestion.getCorrectAnswer().toLowerCase();
        boolean isCorrect = userAnswer.equals(correctAnswer);


        updateUserPoints(isCorrect);

        if (isCorrect) {
            resultText.setText("Правильно!");
            resultText.setTextColor(getResources().getColor(android.R.color.holo_green_light));
        } else {
            resultText.setText("Неверно. Правильный ответ: " + currentQuestion.getCorrectAnswer());
            resultText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
        }

        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadNextQuestion();
            }
        }, 1500);
    }

    private void updateUserPoints(boolean isCorrect) {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Integer currentPoints = snapshot.child("points").getValue(Integer.class);
                    int newPoints = (currentPoints != null) ? currentPoints : 0;
                    newPoints += isCorrect ? 5 : -2;
                    newPoints = Math.max(0, newPoints);

                    int finalNewPoints = newPoints;
                    usersRef.child("points").setValue(newPoints)
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        broadcastPointsUpdate(finalNewPoints);
                                    } else {
                                        Toast.makeText(AnimalQuiz.this, "Ошибка сохранения очков", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AnimalQuiz.this, "Ошибка чтения очков: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void broadcastPointsUpdate(int newPoints) {
        Intent intent = new Intent("POINTS_UPDATED");
        intent.putExtra("points", newPoints);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private final BroadcastReceiver pointsUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int newPoints = intent.getIntExtra("points", 0);
            Toast.makeText(context, "Очки обновлены: " + newPoints, Toast.LENGTH_SHORT).show();
        }
    };
}