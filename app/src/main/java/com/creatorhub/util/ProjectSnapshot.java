package com.creatorhub.util;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Folder;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;

import java.util.ArrayList;
import java.util.List;

/** Serialisable full-project snapshot: data as JSON, files next to it in the zip. */
public class ProjectSnapshot {

    public Project project;
    public List<Shot> shots = new ArrayList<>();
    public List<ChecklistItem> checklist = new ArrayList<>();
    public List<Folder> folders = new ArrayList<>();
    public List<Asset> assets = new ArrayList<>();

    /** Files referenced by the snapshot, as zip-relative paths ("assets/x.png"). */
    public List<String> referencedFiles() {
        List<String> files = new ArrayList<>();
        for (Asset asset : assets) {
            if (asset.path != null) {
                files.add("assets/" + new java.io.File(asset.path).getName());
            }
        }
        for (Shot shot : shots) {
            if (shot.imagePath != null) {
                files.add("shots/" + new java.io.File(shot.imagePath).getName());
            }
        }
        if (project != null && project.thumbnailPath != null) {
            files.add("assets/" + new java.io.File(project.thumbnailPath).getName());
        }
        return files;
    }
}
