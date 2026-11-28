package com.creatorhub.repository;

import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.factory.ProjectTemplate;
import com.creatorhub.pattern.factory.TemplateFactory;

/**
 * One use case: create a project together with the shots and checklist that
 * its template generates.
 */
public class TemplateProjectService {

    private final ProjectRepository projectRepository;
    private final ShotRepository shotRepository;
    private final ChecklistRepository checklistRepository;

    public TemplateProjectService(ProjectRepository projectRepository,
                                  ShotRepository shotRepository,
                                  ChecklistRepository checklistRepository) {
        this.projectRepository = projectRepository;
        this.shotRepository = shotRepository;
        this.checklistRepository = checklistRepository;
    }

    /** @return the id of the new project. Runs synchronously - call off the main thread. */
    public long createFromTemplate(Project project, String templateType) {
        project.templateType = templateType;
        long projectId = projectRepository.insert(project);

        ProjectTemplate template = TemplateFactory.create(templateType);
        for (Shot shot : template.createShots(projectId)) {
            shotRepository.insert(shot);
        }
        for (ChecklistItem item : template.createChecklist(projectId)) {
            checklistRepository.insert(item);
        }
        return projectId;
    }
}
