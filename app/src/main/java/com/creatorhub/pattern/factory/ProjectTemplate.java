package com.creatorhub.pattern.factory;

import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Shot;

import java.util.List;

/**
 * Template interface (Factory pattern): each platform knows which shots and
 * checklist a new project starts with.
 */
public interface ProjectTemplate {

    /** The name shown in the template picker, e.g. "YouTube". */
    String name();

    /** Shot list generated for a freshly created project. */
    List<Shot> createShots(long projectId);

    /** Production checklist generated for a freshly created project. */
    List<ChecklistItem> createChecklist(long projectId);
}
