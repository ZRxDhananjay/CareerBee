package com.example.careerbee1.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.example.careerbee1.R;


import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.airbnb.lottie.LottieAnimationView;

public class MainActivity extends AppCompatActivity {

    private LottieAnimationView careerAnimation;
    private CardView mainCard;
    private View logoContainer;
    private TextView titleText, subtitleText, brandingText, loadingText;
    private ProgressBar loadingProgress;
    private View particle1, particle2, particle3;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_main);


        initViews();

        startAnimations();


        startLoadingProgress();


        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, Login.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3500);
    }

    private void initViews() {
        // Initialize all views
        careerAnimation = findViewById(R.id.careerAnimation);
        mainCard = findViewById(R.id.mainCard);
        logoContainer = findViewById(R.id.logoContainer);
        titleText = findViewById(R.id.titleText);
        subtitleText = findViewById(R.id.subtitleText);
        brandingText = findViewById(R.id.brandingText);
        loadingText = findViewById(R.id.loadingText);
        loadingProgress = findViewById(R.id.loadingProgress);
        particle1 = findViewById(R.id.particle1);
        particle2 = findViewById(R.id.particle2);
        particle3 = findViewById(R.id.particle3);
    }

    private void startAnimations() {
        mainCard.setScaleX(0.8f);
        mainCard.setScaleY(0.8f);
        mainCard.setAlpha(0f);
        mainCard.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(800)
                .setInterpolator(new OvershootInterpolator())
                .start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ObjectAnimator scaleXAnim = ObjectAnimator.ofFloat(logoContainer, "scaleX", 1f, 1.1f, 1f);
            ObjectAnimator scaleYAnim = ObjectAnimator.ofFloat(logoContainer, "scaleY", 1f, 1.1f, 1f);
            scaleXAnim.setDuration(1000);
            scaleYAnim.setDuration(1000);
            scaleXAnim.setRepeatCount(ValueAnimator.INFINITE);
            scaleYAnim.setRepeatCount(ValueAnimator.INFINITE);
            scaleXAnim.start();
            scaleYAnim.start();
        }, 800);
        titleText.setTranslationY(-20f);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            titleText.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }, 1000);

        subtitleText.setTranslationY(-20f);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            subtitleText.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }, 1200);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            careerAnimation.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(600)
                    .setInterpolator(new OvershootInterpolator())
                    .start();
        }, 1400);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            brandingText.animate()
                    .alpha(1f)
                    .setDuration(600)
                    .start();
        }, 1600);

        animateParticles();
    }

    private void animateParticles() {
        ObjectAnimator particle1Anim = ObjectAnimator.ofFloat(particle1, "translationY", 0f, -50f, 0f);
        particle1Anim.setDuration(3000);
        particle1Anim.setRepeatCount(ValueAnimator.INFINITE);
        particle1Anim.setInterpolator(new AccelerateDecelerateInterpolator());
        particle1Anim.start();


        ObjectAnimator particle1Alpha = ObjectAnimator.ofFloat(particle1, "alpha", 0.3f, 0.6f, 0.3f);
        particle1Alpha.setDuration(3000);
        particle1Alpha.setRepeatCount(ValueAnimator.INFINITE);
        particle1Alpha.start();


        ObjectAnimator particle2Anim = ObjectAnimator.ofFloat(particle2, "rotation", 0f, 360f);
        particle2Anim.setDuration(8000);
        particle2Anim.setRepeatCount(ValueAnimator.INFINITE);
        particle2Anim.start();


        ObjectAnimator particle2Scale = ObjectAnimator.ofFloat(particle2, "scaleX", 1f, 1.2f, 1f);
        ObjectAnimator particle2ScaleY = ObjectAnimator.ofFloat(particle2, "scaleY", 1f, 1.2f, 1f);
        particle2Scale.setDuration(4000);
        particle2ScaleY.setDuration(4000);
        particle2Scale.setRepeatCount(ValueAnimator.INFINITE);
        particle2ScaleY.setRepeatCount(ValueAnimator.INFINITE);
        particle2Scale.start();
        particle2ScaleY.start();

        // Particle 3 - Float left and right
        ObjectAnimator particle3Anim = ObjectAnimator.ofFloat(particle3, "translationX", 0f, 30f, 0f);
        particle3Anim.setDuration(4000);
        particle3Anim.setRepeatCount(ValueAnimator.INFINITE);
        particle3Anim.setInterpolator(new AccelerateDecelerateInterpolator());
        particle3Anim.start();

        // Particle 3 - Fade animation
        ObjectAnimator particle3Alpha = ObjectAnimator.ofFloat(particle3, "alpha", 0.25f, 0.5f, 0.25f);
        particle3Alpha.setDuration(4000);
        particle3Alpha.setRepeatCount(ValueAnimator.INFINITE);
        particle3Alpha.start();
    }

    private void startLoadingProgress() {

        ValueAnimator progressAnimator = ValueAnimator.ofInt(0, 100);
        progressAnimator.setDuration(3000);
        progressAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        progressAnimator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            loadingProgress.setProgress(progress);

            // Update loading text based on progress
            if (progress < 30) {
                loadingText.setText("Loading amazing opportunities...");
            } else if (progress < 60) {
                loadingText.setText("Preparing your dashboard...");
            } else if (progress < 90) {
                loadingText.setText("Almost there...");
            } else {
                loadingText.setText("Ready to go!");
            }
        });

        progressAnimator.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up animations if activity is destroyed
        if (careerAnimation != null) {
            careerAnimation.cancelAnimation();
        }
    }
}
