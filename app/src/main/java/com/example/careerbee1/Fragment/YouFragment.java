package com.example.careerbee1.Fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.careerbee1.Activity.Login;
import com.example.careerbee1.Activity.Profile;
import com.example.careerbee1.Activity.PrivacyPolicyActivity;
import com.example.careerbee1.R;
import com.example.careerbee1.Database.DBHelper;
import com.example.careerbee1.TermsCon;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class YouFragment extends Fragment {
    ActivityResultLauncher<Intent> imagePickLuncher;

    private ImageView profileImage, editIcon, imgProfile, imgUpload;
    private TextView tvName, tvProfile, tvTermsOfService, tvPrivacyPolicy;
    private Button btnLogout;
    private LinearLayout actionProfile;

    private FirebaseFirestore fstore;
    private FirebaseUser user;
    private DBHelper dbHelper;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        fstore = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        if (getContext() != null) {
            dbHelper = new DBHelper(getContext());
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_you, container, false);

        // Initialize views
        profileImage = view.findViewById(R.id.profileImage);
        imgProfile = view.findViewById(R.id.imgProfile);
        tvName = view.findViewById(R.id.tvName);
        tvProfile = view.findViewById(R.id.tvProfile);
        tvTermsOfService = view.findViewById(R.id.tvTermsOfService);
        tvPrivacyPolicy = view.findViewById(R.id.tvPrivacyPolicy);
        btnLogout = view.findViewById(R.id.btnLogout);
        actionProfile = view.findViewById(R.id.actionProfile);

        setupClickListeners();
        loadUserData();

        return view;
    }

    private void setupClickListeners() {
        // Logout button
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> handleLogout());
        }

        // Edit Profile - using both tvProfile and actionProfile for better UX
        if (tvProfile != null) {
            tvProfile.setOnClickListener(v -> openProfileActivity());
        }

        if (actionProfile != null) {
            actionProfile.setOnClickListener(v -> openProfileActivity());
        }

        // Terms of Service
        if (tvTermsOfService != null) {
            tvTermsOfService.setOnClickListener(v -> openTermsActivity());
        }

        // Privacy Policy
        if (tvPrivacyPolicy != null) {
            tvPrivacyPolicy.setOnClickListener(v -> openPrivacyActivity());
        }

        // Profile image click to edit
        if (profileImage != null) {
            profileImage.setOnClickListener(v -> openProfileActivity());
        }
    }

    private void handleLogout() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        try {
            // Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // Navigate to Login activity
            Intent intent = new Intent(requireActivity(), Login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            // Show success message
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Finish the activity
            if (getActivity() != null) {
                getActivity().finish();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (isAdded() && getContext() != null) {
                Toast.makeText(requireContext(), "Error logging out", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openProfileActivity() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        try {
            Intent intent = new Intent(getActivity(), Profile.class);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            if (isAdded() && getContext() != null) {
                Toast.makeText(requireContext(), "Unable to open profile", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openTermsActivity() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        try {
            Intent intent = new Intent(getActivity(), TermsCon.class);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            if (isAdded() && getContext() != null) {
                Toast.makeText(requireContext(), "Unable to open terms", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openPrivacyActivity() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        try {
            Intent intent = new Intent(getActivity(), PrivacyPolicyActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            if (isAdded() && getContext() != null) {
                Toast.makeText(requireContext(), "Unable to open privacy policy", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadUserData() {
        if (user == null || !isAdded() || getContext() == null) {
            return;
        }

        // Load profile image from local database
        loadProfileImage();

        // Load user name from Firestore
        loadUserName();
    }

    private void loadProfileImage() {
        if (user == null || dbHelper == null || !isAdded() || getContext() == null || profileImage == null) {
            return;
        }

        try {
            String imageUri = dbHelper.getProfileImage(user.getUid());
            if (imageUri != null && !imageUri.isEmpty()) {
                Glide.with(this)
                        .load(Uri.parse(imageUri))
                        .placeholder(R.drawable.bee)
                        .error(R.drawable.bee)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .circleCrop()
                        .into(profileImage);
            } else {
                // Set default image
                profileImage.setImageResource(R.drawable.bee);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (profileImage != null) {
                profileImage.setImageResource(R.drawable.bee);
            }
        }
    }

    private void loadUserName() {
        if (user == null || fstore == null || !isAdded() || getContext() == null) {
            return;
        }

        fstore.collection("Profile").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!isAdded() || getContext() == null || tvName == null) {
                        return;
                    }

                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("fullname");
                        if (name != null && !name.isEmpty()) {
                            tvName.setText(name);
                        } else {
                            tvName.setText("User Name");
                        }
                    } else {
                        tvName.setText("User Name");
                    }
                })
                .addOnFailureListener(e -> {
                    e.printStackTrace();
                    if (isAdded() && getContext() != null && tvName != null) {
                        tvName.setText("User Name");
                        Toast.makeText(requireContext(), "Error fetching profile data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh user data when fragment resumes
        if (isAdded() && getContext() != null && user != null) {
            loadUserData();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // DO NOT use Glide here - it will crash if activity is being destroyed
        // Just null out all view references to prevent memory leaks

        profileImage = null;
        imgProfile = null;
        tvName = null;
        tvProfile = null;
        tvTermsOfService = null;
        tvPrivacyPolicy = null;
        btnLogout = null;
        actionProfile = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        // Close database helper
        if (dbHelper != null) {
            try {
                dbHelper.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            dbHelper = null;
        }

        // Null out other references
        fstore = null;
        user = null;
    }
}