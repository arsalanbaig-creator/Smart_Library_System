package com.smartlibrary.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.smartlibrary.R;
import com.smartlibrary.adapters.BookAdapter;
import com.smartlibrary.database.DatabaseHelper;
import com.smartlibrary.models.Book;
import java.util.List;

public class BookListActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    RecyclerView recyclerView;
    BookAdapter adapter;
    DatabaseHelper db;
    List<Book> bookList;
    String mode;
    int userId;
    EditText etSearch;
    Button btnAddBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_list);

        mode = getIntent().getStringExtra("mode");
        userId = getIntent().getIntExtra("userId", -1);
        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerBooks);
        etSearch = findViewById(R.id.etSearch);
        btnAddBook = findViewById(R.id.btnAddBook);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadBooks();

        if ("admin".equals(mode)) {
            btnAddBook.setVisibility(View.VISIBLE);
            btnAddBook.setOnClickListener(v -> showAddEditDialog(null));
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                bookList = db.searchBooks(s.toString());
                adapter.updateList(bookList);
            }
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList = db.getAllBooks();
        adapter = new BookAdapter(this, bookList, mode, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onIssueClick(Book book) {
        if (!book.isAvailable()) {
            Toast.makeText(this, "Book not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(this, IssueBookActivity.class);
        i.putExtra("bookId", book.getBookId());
        i.putExtra("bookTitle", book.getTitle());
        i.putExtra("userId", userId);
        startActivity(i);
    }

    @Override
    public void onEditClick(Book book) {
        showAddEditDialog(book);
    }

    @Override
    public void onDeleteClick(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteBook(book.getBookId());
                    loadBooks();
                    Toast.makeText(this, "Book deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddEditDialog(Book book) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_book, null);
        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAuthor = view.findViewById(R.id.etAuthor);
        EditText etCategory = view.findViewById(R.id.etCategory);
        EditText etQty = view.findViewById(R.id.etQuantity);

        if (book != null) {
            etTitle.setText(book.getTitle());
            etAuthor.setText(book.getAuthor());
            etCategory.setText(book.getCategory());
            etQty.setText(String.valueOf(book.getQuantity()));
        }

        new AlertDialog.Builder(this)
                .setTitle(book == null ? "Add Book" : "Edit Book")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String author = etAuthor.getText().toString().trim();
                    String cat = etCategory.getText().toString().trim();
                    String qtyStr = etQty.getText().toString().trim();

                    if (title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
                        Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int qty = Integer.parseInt(qtyStr);
                    if (book == null) {
                        db.addBook(title, author, cat, qty);
                        Toast.makeText(this, "Book added!", Toast.LENGTH_SHORT).show();
                    } else {
                        db.updateBook(book.getBookId(), title, author, cat, qty);
                        Toast.makeText(this, "Book updated!", Toast.LENGTH_SHORT).show();
                    }
                    loadBooks();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
