package com.example.careerbee1.Adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Model.JobApplicationModel;
import com.example.careerbee1.R;

import java.util.List;

public class ApplicantsAdapter extends RecyclerView.Adapter<ApplicantsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplicationModel> applications;

    public ApplicantsAdapter(Context context, List<JobApplicationModel> applications) {
        this.context = context;
        this.applications = applications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_applicant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplicationModel app = applications.get(position);

        holder.tvName.setText(app.getName());
        holder.tvEmail.setText(app.getEmail());
        holder.tvEducation.setText(app.getEducation());
        holder.tvExperience.setText(app.getExperience());
        holder.tvSkills.setText(app.getSkills());

        // Handle Resume click
        holder.btnResume.setOnClickListener(v -> {
            String resumeUrl = app.getResume();
            if (resumeUrl != null && !resumeUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(resumeUrl));
                context.startActivity(intent);
            }
        });

        // Handle LinkedIn click
        holder.btnLinkedIn.setOnClickListener(v -> {
            String linkedInUrl = app.getLinkedIn();
            if (linkedInUrl != null && !linkedInUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(linkedInUrl));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvEducation, tvExperience, tvSkills;
        TextView btnResume, btnLinkedIn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvApplicantName);
            tvEmail = itemView.findViewById(R.id.tvApplicantEmail);
            tvEducation = itemView.findViewById(R.id.tvEducation);
            tvExperience = itemView.findViewById(R.id.tvExperience);
            tvSkills = itemView.findViewById(R.id.tvSkills);
            btnResume = itemView.findViewById(R.id.btnResume);
            btnLinkedIn = itemView.findViewById(R.id.btnLinkedIn);
        }
    }
}
