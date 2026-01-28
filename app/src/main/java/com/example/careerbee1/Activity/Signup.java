package com.example.careerbee1.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.careerbee1.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Signup extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignUp;
    private RadioButton rbJobSeeker, rbEmployer;

    private FirebaseAuth auth;
    private FirebaseFirestore fstore;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_singup);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        rbJobSeeker = findViewById(R.id.rbJobSeeker);
        rbEmployer = findViewById(R.id.rbEmployer);

        auth = FirebaseAuth.getInstance();
        fstore = FirebaseFirestore.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    Toast.makeText(Signup.this, "Email and Password required", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userType = rbJobSeeker.isChecked() ? "JobSeeker" :
                        rbEmployer.isChecked() ? "Employer" : "";

                if (userType.isEmpty()) {
                    Toast.makeText(Signup.this, "Please select user type", Toast.LENGTH_SHORT).show();
                    return;
                }

                createUser(email, password, userType);
            }
        });
    }

    private void createUser(String email, String password, String userType) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user == null) return;

                        String userId = user.getUid();


                        Map<String, Object> userInfo = new HashMap<>();
                        userInfo.put("email", email);
                        userInfo.put("userType", userType);

                        usersRef.child(userId).setValue(userInfo);


                        SharedPreferences prefs = getSharedPreferences("CareerBeePrefs", MODE_PRIVATE);
                        prefs.edit().putString("userType", userType).apply();

                        Toast.makeText(Signup.this, "Account created", Toast.LENGTH_SHORT).show();


                        if ("JobSeeker".equalsIgnoreCase(userType)) {
                            startActivity(new Intent(Signup.this, MainPage.class));
                        } else {
                            startActivity(new Intent(Signup.this, EmployerPage.class));
                        }


                        finishAffinity();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Signup.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
