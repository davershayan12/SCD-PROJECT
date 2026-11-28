package com.creatorhub.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard data (Phase 8): counts per pipeline stage and upcoming deadlines,
 * derived from the project list (Observer pattern).
 */
public class DashboardViewModel extends AndroidViewModel {

    private final MediatorLiveData<int[]> stageCounts = new MediatorLiveData<>();
    private final MediatorLiveData<List<Project>> dueSoon = new MediatorLiveData<>();

    public DashboardViewModel(Application application) {
        super(application);
        LiveData<List<Project>> source = AppRepositories.get(application).projects().observeAll();
        stageCounts.addSource(source, this::recompute);
        dueSoon.addSource(source, this::recompute);
    }

    /** int[4]: number of projects in IDEA, SHOOT, EDIT, PUBLISH. */
    public LiveData<int[]> stageCounts() {
        return stageCounts;
    }

    /** Projects with a deadline within the next 7 days that are not published. */
    public LiveData<List<Project>> dueSoon() {
        return dueSoon;
    }

    private void recompute(List<Project> projects) {
        int[] counts = new int[Status.values().length];
        List<Project> due = new ArrayList<>();
        long horizon = DateUtils.daysFromNow(7);
        for (Project project : projects == null ? new ArrayList<Project>() : projects) {
            if (project.status != null) {
                counts[project.status.ordinal()]++;
            }
            if (project.deadline != null && project.deadline <= horizon
                    && project.status != Status.PUBLISH) {
                due.add(project);
            }
        }
        // Sort soonest deadline first.
        due.sort((a, b) -> Long.compare(a.deadline, b.deadline));
        stageCounts.setValue(counts);
        dueSoon.setValue(due);
    }
}
