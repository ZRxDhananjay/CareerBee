package com.example.careerbee1.Activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Adapter.ManageJobAdapter;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.example.careerbee1.employer.empPostFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class EmployerManageJob extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ManageJobAdapter adapter;
    private List<JobModel> jobList;
    private DatabaseReference jobRef;
    private String employerId;

    private FrameLayout fragmentContainer;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_manage_job);

        recyclerView = findViewById(R.id.recyclerView);
        fragmentContainer = findViewById(R.id.fragment_container);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobList = new ArrayList<>();
        adapter = new ManageJobAdapter(this, jobList);
        recyclerView.setAdapter(adapter);

        employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        jobRef = FirebaseDatabase.getInstance().getReference("JobPosts");

        loadEmployerJobs();
    }

    private void loadEmployerJobs() {
        jobRef.orderByChild("employerId").equalTo(employerId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        jobList.clear();
                        if (snapshot.exists()) {
                            for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                                JobModel job = jobSnapshot.getValue(JobModel.class);
                                if (job != null) jobList.add(job);
                            }
                            adapter.notifyDataSetChanged();
                            Log.d("EmployerManageJob", "Jobs loaded: " + jobList.size());
                        } else {
                            Toast.makeText(EmployerManageJob.this, "No jobs found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(EmployerManageJob.this, "Failed to load jobs", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    public void openEditFragment(JobModel job) {
        Bundle bundle = new Bundle();
        bundle.putString("jobId", job.getJobId());
        bundle.putString("title", job.getTitle());
        bundle.putString("company", job.getCompany());
        bundle.putString("location", job.getLocation());
        bundle.putString("salary", job.getSalary());
        bundle.putString("jobType", job.getJobType());
        bundle.putString("description", job.getDescription());
        bundle.putString("requirements", job.getRequirements());
        bundle.putString("experienceLevel", job.getExperienceLevel());

        empPostFragment fragment = new empPostFragment();
        fragment.setArguments(bundle);

        recyclerView.setVisibility(RecyclerView.GONE);
        fragmentContainer.setVisibility(FrameLayout.VISIBLE);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
