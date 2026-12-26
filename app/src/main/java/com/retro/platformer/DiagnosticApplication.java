package com.retro.platformer;

import android.app.Application;

public final class DiagnosticApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CrashReporter.install(this);
    }
}
