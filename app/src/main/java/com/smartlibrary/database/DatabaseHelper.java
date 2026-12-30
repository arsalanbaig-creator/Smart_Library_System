package com.smartlibrary.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.smartlibrary.models.Book;
import com.smartlibrary.models.IssuedBook;
import com.smartlibrary.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "SmartLibrary.db";
    private static final int DB_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_BOOKS = "Books";
    public static final String TABLE_ISSUED = "IssuedBooks";

    // Users columns
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role"; // "student" or "admin"

    // Books columns
    public static final String COL_BOOK_ID = "book_id";
    public static final String COL_BOOK_TITLE = "title";
    public static final String COL_BOOK_AUTHOR = "author";
    public static final String COL_BOOK_CATEGORY = "category";
    public static final String COL_BOOK_QUANTITY = "quantity";

    // IssuedBooks columns
    public static final String COL_ISSUE_ID = "issue_id";
    public static final String COL_ISSUE_USER_ID = "user_id";
    public static final String COL_ISSUE_BOOK_ID = "book_id";
    public static final String COL_ISSUE_DATE = "issue_date";
    public static final String COL_RETURN_DATE = "return_date";
    public static final String COL_IS_RETURNED = "is_returned";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_ROLE + " TEXT DEFAULT 'student')";

        String createBooks = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COL_BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BOOK_TITLE + " TEXT NOT NULL, " +
                COL_BOOK_AUTHOR + " TEXT NOT NULL, " +
                COL_BOOK_CATEGORY + " TEXT, " +
                COL_BOOK_QUANTITY + " INTEGER DEFAULT 1)";

        String createIssued = "CREATE TABLE " + TABLE_ISSUED + " (" +
                COL_ISSUE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ISSUE_USER_ID + " INTEGER, " +
                COL_ISSUE_BOOK_ID + " INTEGER, " +
                COL_ISSUE_DATE + " TEXT, " +
                COL_RETURN_DATE + " TEXT, " +
                COL_IS_RETURNED + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY(" + COL_ISSUE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), " +
                "FOREIGN KEY(" + COL_ISSUE_BOOK_ID + ") REFERENCES " + TABLE_BOOKS + "(" + COL_BOOK_ID + "))";

        db.execSQL(createUsers);
        db.execSQL(createBooks);
        db.execSQL(createIssued);

        // Insert default admin
        ContentValues admin = new ContentValues();
        admin.put(COL_USER_NAME, "Admin");
        admin.put(COL_USER_EMAIL, "admin@library.com");
        admin.put(COL_USER_PASSWORD, "admin123");
        admin.put(COL_USER_ROLE, "admin");
        db.insert(TABLE_USERS, null, admin);

        // Insert sample books
        String[][] sampleBooks = {
            {"Clean Code", "Robert C. Martin", "Programming"},
            {"The Great Gatsby", "F. Scott Fitzgerald", "Fiction"},
            {"Introduction to Algorithms", "CLRS", "Computer Science"},
            {"Atomic Habits", "James Clear", "Self-Help"},
            {"Design Patterns", "Gang of Four", "Programming"}
        };
        for (String[] book : sampleBooks) {
            ContentValues cv = new ContentValues();
            cv.put(COL_BOOK_TITLE, book[0]);
            cv.put(COL_BOOK_AUTHOR, book[1]);
            cv.put(COL_BOOK_CATEGORY, book[2]);
            cv.put(COL_BOOK_QUANTITY, 3);
            db.insert(TABLE_BOOKS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ISSUED);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ─── USER METHODS ───────────────────────────────────────────────

    public long registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, name);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, password);
        cv.put(COL_USER_ROLE, "student");
        return db.insert(TABLE_USERS, null, cv);
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        if (c != null && c.moveToFirst()) {
            User u = new User(
                    c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_ROLE))
            );
            c.close();
            return u;
        }
        return null;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null, COL_USER_EMAIL + "=?",
                new String[]{email}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        return exists;
    }

    public List<User> getAllStudents() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null, COL_USER_ROLE + "=?",
                new String[]{"student"}, null, null, COL_USER_NAME);
        if (c.moveToFirst()) {
            do {
                list.add(new User(
                        c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_USER_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_USER_EMAIL)),
                        "student"
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // ─── BOOK METHODS ────────────────────────────────────────────────

    public long addBook(String title, String author, String category, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_BOOK_TITLE, title);
        cv.put(COL_BOOK_AUTHOR, author);
        cv.put(COL_BOOK_CATEGORY, category);
        cv.put(COL_BOOK_QUANTITY, quantity);
        return db.insert(TABLE_BOOKS, null, cv);
    }

    public int updateBook(int bookId, String title, String author, String category, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_BOOK_TITLE, title);
        cv.put(COL_BOOK_AUTHOR, author);
        cv.put(COL_BOOK_CATEGORY, category);
        cv.put(COL_BOOK_QUANTITY, quantity);
        return db.update(TABLE_BOOKS, cv, COL_BOOK_ID + "=?", new String[]{String.valueOf(bookId)});
    }

    public int deleteBook(int bookId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BOOKS, COL_BOOK_ID + "=?", new String[]{String.valueOf(bookId)});
    }

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_BOOKS + " ORDER BY " + COL_BOOK_TITLE, null);
        if (c.moveToFirst()) {
            do {
                list.add(new Book(
                        c.getInt(c.getColumnIndexOrThrow(COL_BOOK_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_TITLE)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_AUTHOR)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_CATEGORY)),
                        c.getInt(c.getColumnIndexOrThrow(COL_BOOK_QUANTITY))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public List<Book> searchBooks(String query) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String like = "%" + query + "%";
        Cursor c = db.query(TABLE_BOOKS, null,
                COL_BOOK_TITLE + " LIKE ? OR " + COL_BOOK_AUTHOR + " LIKE ? OR " + COL_BOOK_CATEGORY + " LIKE ?",
                new String[]{like, like, like}, null, null, COL_BOOK_TITLE);
        if (c.moveToFirst()) {
            do {
                list.add(new Book(
                        c.getInt(c.getColumnIndexOrThrow(COL_BOOK_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_TITLE)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_AUTHOR)),
                        c.getString(c.getColumnIndexOrThrow(COL_BOOK_CATEGORY)),
                        c.getInt(c.getColumnIndexOrThrow(COL_BOOK_QUANTITY))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // ─── ISSUE / RETURN METHODS ──────────────────────────────────────

    public long issueBook(int userId, int bookId, String issueDate, String returnDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Decrease quantity
        db.execSQL("UPDATE " + TABLE_BOOKS + " SET " + COL_BOOK_QUANTITY + " = " +
                COL_BOOK_QUANTITY + " - 1 WHERE " + COL_BOOK_ID + " = " + bookId);
        ContentValues cv = new ContentValues();
        cv.put(COL_ISSUE_USER_ID, userId);
        cv.put(COL_ISSUE_BOOK_ID, bookId);
        cv.put(COL_ISSUE_DATE, issueDate);
        cv.put(COL_RETURN_DATE, returnDate);
        cv.put(COL_IS_RETURNED, 0);
        return db.insert(TABLE_ISSUED, null, cv);
    }

    public int returnBook(int issueId, int bookId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_BOOKS + " SET " + COL_BOOK_QUANTITY + " = " +
                COL_BOOK_QUANTITY + " + 1 WHERE " + COL_BOOK_ID + " = " + bookId);
        ContentValues cv = new ContentValues();
        cv.put(COL_IS_RETURNED, 1);
        return db.update(TABLE_ISSUED, cv, COL_ISSUE_ID + "=?", new String[]{String.valueOf(issueId)});
    }

    public List<IssuedBook> getIssuedBooksByUser(int userId) {
        List<IssuedBook> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT i.issue_id, b.title, b.author, u.name, i.issue_date, i.return_date, i.is_returned, i.book_id " +
                "FROM " + TABLE_ISSUED + " i " +
                "JOIN " + TABLE_BOOKS + " b ON i.book_id = b.book_id " +
                "JOIN " + TABLE_USERS + " u ON i.user_id = u.user_id " +
                "WHERE i.user_id = ? AND i.is_returned = 0";
        Cursor c = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            do {
                list.add(new IssuedBook(c.getInt(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5), c.getInt(6), c.getInt(7)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public List<IssuedBook> getAllIssuedBooks() {
        List<IssuedBook> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT i.issue_id, b.title, b.author, u.name, i.issue_date, i.return_date, i.is_returned, i.book_id " +
                "FROM " + TABLE_ISSUED + " i " +
                "JOIN " + TABLE_BOOKS + " b ON i.book_id = b.book_id " +
                "JOIN " + TABLE_USERS + " u ON i.user_id = u.user_id " +
                "WHERE i.is_returned = 0 ORDER BY i.issue_date DESC";
        Cursor c = db.rawQuery(query, null);
        if (c.moveToFirst()) {
            do {
                list.add(new IssuedBook(c.getInt(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5), c.getInt(6), c.getInt(7)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public int getTotalBooks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getTotalIssuedBooks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ISSUED + " WHERE is_returned=0", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getTotalStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE role='student'", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
}
