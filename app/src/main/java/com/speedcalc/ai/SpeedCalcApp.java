package com.speedcalc.ai;

import android.app.Application;

import com.google.android.material.color.DynamicColors;

/**
 * Application class. Entry point for global initialization
 * (DB, Firebase, crash reporting, etc).
 */
public class SpeedCalcApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Apply dynamic colors only when user theme is dark material (safe no-op otherwise)
        DynamicColors.applyToActivitiesIfAvailable(this);

        // TODO: Initialize Firebase here once google-services.json is added.
        // FirebaseApp.initializeApp(this);
    }
}
