package com.example.careerbee1.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.careerbee1.R;

public class JobDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvCompany, tvLocation, tvSalary, tvJobType, tvRequirements, tvDescription;
    private Button btnApply;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        tvTitle = findViewById(R.id.tvTitle);
        tvCompany = findViewById(R.id.tvCompany);
        tvLocation = findViewById(R.id.tvLocation);
        tvSalary = findViewById(R.id.tvSalary);
        tvJobType = findViewById(R.id.tvJobType);
        tvRequirements = findViewById(R.id.tvRequirements);
        tvDescription = findViewById(R.id.tvDescription);
        btnApply = findViewById(R.id.btnApply);

        Intent intent = getIntent();
        String jobId = intent.getStringExtra("jobId");
        String title = intent.getStringExtra("title");
        String company = intent.getStringExtra("company");
        String location = intent.getStringExtra("location");
        String salary = intent.getStringExtra("salary");
        String jobType = intent.getStringExtra("jobType");
        String requirements = intent.getStringExtra("requirements");
        String description = intent.getStringExtra("description");

        tvTitle.setText(title != null ? title : "");
        tvCompany.setText(company != null ? company : "");
        tvLocation.setText(location != null ? location : "");
        tvSalary.setText(salary != null ? salary : "");
        tvJobType.setText(jobType != null ? jobType : "");
        tvRequirements.setText(requirements != null ? requirements : "");
        tvDescription.setText(description != null ? description : "");

        btnApply.setOnClickListener(v -> {
            Intent applyIntent = new Intent(JobDetailActivity.this, JobApplicationActivity.class);
            applyIntent.putExtra("jobId", jobId);
            applyIntent.putExtra("title", title);
            applyIntent.putExtra("company", company);
            startActivity(applyIntent);
        });
    }
}
