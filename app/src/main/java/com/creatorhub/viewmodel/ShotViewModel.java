package com.creatorhub.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.creatorhub.data.model.Shot;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.Repositories;
import com.creatorhub.repository.ShotRepository;

import java.util.ArrayList;
import java.util.List;

/** Shot list state for one project, plus reorder business rules. */
public class ShotViewModel extends AndroidViewModel {

    private final ShotRepository repository;
    private final MutableLiveData<List<Shot>> shots = new MutableLiveData<>();
    private final MutableLiveData<Long> projectId = new MutableLiveData<>();

    public ShotViewModel(Application application) {
        super(application);
        repository = AppRepositories.get(application).shots();
    }

    public LiveData<List<Shot>> shots() {
        return shots;
    }

    public void loadForProject(long id) {
        projectId.setValue(id);
        shots.removeSource(shots);
        // Observe the database so list, storyboard and runtime stay in sync.
        shots.addSource(repository.observeForProject(id), shots::setValue);
    }

    /** One-shot read with the result delivered on the main thread. */
    public void loadShot(long shotId, androidx.lifecycle.Observer<Shot> callback) {
        Repositories.runAsync(() -> {
            Shot shot = repository.getById(shotId);
            new android.os.Handler(android.os.Looper.getMainLooper())
                    .post(() -> callback.onChanged(shot));
        });
    }

    public void insert(Shot shot) {
        Repositories.runAsync(() -> {
            shot.orderIndex = repository.countForProject(shot.projectId);
            repository.insert(shot);
        });
    }

    public void update(Shot shot) {
        Repositories.runAsync(() -> repository.update(shot));
    }

    public void delete(Shot shot) {
        Repositories.runAsync(() -> {
            repository.delete(shot);
            reindexAfterChange(shot.projectId);
        });
    }

    /** Moves a shot one position up. */
    public void moveUp(Shot shot) {
        Repositories.runAsync(() -> reorder(shot, shot.orderIndex, shot.orderIndex - 1));
    }

    /** Moves a shot one position down. */
    public void moveDown(Shot shot) {
        Repositories.runAsync(() -> reorder(shot, shot.orderIndex, shot.orderIndex + 1));
    }

    /** Reorders after a drag and drop; {@code from}/{@code to} are list indexes. */
    public void reorder(int from, int to) {
        Long id = projectId.getValue();
        List<Shot> current = shots.getValue();
        if (id == null || current == null || from < 0 || to < 0 || from >= current.size() || to >= current.size()) {
            return;
        }
        List<Shot> reordered = new ArrayList<>(current);
        Shot moved = reordered.remove(from);
        reordered.add(to, moved);
        applyOrder(id, reordered);
    }

    /** Total estimated runtime of the whole list, in seconds. */
    public int totalRuntimeSec(List<Shot> list) {
        if (list == null) {
            return 0;
        }
        int total = 0;
        for (Shot shot : list) {
            total += shot.durationSec;
        }
        return total;
    }

    private void reorder(Shot shot, int from, int to) {
        List<Shot> current = repository.getForProject(shot.projectId);
        if (from < 0 || from >= current.size() || to < 0 || to >= current.size()) {
            return;
        }
        Shot moved = current.remove(from);
        current.add(Math.min(to, current.size()), moved);
        applyOrder(shot.projectId, current);
    }

    private void reindexAfterChange(long projectId) {
        applyOrder(projectId, repository.getForProject(projectId));
    }

    private void applyOrder(long projectId, List<Shot> ordered) {
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).orderIndex = i;
        }
        repository.updateAll(ordered);
    }
}
