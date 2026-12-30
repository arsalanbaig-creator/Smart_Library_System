package com.smartlibrary.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.smartlibrary.R;
import com.smartlibrary.database.DatabaseHelper;

public class AdminDashboardActivity extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = new DatabaseHelper(this);
        updateStats();

        findViewById(R.id.btnManageBooks).setOnClickListener(v -> {
            Intent i = new Intent(this, BookListActivity.class);
            i.putExtra("mode", "admin");
            startActivity(i);
        });

        findViewById(R.id.btnIssuedBooks).setOnClickListener(v ->
                startActivity(new Intent(this, IssuedBooksActivity.class)));

        findViewById(R.id.btnManageUsers).setOnClickListener(v ->
                startActivity(new Intent(this, ManageUsersActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats();
    }

    private void updateStats() {
        ((TextView) findViewById(R.id.tvTotalBooks)).setText(String.valueOf(db.getTotalBooks()));
        ((TextView) findViewById(R.id.tvIssuedCount)).setText(String.valueOf(db.getTotalIssuedBooks()));
        ((TextView) findViewById(R.id.tvStudentCount)).setText(String.valueOf(db.getTotalStudents()));
    }
}
