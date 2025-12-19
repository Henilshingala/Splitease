package com.splitease.app;

import android.app.Application;
import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;

/**
 * SplitEaseApplication - Custom Application class to handle app lifecycle
 * Automatically logs out user when app is truly closed (not just activity transitions)
 */
public class SplitEaseApplication extends Application implements Application.ActivityLifecycleCallbacks {

    private int activityReferences = 0;
    private boolean isActivityChangingConfigurations = false;
    private FirebaseAuth mAuth;
    private android.os.Handler logoutHandler;
    private Runnable logoutRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        
        // Initialize handler for delayed logout
        logoutHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        
        // Register activity lifecycle callbacks
        registerActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        // Not needed for our use case
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        if (++activityReferences == 1 && !isActivityChangingConfigurations) {
            // App entered foreground - cancel any pending logout
            android.util.Log.d("SplitEaseApp", "App entered foreground");
            if (logoutRunnable != null) {
                logoutHandler.removeCallbacks(logoutRunnable);
                logoutRunnable = null;
                android.util.Log.d("SplitEaseApp", "Cancelled pending logout");
            }
        }
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        // Not needed for our use case
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        // Not needed for our use case
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        isActivityChangingConfigurations = activity.isChangingConfigurations();
        if (--activityReferences == 0 && !isActivityChangingConfigurations) {
            // App went to background - schedule logout with longer delay to allow for activity transitions
            android.util.Log.d("SplitEaseApp", "App went to background - scheduling logout");
            
            logoutRunnable = () -> {
                // Check if app is still in background
                if (activityReferences == 0 && mAuth != null && mAuth.getCurrentUser() != null) {
                    android.util.Log.d("SplitEaseApp", "App still in background after delay - logging out user");
                    mAuth.signOut();
                }
                logoutRunnable = null;
            };
            
            // Use 10 second delay to allow for activity transitions and prevent premature logout
            logoutHandler.postDelayed(logoutRunnable, 10000);
        }
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        // Not needed for our use case
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
        // Not needed for our use case
    }
}
