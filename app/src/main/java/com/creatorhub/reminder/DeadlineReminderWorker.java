package com.creatorhub.reminder;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.ui.ProjectDetailActivity;
import com.creatorhub.util.DateUtils;
import com.creatorhub.util.SettingsUtil;

import java.util.List;

/**
 * WorkManager job (Phase 8): checks the deadlines and reminds the user
 * {@code leadDays} before a project is due.
 */
public class DeadlineReminderWorker extends Worker {

    public static final String CHANNEL_ID = "deadline_reminders";
    private static final String KEY_LAST_REMINDER = "last_reminder_project_ids";

    public DeadlineReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Deadline reminders",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Reminds you before a project's deadline");
            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        int leadDays = SettingsUtil.reminderLeadDays(context);
        long until = DateUtils.daysFromNow(leadDays);

        List<Project> due = AppRepositories.get(context).projects().findDueBefore(until);
        for (Project project : due) {
            if (project.deadline == null) {
                continue;
            }
            if (alreadyReminded(context, project.id)) {
                continue;
            }
            notify(context, project);
            markReminded(context, project.id);
        }
        return Result.success();
    }

    private void notify(Context context, Project project) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            // Android 13+: without permission we keep the "due soon" dashboard list.
            return;
        }
        Intent open = new Intent(context, ProjectDetailActivity.class);
        open.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.id);
        PendingIntent pending = PendingIntent.getActivity(context, (int) project.id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        int days = DateUtils.daysUntil(project.deadline);
        String when = days <= 0 ? "due today" : "due in " + days + " day(s)";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_video)
                .setContentTitle(project.title)
                .setContentText("Deadline " + when + " - stage " + project.status)
                .setContentIntent(pending)
                .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) project.id, builder.build());
        }
    }

    private boolean alreadyReminded(Context context, long projectId) {
        return context.getSharedPreferences("creator_hub_settings", Context.MODE_PRIVATE)
                .getStringSet(KEY_LAST_REMINDER, null) != null
                && context.getSharedPreferences("creator_hub_settings", Context.MODE_PRIVATE)
                .getStringSet(KEY_LAST_REMINDER, null).contains(String.valueOf(projectId));
    }

    private void markReminded(Context context, long projectId) {
        java.util.Set<String> reminded =
                context.getSharedPreferences("creator_hub_settings", Context.MODE_PRIVATE)
                        .getStringSet(KEY_LAST_REMINDER, new java.util.HashSet<>());
        java.util.Set<String> copy = new java.util.HashSet<>(reminded == null
                ? new java.util.HashSet<>() : reminded);
        copy.add(String.valueOf(projectId));
        context.getSharedPreferences("creator_hub_settings", Context.MODE_PRIVATE)
                .edit().putStringSet(KEY_LAST_REMINDER, copy).apply();
    }
}
