package com.example.careerbee1.Fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Adapter.SavedJobsAdapter;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SaveJobFragment extends Fragment {

    private RecyclerView recyclerSavedJobs;
    private SavedJobsAdapter adapter;
    private List<JobModel> savedJobs;
    private RelativeLayout progressBar;
    private LinearLayout tvEmptyContainer;
    private TextView tvEmpty;
    private DatabaseReference savedJobsRef;
    private ValueEventListener savedJobsListener;

    @SuppressLint("WrongViewCast")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_save_job, container, false);

        // Initialize views
        recyclerSavedJobs = view.findViewById(R.id.recyclerSavedJobs);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyContainer = view.findViewById(R.id.tvEmptyContainer);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        // Setup RecyclerView with optimizations
        recyclerSavedJobs.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerSavedJobs.setHasFixedSize(true);
        recyclerSavedJobs.setItemViewCacheSize(20);
        recyclerSavedJobs.setDrawingCacheEnabled(true);
        recyclerSavedJobs.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        savedJobs = new ArrayList<>();
        adapter = new SavedJobsAdapter(getContext(), savedJobs);
        recyclerSavedJobs.setAdapter(adapter);

        // Check if user is authenticated
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            savedJobsRef = FirebaseDatabase.getInstance().getReference("SavedJobs").child(userId);
            loadSavedJobs();
        } else {
            showEmptyState();
            if (getContext() != null) {
                Toast.makeText(getContext(), "Please login to view saved jobs", Toast.LENGTH_SHORT).show();
            }
        }

        return view;
    }

    private void loadSavedJobs() {
        showLoading();

        savedJobsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Check if fragment is still attached
                if (!isAdded() || getContext() == null) {
                    return;
                }

                savedJobs.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                        try {
                            JobModel job = jobSnapshot.getValue(JobModel.class);
                            if (job != null) {
                                savedJobs.add(job);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Check if fragment is still attached
                if (!isAdded() || getContext() == null) {
                    return;
                }

                hideLoading();
                showEmptyState();

                Toast.makeText(getContext(),
                        "Failed to load saved jobs: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        };

        savedJobsRef.addValueEventListener(savedJobsListener);
    }

    private void updateUI() {
        // Check if fragment is still attached and adapter exists
        if (!isAdded() || getContext() == null || adapter == null) {
            return;
        }

        hideLoading();

        if (savedJobs.isEmpty()) {
            showEmptyState();
        } else {
            showJobsList();
            adapter.notifyDataSetChanged();
        }
    }

    private void showLoading() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        if (recyclerSavedJobs != null) {
            recyclerSavedJobs.setVisibility(View.GONE);
        }
        if (tvEmptyContainer != null) {
            tvEmptyContainer.setVisibility(View.GONE);
        }
    }

    private void hideLoading() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showEmptyState() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        if (tvEmptyContainer != null) {
            tvEmptyContainer.setVisibility(View.VISIBLE);
        }
        if (recyclerSavedJobs != null) {
            recyclerSavedJobs.setVisibility(View.GONE);
        }
    }

    private void showJobsList() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        if (recyclerSavedJobs != null) {
            recyclerSavedJobs.setVisibility(View.VISIBLE);
        }
        if (tvEmptyContainer != null) {
            tvEmptyContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Remove listener to prevent memory leaks
        if (savedJobsRef != null && savedJobsListener != null) {
            savedJobsRef.removeEventListener(savedJobsListener);
            savedJobsListener = null;
        }

        // Clear references
        if (savedJobs != null) {
            savedJobs.clear();
        }

        adapter = null;
        savedJobsRef = null;
        recyclerSavedJobs = null;
        progressBar = null;
        tvEmptyContainer = null;
        tvEmpty = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (savedJobsRef != null && adapter != null && isAdded()) {
            loadSavedJobs();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (savedJobsRef != null && savedJobsListener != null) {
            savedJobsRef.removeEventListener(savedJobsListener);
        }
    }

    public void refreshSavedJobs() {
        if (isAdded() && savedJobsRef != null && adapter != null) {
            loadSavedJobs();
        }
    }

    // Method to get count of saved jobs
    public int getSavedJobsCount() {
        return savedJobs != null ? savedJobs.size() : 0;
    }
}