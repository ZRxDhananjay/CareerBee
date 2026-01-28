package com.example.careerbee1.employer;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.careerbee1.Activity.EmployerApplicant;
import com.example.careerbee1.Activity.EmployerManageJob; // ✅ Correct import
import com.example.careerbee1.R;

public class EmpHomeFragment extends Fragment {
    private Button  carDPost,btmanage,appView;
    private CardView cardPost, cardManageJobs, applicant;



    public EmpHomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_emp_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardPost = view.findViewById(R.id.cardPost);
        cardManageJobs = view.findViewById(R.id.cardManageJobs);
        applicant = view.findViewById(R.id.applicant);
        carDPost=view.findViewById(R.id.carDPost);
        appView=view.findViewById(R.id.appView);
        btmanage=view.findViewById(R.id.btmanage);



        cardPost.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new empPostFragment())
                    .addToBackStack(null)
                    .commit();
        });

        cardManageJobs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EmployerManageJob.class);
            startActivity(intent);
        });

        applicant.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EmployerApplicant.class);
            startActivity(intent);
        });
        carDPost.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new empPostFragment())
                    .addToBackStack(null)
                    .commit();
        });
        btmanage.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EmployerManageJob.class);
            startActivity(intent);
        });
        appView.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EmployerApplicant.class);
            startActivity(intent);
        });
    }
}
