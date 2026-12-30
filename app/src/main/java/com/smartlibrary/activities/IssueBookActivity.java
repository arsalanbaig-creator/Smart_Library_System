package com.smartlibrary.activities;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.smartlibrary.R;
import com.smartlibrary.database.DatabaseHelper;
import java.text.SimpleDateFormat;
import java.util.*;

public class IssueBookActivity extends AppCompatActivity {

    DatabaseHelper db;
    int bookId, userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_book);

        db = new DatabaseHelper(this);
        bookId = getIntent().getIntExtra("bookId", -1);
        userId = getIntent().getIntExtra("userId", -1);
        String bookTitle = getIntent().getStringExtra("bookTitle");

        TextView tvBookTitle = findViewById(R.id.tvBookTitle);
        TextView tvIssueDate = findViewById(R.id.tvIssueDate);
        TextView tvReturnDate = findViewById(R.id.tvReturnDate);
        Button btnConfirm = findViewById(R.id.btnConfirmIssue);

        tvBookTitle.setText("Book: " + bookTitle);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String today = sdf.format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        String returnDate = sdf.format(cal.getTime());

        tvIssueDate.setText("Issue Date: " + today);
        tvReturnDate.setText("Return Date: " + returnDate);

        btnConfirm.setOnClickListener(v -> {
            long result = db.issueBook(userId, bookId, today, returnDate);
            if (result != -1) {
                Toast.makeText(this, "Book issued successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to issue book", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
