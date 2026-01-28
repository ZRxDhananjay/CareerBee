package com.example.careerbee1.Activity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.careerbee1.R;
import com.example.careerbee1.Database.DBHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class Profile extends AppCompatActivity {

    private EditText fullname, email, phone, bio, location, year, etSkills;
    private ImageView profile;
    private Button save;

    private FirebaseUser user;
    private FirebaseFirestore fstore;

    private DBHelper dbHelper;
    private Uri selectedImageUri;

    private ActivityResultLauncher<Intent> imagePickLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        fullname = findViewById(R.id.etFullname);
        email = findViewById(R.id.etEmail);
        phone = findViewById(R.id.etphone);
        bio = findViewById(R.id.etBio);
        location = findViewById(R.id.etLocation);
        year = findViewById(R.id.etyear);
        etSkills = findViewById(R.id.etSkills);
        profile = findViewById(R.id.profileImage);
        save = findViewById(R.id.btsave);

        user = FirebaseAuth.getInstance().getCurrentUser();
        fstore = FirebaseFirestore.getInstance();
        dbHelper = new DBHelper(this);

        // ✅ Email part (FirebaseAuth से)
        if (user != null && user.getEmail() != null) {
            email.setText(user.getEmail());
            email.setEnabled(false); // email को editable नहीं होने देंगे
        }

        imagePickLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        profile.setImageURI(selectedImageUri);

                        // Save image URI to SQLite
                        saveImageToSQLite(selectedImageUri.toString());
                    }
                }
        );

        profile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickLauncher.launch(intent);
        });

        save.setOnClickListener(v -> saveProfileData());

        loadProfileData();
    }

    private void loadProfileData() {
        if (user != null) {
            // Fetch text info from Firebase
            fstore.collection("Profile").document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            fullname.setText(doc.getString("fullname"));
                            phone.setText(doc.getString("phone"));
                            bio.setText(doc.getString("bio"));
                            location.setText(doc.getString("location"));
                            year.setText(doc.getString("yearOfExperience"));
                            etSkills.setText(doc.getString("skills"));
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(Profile.this, "Error fetching profile", Toast.LENGTH_SHORT).show());

            // Fetch image URI from SQLite
            String imageUri = dbHelper.getProfileImage(user.getUid());
            if (imageUri != null && !imageUri.isEmpty()) {
                Glide.with(this)
                        .load(Uri.parse(imageUri))
                        .placeholder(R.drawable.bee)
                        .into(profile);
            }
        }
    }

    private void saveProfileData() {
        if (user == null) return;

        Map<String, Object> profileMap = new HashMap<>();
        profileMap.put("fullname", fullname.getText().toString().trim());
        profileMap.put("phone", phone.getText().toString().trim());
        profileMap.put("bio", bio.getText().toString().trim());
        profileMap.put("location", location.getText().toString().trim());
        profileMap.put("yearOfExperience", year.getText().toString().trim());
        profileMap.put("skills", etSkills.getText().toString().trim());

        fstore.collection("Profile").document(user.getUid())
                .set(profileMap, SetOptions.merge())
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(Profile.this, "Profile Updated", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(Profile.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveImageToSQLite(String uri) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("userId", user.getUid());
        cv.put("imageUri", uri);

        long id = db.replace("ProfileImage", null, cv); // replace ensures update if exists
        if (id != -1) {
            Toast.makeText(this, "Profile Image Saved Locally", Toast.LENGTH_SHORT).show();
        }
    }
}
