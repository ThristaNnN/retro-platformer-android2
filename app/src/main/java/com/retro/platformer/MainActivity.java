package com.retro.platformer;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (CrashReporter.showPreviousCrash(this)) {
            return;
        }
        Intent intent = new Intent();
        intent.setClassName(getPackageName(), "com.retro.platformer.GameActivity");
        startActivity(intent);
        finish();
    }
}
