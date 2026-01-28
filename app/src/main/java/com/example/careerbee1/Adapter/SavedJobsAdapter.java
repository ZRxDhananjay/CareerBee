package com.example.careerbee1.Adapter;

import android.content.Context;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.careerbee1.Activity.JobDetailActivity;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class SavedJobsAdapter extends RecyclerView.Adapter<SavedJobsAdapter.ViewHolder> {

    private Context context;
    private List<JobModel> jobList;

    public SavedJobsAdapter(Context context, List<JobModel> jobList) {
        this.context = context;
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_saved_job, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobModel job = jobList.get(position);

        holder.jobTitle.setText(job.getTitle());
        holder.companyName.setText(job.getCompany());
        holder.location.setText(job.getLocation());
        holder.salary.setText(job.getSalary());
        holder.jobType.setText(job.getJobType());

        holder.btnSave.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            JobModel removedJob = jobList.get(pos);

            DatabaseReference savedRef = FirebaseDatabase.getInstance()
                    .getReference("SavedJobs")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .child(removedJob.getJobId());

            savedRef.removeValue().addOnSuccessListener(aVoid -> {
                int updatedPos = holder.getAdapterPosition();
                if (updatedPos != RecyclerView.NO_POSITION && updatedPos < jobList.size()) {
                    jobList.remove(updatedPos);
                    notifyItemRemoved(updatedPos);
                }
                Toast.makeText(context, "Job Removed from Saved", Toast.LENGTH_SHORT).show();
            }).addOnFailureListener(e -> {
                Toast.makeText(context, "Failed to remove job: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        });

        holder.btnApply.setOnClickListener(v -> {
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

            Toast.makeText(context, "Apply Clicked for " + job.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitle, companyName, location, salary, jobType;
        Button btnSave, btnApply;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitle = itemView.findViewById(R.id.tvJobTitle);
            companyName = itemView.findViewById(R.id.tvCompany);
            location = itemView.findViewById(R.id.tvLocation);
            salary = itemView.findViewById(R.id.tvSalary);
            jobType = itemView.findViewById(R.id.tvJobType);

            btnSave = itemView.findViewById(R.id.btnsave);
            btnApply = itemView.findViewById(R.id.btnApply);
        }
    }
}
