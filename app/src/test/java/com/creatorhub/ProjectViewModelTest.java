package com.creatorhub;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;
import com.creatorhub.repository.ProjectRepository;
import com.creatorhub.viewmodel.ProjectViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

/**
 * Mockito test (Phase 9): the ViewModel talks to a mocked repository, so the
 * business rules are verified without a database.
 */
public class ProjectViewModelTest {

    @Rule
    public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    @Mock
    Application application;

    @Mock
    ProjectRepository repository;

    private ProjectViewModel viewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        MutableLiveData<List<Project>> empty = new MutableLiveData<>(new ArrayList<>());
        when(repository.observeAll()).thenReturn(empty);
        viewModel = new ProjectViewModel(application, repository);
    }

    @Test
    public void moveToNextStageSavesTheNextStatus() {
        Project project = new Project();
        project.id = 5;
        project.status = Status.IDEA;

        viewModel.moveToNextStage(project);

        verify(repository, timeout(1000)).updateStatus(5L, Status.SHOOT.ordinal());
    }

    @Test
    public void moveToNextStageIsRejectedAtPublish() {
        Project project = new Project();
        project.id = 6;
        project.status = Status.PUBLISH;

        viewModel.moveToNextStage(project);

        verify(repository, never()).updateStatus(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    public void deleteGoesToTheRepository() {
        Project project = new Project();
        project.id = 9;

        viewModel.delete(project);

        verify(repository, timeout(1000)).delete(project);
    }

    @Test
    public void nullProjectIsIgnored() {
        viewModel.moveToNextStage(null);
        viewModel.moveToPreviousStage(null);

        verify(repository, never()).updateStatus(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyInt());
    }
}
