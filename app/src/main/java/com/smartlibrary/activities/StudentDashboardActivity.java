package com.smartlibrary.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.smartlibrary.R;

public class StudentDashboardActivity extends AppCompatActivity {

    int userId;
    String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        userId = getIntent().getIntExtra("userId", -1);
        userName = getIntent().getStringExtra("userName");

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Welcome, " + userName + "!");

        findViewById(R.id.btnSearchBooks).setOnClickListener(v -> {
            Intent i = new Intent(this, BookListActivity.class);
            i.putExtra("userId", userId);
            i.putExtra("mode", "student");
            startActivity(i);
        });

        findViewById(R.id.btnMyBooks).setOnClickListener(v -> {
            Intent i = new Intent(this, MyBooksActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                Toast.makeText(this, "Name: " + userName, Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
