package com.example.contactsapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout listContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnAdd = findViewById(R.id.btnAdd);
        listContainer = findViewById(R.id.listContainer);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddContactActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayContacts();
    }

    private void displayContacts() {
        listContainer.removeAllViews();
        AppDatabase db = AppDatabase.getInstance(this);
        List<Contact> contacts = db.contactDao().getAllContacts();

        for (Contact c : contacts) {
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setPadding(8, 8, 8, 8);

            ImageView img = new ImageView(this);
            img.setLayoutParams(new LinearLayout.LayoutParams(150, 150));
            if (c.avatarUri != null && !c.avatarUri.isEmpty()) {
                img.setImageURI(Uri.parse(c.avatarUri));
            } else {
                img.setImageResource(R.drawable.ic_launcher_foreground);
            }

            TextView info = new TextView(this);
            info.setText(c.name + "\n" + c.email + "\n" + c.dateOfBirth);
            info.setPadding(16, 0, 0, 0);

            item.addView(img);
            item.addView(info);
            listContainer.addView(item);
        }
    }
}
