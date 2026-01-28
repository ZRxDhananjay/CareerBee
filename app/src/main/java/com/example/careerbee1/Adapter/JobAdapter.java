package com.example.careerbee1.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Activity.JobDetailActivity;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private final List<JobModel> jobList;
    private final Context context;
    private final Set<String> savedJobs = new HashSet<>();

    public JobAdapter(List<JobModel> jobList, Context context) {
        this.jobList = jobList;
        this.context = context;
        loadSavedJobsFromFirebase();
    }

    // ✅ Step 1: Load saved jobs for current user
    private void loadSavedJobsFromFirebase() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseDatabase.getInstance().getReference("SavedJobs").child(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        savedJobs.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            savedJobs.add(snap.getKey());
                        }
                        notifyDataSetChanged(); // refresh UI when saved jobs load
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_job, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobModel job = jobList.get(position);

        // ✅ Step 2: Set data
        holder.tvJobTitle.setText(job.getTitle());
        holder.tvCompany.setText(job.getCompany());
        holder.tvLocation.setText(job.getLocation());
        holder.tvSalary.setText(job.getSalary());
        holder.tvJobType.setText(job.getJobType());

        // ✅ Step 3: Bookmark icon color based on state
        if (savedJobs.contains(job.getJobId())) {
            holder.btnSave.setColorFilter(ContextCompat.getColor(context, R.color.orange)); // saved
        } else {
            holder.btnSave.setColorFilter(ContextCompat.getColor(context, R.color.black)); // not saved
        }

        // ✅ Step 4: Open job details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, JobDetailActivity.class);
            intent.putExtra("jobId", job.getJobId());
            intent.putExtra("title", job.getTitle());
            intent.putExtra("company", job.getCompany());
            intent.putExtra("location", job.getLocation());
            intent.putExtra("salary", job.getSalary());
            intent.putExtra("jobType", job.getJobType());
            intent.putExtra("description", job.getDescription());
            intent.putExtra("requirements", job.getRequirements());
            context.startActivity(intent);
        });

        // ✅ Step 5: Handle save/unsave click
        holder.btnSave.setOnClickListener(v -> {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            if (savedJobs.contains(job.getJobId())) {
                // 🗑 Unsave job
                FirebaseDatabase.getInstance().getReference("SavedJobs")
                        .child(userId)
                        .child(job.getJobId())
                        .removeValue()
                        .addOnSuccessListener(aVoid -> {
                            savedJobs.remove(job.getJobId());
                            holder.btnSave.setColorFilter(ContextCompat.getColor(context, R.color.black));
                            Toast.makeText(context, "Removed from Saved Jobs", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } else {
                // 💾 Save job
                FirebaseDatabase.getInstance().getReference("SavedJobs")
                        .child(userId)
                        .child(job.getJobId())
                        .setValue(job)
                        .addOnSuccessListener(aVoid -> {
                            savedJobs.add(job.getJobId());
                            holder.btnSave.setColorFilter(ContextCompat.getColor(context, R.color.orange));
                            Toast.makeText(context, "Job Saved Successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Failed to Save", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView tvJobTitle, tvCompany, tvLocation, tvSalary, tvJobType;
        ImageView btnSave;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvJobType = itemView.findViewById(R.id.tvJobType);
            btnSave = itemView.findViewById(R.id.btnsave);
        }
    }
}
