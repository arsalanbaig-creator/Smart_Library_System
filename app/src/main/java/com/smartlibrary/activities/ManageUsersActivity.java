package com.smartlibrary.activities;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.smartlibrary.R;
import com.smartlibrary.database.DatabaseHelper;
import com.smartlibrary.models.User;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        db = new DatabaseHelper(this);

        List<User> users = db.getAllStudents();
        ListView listView = findViewById(R.id.listUsers);
        List<String> names = new java.util.ArrayList<>();
        for (User u : users) {
            names.add(u.getName() + "\n" + u.getEmail());
        }
        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }
}
