package com.example.contactsapp;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import java.util.Calendar;

public class AddContactActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText edtName, edtDob, edtEmail;
    private ImageView imgAvatar;
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        edtName = findViewById(R.id.edtName);
        edtDob = findViewById(R.id.edtDob);
        edtEmail = findViewById(R.id.edtEmail);
        imgAvatar = findViewById(R.id.imgAvatar);
        Button btnChooseAvatar = findViewById(R.id.btnChooseAvatar);
        Button btnSave = findViewById(R.id.btnSave);

        // 📆 Hiển thị DatePickerDialog khi chọn DOB
        edtDob.setOnClickListener(v -> showDatePicker());

        // ✨ Auto-format dd/MM/yyyy (fixed cursor issue)
        edtDob.addTextChangedListener(new TextWatcher() {
            private boolean isEditing;
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isEditing) return;
                isEditing = true;

                String clean = s.toString().replaceAll("[^\\d]", "");
                StringBuilder formatted = new StringBuilder();

                for (int i = 0; i < clean.length() && i < 8; i++) {
                    formatted.append(clean.charAt(i));
                    if ((i == 1 || i == 3) && i != clean.length() - 1) {
                        formatted.append("/");
                    }
                }

                edtDob.setText(formatted.toString());
                edtDob.setSelection(edtDob.getText().length());

                isEditing = false;
            }
        });

        btnChooseAvatar.setOnClickListener(v -> openGallery());

        btnSave.setOnClickListener(v -> saveContact());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, y, m, d) -> edtDob.setText(String.format("%02d/%02d/%04d", d, m + 1, y)),
                year, month, day);
        dialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            imgAvatar.setImageURI(selectedImageUri);
        }
    }

    private void saveContact() {
        String name = edtName.getText().toString();
        String dob = edtDob.getText().toString();
        String email = edtEmail.getText().toString();

        if (name.isEmpty() || dob.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact contact = new Contact();
        contact.name = name;
        contact.dateOfBirth = dob;
        contact.email = email;
        contact.avatarUri = (selectedImageUri != null) ? selectedImageUri.toString() : "";

        AppDatabase db = AppDatabase.getInstance(this);
        db.contactDao().insert(contact);

        Toast.makeText(this, "Contact saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
