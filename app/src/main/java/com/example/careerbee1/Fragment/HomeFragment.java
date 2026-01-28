package com.example.careerbee1.Fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerbee1.Adapter.JobAdapter;
import com.example.careerbee1.Model.JobModel;
import com.example.careerbee1.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private RecyclerView rvJobPosts;
    private JobAdapter jobAdapter;
    private final List<JobModel> jobList = new ArrayList<>();
    private final List<JobModel> filteredList = new ArrayList<>();
    private DatabaseReference jobsRef;
    private SearchView searchView;

    private TextView txFulltime, txParttime, txRemote;
    private View cardSoftware, cardData, cardCloud, cardAndroid, cardAI, cardCyber;

    private String currentCategory = "";

    //  Dynamic mapping for related job categories
    private final Map<String, List<String>> categoryKeywords = new HashMap<>();

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvJobPosts = view.findViewById(R.id.rvJobPosts);
        rvJobPosts.setLayoutManager(new LinearLayoutManager(getContext()));
        rvJobPosts.setNestedScrollingEnabled(false);

        jobAdapter = new JobAdapter(filteredList, getContext());
        rvJobPosts.setAdapter(jobAdapter);

        jobsRef = FirebaseDatabase.getInstance().getReference("JobPosts");

        searchView = view.findViewById(R.id.searchView);

        cardSoftware = view.findViewById(R.id.cardSoftware);
        cardData = view.findViewById(R.id.cardData);
        cardCloud = view.findViewById(R.id.cardCloud);
        cardAndroid = view.findViewById(R.id.cardAndroid);
        cardAI = view.findViewById(R.id.cardAI);
        cardCyber = view.findViewById(R.id.cardCyber);

        txFulltime = view.findViewById(R.id.txFulltime);
        txParttime = view.findViewById(R.id.txParttime);
        txRemote = view.findViewById(R.id.txRemote);

        initializeCategoryKeywords();
        loadJobsFromFirebase();
        setupSearch();
        setupCategoryClicks();

        return view;
    }


    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }


    private void initializeCategoryKeywords() {
        categoryKeywords.put("Software Developer", Arrays.asList(
                "Software Developer", "Software Engineer", "Full Stack Developer",
                "Backend Developer", "Frontend Developer", "Web Developer", "Programmer"
        ));
        categoryKeywords.put("Data Scientist", Arrays.asList(
                "Data Scientist", "Data Analyst", "Machine Learning Engineer", "AI Developer", "Business Analyst"
        ));
        categoryKeywords.put("Cloud Architecture", Arrays.asList(
                "Cloud Engineer", "Cloud Architect", "DevOps Engineer", "AWS Engineer", "Azure Specialist", "GCP Engineer"
        ));
        categoryKeywords.put("Android Developer", Arrays.asList(
                "Android Developer", "Mobile App Developer", "Java Developer", "Kotlin Developer", "Flutter Developer"
        ));
        categoryKeywords.put("AI/ML Engineer", Arrays.asList(
                "AI Engineer", "Machine Learning Engineer", "Deep Learning Specialist", "NLP Engineer", "AI/ML Engineer"
        ));
        categoryKeywords.put("Cyber security", Arrays.asList(
                "Cyber Security Engineer", "Security Analyst", "Ethical Hacker", "Network Security Specialist", "Penetration Tester"
        ));
    }


    private void loadJobsFromFirebase() {
        jobsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                jobList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    JobModel job = ds.getValue(JobModel.class);
                    if (job != null) jobList.add(job);
                }
                filteredList.clear();
                filteredList.addAll(jobList);
                jobAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showToast("Failed to load jobs: " + error.getMessage());
            }
        });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                applyFilters(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                applyFilters(newText);
                return true;
            }
        });
    }

    // Set click listeners for  categories and job types
    private void setupCategoryClicks() {
        cardSoftware.setOnClickListener(v -> selectCategory("Software Developer"));
        cardData.setOnClickListener(v -> selectCategory("Data Scientist"));
        cardCloud.setOnClickListener(v -> selectCategory("Cloud Architecture"));
        cardAndroid.setOnClickListener(v -> selectCategory("Android Developer"));
        cardAI.setOnClickListener(v -> selectCategory("AI/ML Engineer"));
        cardCyber.setOnClickListener(v -> selectCategory("Cyber security"));

        txFulltime.setOnClickListener(v -> selectCategory("Full time"));
        txParttime.setOnClickListener(v -> selectCategory("Part Time"));
        txRemote.setOnClickListener(v -> selectCategory("Remote"));
    }

    // When a category or job type is clicked
    private void selectCategory(String category) {
        currentCategory = category;
        applyFilters(searchView.getQuery().toString());

        // Reset all shapes first
        txFulltime.setBackgroundResource(R.drawable.shape);
        txParttime.setBackgroundResource(R.drawable.shape);
        txRemote.setBackgroundResource(R.drawable.shape);

        // Highlight selected job type
        if (category.equalsIgnoreCase("Full time")) {
            txFulltime.setBackgroundResource(R.drawable.shape_selected);
        } else if (category.equalsIgnoreCase("Part Time")) {
            txParttime.setBackgroundResource(R.drawable.shape_selected);
        } else if (category.equalsIgnoreCase("Remote")) {
            txRemote.setBackgroundResource(R.drawable.shape_selected);
        }
    }

    // Core filter function (search + category both work dynamically)
    private void applyFilters(String query) {
        filteredList.clear();
        String lowerQuery = query == null ? "" : query.trim().toLowerCase();

        for (JobModel job : jobList) {
            if (job == null) continue;

            String title = job.getTitle() != null ? job.getTitle().toLowerCase() : "";
            String location = job.getLocation() != null ? job.getLocation().toLowerCase() : "";
            String jobType = job.getJobType() != null ? job.getJobType().toLowerCase() : "";

            boolean matchesCategory = false;

            //  Category filter
            if (currentCategory.isEmpty()) {
                matchesCategory = true;
            } else {
                // Dynamic title matching using keywords
                List<String> keywords = categoryKeywords.get(currentCategory);
                if (keywords != null) {
                    for (String keyword : keywords) {
                        if (title.contains(keyword.toLowerCase())) {
                            matchesCategory = true;
                            break;
                        }
                    }
                }

                // Check for job type like "Full time", etc.
                if (!matchesCategory && jobType.equalsIgnoreCase(currentCategory)) {
                    matchesCategory = true;
                }
            }

            //  Search filter for title, location, company, or job type
            boolean matchesQuery =
                    lowerQuery.isEmpty() ||
                            title.contains(lowerQuery) ||
                            location.contains(lowerQuery) ||
                            jobType.contains(lowerQuery);

            if (matchesCategory && matchesQuery) {
                filteredList.add(job);
            }
        }

        jobAdapter.notifyDataSetChanged();

        if (filteredList.isEmpty()) {
            showToast("No jobs found");
        }
    }
}
