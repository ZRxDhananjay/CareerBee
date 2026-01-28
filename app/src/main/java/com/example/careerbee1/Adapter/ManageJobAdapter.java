package com.example.careerbee1.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Activity.EditJobActivity;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ManageJobAdapter extends RecyclerView.Adapter<ManageJobAdapter.ViewHolder> {

    private Context context;
    private List<JobModel> jobList;

    public ManageJobAdapter(Context context, List<JobModel> jobList) {
        this.context = context;
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_job, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobModel job = jobList.get(position);

        holder.tvTitle.setText(job.getTitle());
        holder.tvCompany.setText(job.getCompany());
        holder.tvLocation.setText(job.getLocation());

        // EDIT BUTTON
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditJobActivity.class);
            intent.putExtra("jobId", job.getJobId());
            intent.putExtra("title", job.getTitle());
            intent.putExtra("company", job.getCompany());
            intent.putExtra("location", job.getLocation());
            intent.putExtra("salary", job.getSalary());
            intent.putExtra("jobType", job.getJobType());
            intent.putExtra("description", job.getDescription());
            intent.putExtra("requirements", job.getRequirements());
            intent.putExtra("experienceLevel", job.getExperienceLevel());
            context.startActivity(intent);
        });

        // DELETE BUTTON
        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference jobRef = FirebaseDatabase.getInstance()
                    .getReference("JobPosts")
                    .child(job.getJobId());
            jobRef.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(context, "Job deleted ", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to delete job", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation,btnEdit;
        TextView  btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvJobTitle);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
