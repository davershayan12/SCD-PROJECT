package com.creatorhub.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;
import com.creatorhub.pattern.command.StatusTransitions;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.ProjectRepository;
import com.creatorhub.repository.Repositories;

import java.util.List;

/**
 * MVVM: the UI observes {@link LiveData} from the repository (Observer
 * pattern) and calls use-case methods here. No Room types leak through.
 */
public class ProjectViewModel extends AndroidViewModel {

    private final ProjectRepository repository;
    private final LiveData<List<Project>> allProjects;

    private final MutableLiveData<Long> selectedProjectId = new MutableLiveData<>();
    private final MediatorLiveData<List<Project>> visibleProjects = new MediatorLiveData<>();

    public ProjectViewModel(Application application) {
        this(application, AppRepositories.get(application).projects());
    }

    /** Test-friendly constructor with an injected repository. */
    ProjectViewModel(Application application, ProjectRepository repository) {
        super(application);
        this.repository = repository;
        allProjects = repository.observeAll();
        visibleProjects.addSource(allProjects, visibleProjects::setValue);
    }

    public LiveData<List<Project>> projects() {
        return visibleProjects;
    }

    public LiveData<Long> selectedProjectId() {
        return selectedProjectId;
    }

    /** Simple filter used by the status board tabs. */
    public void filterByStatus(Status status) {
        visibleProjects.removeSource(allProjects);
        if (status == null) {
            visibleProjects.addSource(allProjects, visibleProjects::setValue);
        } else {
            visibleProjects.addSource(allProjects, projects -> {
                java.util.ArrayList<Project> filtered = new java.util.ArrayList<>();
                for (Project p : projects) {
                    if (p.status == status) {
                        filtered.add(p);
                    }
                }
                visibleProjects.setValue(filtered);
            });
        }
    }

    public void create(Project project) {
        Repositories.runAsync(() -> repository.insert(project));
    }

    /**
     * Creates a project together with the shots and checklist its template
     * generates (Phase 3).
     */
    public void createWithTemplate(Project project, String templateType) {
        AppRepositories repos = AppRepositories.get(getApplication());
        Repositories.runAsync(() -> new com.creatorhub.repository.TemplateProjectService(
                repository, repos.shots(), repos.checklist()).createFromTemplate(project, templateType));
    }

    public void update(Project project) {
        Repositories.runAsync(() -> repository.update(project));
    }

    /** Auto-save for the script notes tab. */
    public void saveScriptNotes(long projectId, String notes) {
        Repositories.runAsync(() -> repository.saveScriptNotes(projectId, notes));
    }

    public void delete(Project project) {
        Repositories.runAsync(() -> repository.delete(project));
    }

    public void select(long projectId) {
        selectedProjectId.setValue(projectId);
    }

    public void loadProject(long projectId, androidx.lifecycle.Observer<Project> callback) {
        // One-shot read on the background thread, result on the main thread.
        Repositories.runAsync(() -> {
            Project project = repository.getById(projectId);
            android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
            main.post(() -> callback.onChanged(project));
        });
    }

    /** Moves a project to the next pipeline stage (business rules in {@link StatusTransitions}). */
    public void moveToNextStage(Project project) {
        if (project == null || !StatusTransitions.canMoveForward(project.status)) {
            return;
        }
        Status next = StatusTransitions.next(project.status);
        Repositories.runAsync(() -> repository.updateStatus(project.id, next.ordinal()));
    }

    /** Moves a project back to the previous stage. */
    public void moveToPreviousStage(Project project) {
        if (project == null || !StatusTransitions.canMoveBackward(project.status)) {
            return;
        }
        Status previous = project.status.previous();
        Repositories.runAsync(() -> repository.updateStatus(project.id, previous.ordinal()));
    }
}
