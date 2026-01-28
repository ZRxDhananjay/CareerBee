package com.example.careerbee1.Activity;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.careerbee1.R;
import com.example.careerbee1.employer.EmpHomeFragment;
import com.example.careerbee1.employer.JobListFragment;
import com.example.careerbee1.employer.empPostFragment;
import com.example.careerbee1.Fragment.YouFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EmployerPage extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_employer_page);

        bottomNavigationView = findViewById(R.id.bottom_navigation);


        loadFragment(new EmpHomeFragment());


        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new EmpHomeFragment();
            } else if (id == R.id.nav_jobpost) {
                selectedFragment = new empPostFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new YouFragment();

            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }

            return true;
        });


        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
