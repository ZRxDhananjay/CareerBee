package com.example.careerbee1.Activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.careerbee1.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class EditJobActivity extends AppCompatActivity {

    private TextInputEditText etJobTitle, etCompany, etLocation, etSalary, etJobType,
            etDescription, etRequirements, etExperienceLevel;
    private Button postJobButton;
    private DatabaseReference jobsRef;
    private String jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_job);

        etJobTitle = findViewById(R.id.etJobTitle);
        etCompany = findViewById(R.id.etCompany);
        etLocation = findViewById(R.id.etLocation);
        etSalary = findViewById(R.id.etSalary);
        etJobType = findViewById(R.id.etJobType);
        etDescription = findViewById(R.id.etJobDescription);
        etRequirements = findViewById(R.id.etRequirements);
        etExperienceLevel = findViewById(R.id.etExperienceLevel);
        postJobButton = findViewById(R.id.postJobButton);

        jobsRef = FirebaseDatabase.getInstance().getReference("JobPosts");

        // Get data from intent
        jobId = getIntent().getStringExtra("jobId");
        etJobTitle.setText(getIntent().getStringExtra("title"));
        etCompany.setText(getIntent().getStringExtra("company"));
        etLocation.setText(getIntent().getStringExtra("location"));
        etSalary.setText(getIntent().getStringExtra("salary"));
        etJobType.setText(getIntent().getStringExtra("jobType"));
        etDescription.setText(getIntent().getStringExtra("description"));
        etRequirements.setText(getIntent().getStringExtra("requirements"));
        etExperienceLevel.setText(getIntent().getStringExtra("experienceLevel"));

        postJobButton.setText("Update Job");

        postJobButton.setOnClickListener(v -> updateJob());
    }

    private void updateJob() {
        String title = etJobTitle.getText().toString().trim();
        String company = etCompany.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String salary = etSalary.getText().toString().trim();
        String jobType = etJobType.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String requirements = etRequirements.getText().toString().trim();
        String experienceLevel = etExperienceLevel.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(company) || TextUtils.isEmpty(location)
                || TextUtils.isEmpty(salary) || TextUtils.isEmpty(jobType)
                || TextUtils.isEmpty(description) || TextUtils.isEmpty(requirements)
                || TextUtils.isEmpty(experienceLevel)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        HashMap<String, String> jobData = new HashMap<>();
        jobData.put("jobId", jobId);
        jobData.put("employerId", employerId);
        jobData.put("title", title);
        jobData.put("company", company);
        jobData.put("location", location);
        jobData.put("salary", salary);
        jobData.put("jobType", jobType);
        jobData.put("description", description);
        jobData.put("requirements", requirements);
        jobData.put("experienceLevel", experienceLevel);

        jobsRef.child(jobId).setValue(jobData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(EditJobActivity.this, "Job updated successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to EmployerManageJob
                    } else {
                        Toast.makeText(EditJobActivity.this, "Failed to update job", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
