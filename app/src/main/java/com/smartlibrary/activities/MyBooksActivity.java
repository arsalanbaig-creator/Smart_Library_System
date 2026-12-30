package com.smartlibrary.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.smartlibrary.R;
import com.smartlibrary.adapters.IssuedBookAdapter;
import com.smartlibrary.database.DatabaseHelper;
import com.smartlibrary.models.IssuedBook;
import java.util.List;

public class MyBooksActivity extends AppCompatActivity implements IssuedBookAdapter.OnReturnClickListener {

    RecyclerView recyclerView;
    DatabaseHelper db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issued_books);

        userId = getIntent().getIntExtra("userId", -1);
        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerIssuedBooks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadMyBooks();
    }

    private void loadMyBooks() {
        List<IssuedBook> list = db.getIssuedBooksByUser(userId);
        recyclerView.setAdapter(new IssuedBookAdapter(this, list, true, this));
    }

    @Override
    public void onReturnClick(IssuedBook issuedBook) {
        db.returnBook(issuedBook.getIssueId(), issuedBook.getBookId());
        Toast.makeText(this, "Book returned successfully!", Toast.LENGTH_SHORT).show();
        loadMyBooks();
    }
}
