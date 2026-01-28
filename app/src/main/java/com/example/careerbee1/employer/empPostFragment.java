package com.example.careerbee1.employer;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.careerbee1.Activity.EmployerManageJob;
import com.example.careerbee1.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class empPostFragment extends Fragment {

    private TextInputEditText etJobTitle, etCompany, etLocation, etSalary, etJobType,
            etDescription, etRequirements, etExperienceLevel;
    private Button btnPostJob;
    private DatabaseReference jobsRef;

    private String jobId = null; // For edit mode

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_post, container, false);

        etJobTitle = view.findViewById(R.id.etJobTitle);
        etCompany = view.findViewById(R.id.etCompany);
        etLocation = view.findViewById(R.id.etLocation);
        etSalary = view.findViewById(R.id.etSalary);
        etJobType = view.findViewById(R.id.etJobType);
        etDescription = view.findViewById(R.id.etJobDescription);
        etRequirements = view.findViewById(R.id.etRequirements);
        etExperienceLevel = view.findViewById(R.id.etExperienceLevel);
        btnPostJob = view.findViewById(R.id.postJobButton);

        jobsRef = FirebaseDatabase.getInstance().getReference("JobPosts");

        // Check if fragment received job data (for editing)
        if (getArguments() != null) {
            jobId = getArguments().getString("jobId");
            etJobTitle.setText(getArguments().getString("title"));
            etCompany.setText(getArguments().getString("company"));
            etLocation.setText(getArguments().getString("location"));
            etSalary.setText(getArguments().getString("salary"));
            etJobType.setText(getArguments().getString("jobType"));
            etDescription.setText(getArguments().getString("description"));
            etRequirements.setText(getArguments().getString("requirements"));
            etExperienceLevel.setText(getArguments().getString("experienceLevel"));
            btnPostJob.setText("Update Job");
        }

        btnPostJob.setOnClickListener(v -> {
            if (jobId == null) {
                postJob(); // New job
            } else {
                updateJob(); // Edit existing job
            }
        });

        return view;
    }

    private void postJob() {
        String employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        jobId = jobsRef.push().getKey();
        saveJobToFirebase(jobId, employerId);
    }

    private void updateJob() {
        String employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        saveJobToFirebase(jobId, employerId);
    }

    private void saveJobToFirebase(String jobId, String employerId) {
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
            Toast.makeText(getActivity(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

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
                        Toast.makeText(getActivity(),
                                jobId == null ? "Job Posted" : "Job Updated",
                                Toast.LENGTH_SHORT).show();
                        clearFields();
                        // Return to job list
                        if (getActivity() instanceof EmployerManageJob) {
                            getActivity().findViewById(R.id.fragment_container).setVisibility(View.GONE);
                            getActivity().findViewById(R.id.recyclerView).setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(getActivity(), "Failed to save job", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void clearFields() {
        etJobTitle.setText("");
        etCompany.setText("");
        etLocation.setText("");
        etSalary.setText("");
        etJobType.setText("");
        etDescription.setText("");
        etRequirements.setText("");
        etExperienceLevel.setText("");
        btnPostJob.setText("Post Job");
        jobId = null;
    }
}
