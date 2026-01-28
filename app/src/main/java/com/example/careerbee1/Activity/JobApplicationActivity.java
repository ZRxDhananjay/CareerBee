package com.example.careerbee1.Activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.careerbee1.Model.JobApplicationModel;
import com.example.careerbee1.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class JobApplicationActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etSkill, etExperience, etEducation, etLinkedIn, etResume;
    private MaterialButton btnApply;

    private DatabaseReference applicationsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_application);

        applicationsRef = FirebaseDatabase.getInstance().getReference("JobApplications");

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etSkill = findViewById(R.id.etSkill);
        etExperience = findViewById(R.id.etExperience);
        etEducation = findViewById(R.id.etEducation);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etResume = findViewById(R.id.etResume);
        btnApply = findViewById(R.id.btnApply);

        btnApply.setOnClickListener(v -> submitApplication());
    }

    private void submitApplication() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String skills = etSkill.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String education = etEducation.getText().toString().trim();
        String linkedIn = etLinkedIn.getText().toString().trim();
        String resume = etResume.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        JobApplicationModel application = new JobApplicationModel(
                name, email, skills, experience, education, linkedIn, resume
        );

        String key = applicationsRef.push().getKey();
        if (key != null) {
            applicationsRef.child(key).setValue(application)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Application submitted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
