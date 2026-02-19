package com.justmaxiz.figmaproject;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainMenuActivity extends AppCompatActivity {


    private TextView tvHello, tvTopName1, tvTopName2, tvTopName3, tvTopPoints1, tvTopPoints2, tvTopPoints3;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private BroadcastReceiver pointsUpdateReceiver;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        View emojiCardButton1 = findViewById(R.id.bear);

        tvHello = findViewById(R.id.tvhello);
        tvTopName1 = findViewById(R.id.tvtopname1);
        tvTopName2 = findViewById(R.id.tvtopname2);
        tvTopName3 = findViewById(R.id.tvtopname3);
        tvTopPoints1 = findViewById(R.id.tvtoppoints1);
        tvTopPoints2 = findViewById(R.id.tvtoppoints2);
        tvTopPoints3 = findViewById(R.id.tvtoppoints3);


        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        emojiCardButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainMenuActivity.this, AnimalQuiz.class);
                startActivity(intent);
            }
        });

        updateUserName();
        loadTopUsers();


        pointsUpdateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                loadTopUsers();  // Перезагружаем лидерборд при изменении очков
            }
        };
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(pointsUpdateReceiver, new IntentFilter("POINTS_UPDATED"));
    }

    @Override
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(pointsUpdateReceiver);
        super.onDestroy();
    }

    private void updateUserName() {
        String currentUser = mAuth.getCurrentUser().getDisplayName();
        if (currentUser != null && !currentUser.isEmpty()) {
            tvHello.setText("Hello, " + currentUser);
        } else {
            // Если имя не задано, используем email или дефолтное
            String email = mAuth.getCurrentUser().getEmail();
            String name = email != null ? email.split("@")[0] : "User";
            tvHello.setText("Hello, " + name);
        }
    }

    private void loadTopUsers() {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<User> users = new ArrayList<>();


                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null) {
                        users.add(user);
                    }
                }

                // Сортируем по убыванию очков
                Collections.sort(users, new Comparator<User>() {
                    @Override
                    public int compare(User u1, User u2) {
                        return Integer.compare(u2.getPoints(), u1.getPoints());
                    }
                });

                // Заполняем топ‑3
                updateTopUserViews(users);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainMenuActivity.this,
                        "Ошибка загрузки лидерборда: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTopUserViews(List<User> users) {
        for (int i = 0; i < 3; i++) {
            TextView nameView = null;
            TextView pointsView = null;

            switch (i) {
                case 0:
                    nameView = tvTopName1;
                    pointsView = tvTopPoints1;
                    break;
                case 1:
                    nameView = tvTopName2;
                    pointsView = tvTopPoints2;
                    break;
                case 2:
                    nameView = tvTopName3;
                    pointsView = tvTopPoints3;
                    break;
            }

            if (i < users.size()) {
                nameView.setText(users.get(i).getName());
                pointsView.setText(String.valueOf(users.get(i).getPoints()) + " points");
            } else {
                nameView.setText("-");
                pointsView.setText("-");
            }
        }
    }
}