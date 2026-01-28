package com.example.careerbee1.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.careerbee1.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Login extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private TextView tvSignUp;
    private Button btnLogin;

    private FirebaseAuth auth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());

        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        auth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");


        tvSignUp.setOnClickListener(v -> startActivity(new Intent(Login.this, Signup.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(Login.this, "Please enter Email and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(email, password);
        });
    }

    private void loginUser(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user == null) return;

                        String userId = user.getUid();
                        usersRef.child(userId).get().addOnSuccessListener(snapshot -> {
                            if (snapshot.exists() && snapshot.child("userType").exists()) {
                                String userType = snapshot.child("userType").getValue(String.class);
                                if (userType == null) userType = "";


                                SharedPreferences prefs = getSharedPreferences("CareerBeePrefs", MODE_PRIVATE);
                                prefs.edit().putString("userType", userType).apply();

                                Toast.makeText(Login.this, "Login Successful", Toast.LENGTH_SHORT).show();


                                if ("JobSeeker".equalsIgnoreCase(userType)) {
                                    startActivity(new Intent(Login.this, MainPage.class));
                                } else if ("Employer".equalsIgnoreCase(userType)) {
                                    startActivity(new Intent(Login.this, EmployerPage.class));
                                }
                                finish();
                            } else {
                                Toast.makeText(Login.this, "UserType not set in database", Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(e -> {
                            Toast.makeText(Login.this, "Failed to fetch userType: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });

                    } else {
                        Toast.makeText(Login.this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            SharedPreferences prefs = getSharedPreferences("CareerBeePrefs", MODE_PRIVATE);
            String userType = prefs.getString("userType", "");

            if ("JobSeeker".equalsIgnoreCase(userType)) {
                startActivity(new Intent(Login.this, MainPage.class));
                finish();
            } else if ("Employer".equalsIgnoreCase(userType)) {
                startActivity(new Intent(Login.this, EmployerPage.class));
                finish();
            }
        }
    }
}
