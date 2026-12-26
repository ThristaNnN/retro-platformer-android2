package com.retro.platformer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

final class CrashReporter {
    private static final String FILE_NAME = "crash.log";

    private CrashReporter() {
    }

    static void install(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
                writer.println("Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
                writer.println(Build.MANUFACTURER + " " + Build.MODEL);
                writer.println("Thread: " + thread.getName());
                throwable.printStackTrace(writer);
            } catch (IOException error) {
                file.delete();
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    static boolean showPreviousCrash(Activity activity) {
        File file = new File(activity.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            return false;
        }
        String message;
        try {
            message = read(file);
        } catch (IOException error) {
            file.delete();
            return false;
        }
        if (message.trim().isEmpty()) {
            file.delete();
            return false;
        }
        new AlertDialog.Builder(activity)
                .setTitle("Erreur du jeu")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Fermer", (dialog, which) -> {
                    file.delete();
                    activity.finish();
                })
                .show();
        return true;
    }

    private static String read(File file) throws IOException {
        StringBuilder message = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                message.append(line).append('\n');
            }
        }
        return message.toString();
    }
}
