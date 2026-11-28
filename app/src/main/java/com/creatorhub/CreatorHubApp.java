package com.creatorhub;

import android.app.Application;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.creatorhub.reminder.DeadlineReminderWorker;

import java.util.concurrent.TimeUnit;

/**
 * Application class: creates the notification channel and schedules the
 * daily deadline check (Phase 8).
 */
public class CreatorHubApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DeadlineReminderWorker.createChannel(this);

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "deadline_check",
                ExistingPeriodicWorkPolicy.KEEP,
                new PeriodicWorkRequest.Builder(DeadlineReminderWorker.class, 12, TimeUnit.HOURS)
                        .build());
    }
}
