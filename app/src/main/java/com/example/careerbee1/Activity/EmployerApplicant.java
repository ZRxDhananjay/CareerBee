package com.example.careerbee1.Activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Adapter.ApplicantsAdapter;
import com.example.careerbee1.Model.JobApplicationModel;
import com.example.careerbee1.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class EmployerApplicant extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApplicantsAdapter adapter;
    private List<JobApplicationModel> applicantsList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_applicant);

        recyclerView = findViewById(R.id.recyclerViewApplicants);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        applicantsList = new ArrayList<>();
        adapter = new ApplicantsAdapter(this, applicantsList);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("JobApplications");

        fetchApplicants();
    }

    private void fetchApplicants() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applicantsList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    JobApplicationModel applicant = ds.getValue(JobApplicationModel.class);
                    if (applicant != null) {
                        applicantsList.add(applicant);
                    }
                }
                if (applicantsList.isEmpty()) {
                    Toast.makeText(EmployerApplicant.this, "No applicants yet", Toast.LENGTH_SHORT).show();
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EmployerApplicant.this, "Failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
