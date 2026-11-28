package com.creatorhub.pattern.builder;

import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;

/**
 * Builder pattern: step-by-step construction of a {@link Project} instead of
 * a long constructor.
 */
public class ProjectBuilder {

    private final Project project = new Project();

    public ProjectBuilder title(String title) {
        project.title = title;
        return this;
    }

    public ProjectBuilder platform(String platform) {
        project.platform = platform;
        return this;
    }

    public ProjectBuilder deadline(long epochMillis) {
        project.deadline = epochMillis;
        return this;
    }

    public ProjectBuilder thumbnailPath(String path) {
        project.thumbnailPath = path;
        return this;
    }

    public ProjectBuilder status(Status status) {
        project.status = status;
        return this;
    }

    public ProjectBuilder scriptNotes(String notes) {
        project.scriptNotes = notes;
        return this;
    }

    public ProjectBuilder templateType(String templateType) {
        project.templateType = templateType;
        return this;
    }

    /** Validates the minimum required data and returns the finished project. */
    public Project build() {
        if (project.title == null || project.title.trim().isEmpty()) {
            throw new IllegalStateException("A project needs a title");
        }
        project.title = project.title.trim();
        return project;
    }
}
