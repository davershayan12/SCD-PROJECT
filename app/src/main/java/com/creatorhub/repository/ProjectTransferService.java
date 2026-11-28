package com.creatorhub.repository;

import android.content.Context;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Folder;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;
import com.creatorhub.util.ProjectSnapshot;
import com.creatorhub.util.ZipUtils;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipOutputStream;

/**
 * ZIP export and import of a full project: project data as JSON plus the
 * asset and shot-image files (Phase 6). Runs synchronously - call it off the
 * main thread.
 */
public class ProjectTransferService {

    public static final String SNAPSHOT_JSON = "project.json";

    private final AppRepositories repos;

    public ProjectTransferService(AppRepositories repos) {
        this.repos = repos;
    }

    /** Builds the zip and returns it, or null on failure. */
    public File exportProject(Context context, long projectId, File targetZip) throws Exception {
        Project project = repos.projects().getById(projectId);
        if (project == null) {
            return null;
        }

        ProjectSnapshot snapshot = new ProjectSnapshot();
        snapshot.project = project;
        snapshot.shots = repos.shots().getForProject(projectId);
        snapshot.checklist = repos.checklist().getForProject(projectId);
        snapshot.folders = repos.assets().getFolders(projectId);
        snapshot.assets = repos.assets().getForProject(projectId);

        // Move ids to 0 so the snapshot stays import-neutral.
        snapshot.project.id = 0;
        for (Shot shot : snapshot.shots) {
            shot.id = 0;
        }
        for (ChecklistItem item : snapshot.checklist) {
            item.id = 0;
        }
        for (Folder folder : snapshot.folders) {
            folder.id = 0;
        }
        for (Asset asset : snapshot.assets) {
            asset.id = 0;
        }

        File exportsDir = new File(context.getCacheDir(), "exports");
        if (!exportsDir.exists()) {
            exportsDir.mkdirs();
        }

        try (FileOutputStream fileOut = new FileOutputStream(targetZip);
             ZipOutputStream zip = new ZipOutputStream(fileOut)) {
            zip.putNextEntry(new java.util.zip.ZipEntry(SNAPSHOT_JSON));
            zip.write(new Gson().toJson(snapshot).getBytes("UTF-8"));
            zip.closeEntry();

            for (String relative : snapshot.referencedFiles()) {
                File source = new File(context.getFilesDir(), relative);
                if (source.exists()) {
                    ZipUtils.addToZip(zip, source, relative);
                }
            }
        }
        return targetZip;
    }

    /**
     * Imports a project from an unzipped snapshot directory. All ids are
     * remapped; files are copied into this app's private storage.
     *
     * @return the id of the imported project.
     */
    public long importFromDirectory(Context context, File snapshotDir) throws Exception {
        File jsonFile = new File(snapshotDir, SNAPSHOT_JSON);
        if (!jsonFile.exists()) {
            throw new IllegalArgumentException("project.json missing");
        }
        StringBuilder json = new StringBuilder();
        try (InputStream in = new FileInputStream(jsonFile)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                json.append(new String(buffer, 0, read, "UTF-8"));
            }
        }
        ProjectSnapshot snapshot = new Gson().fromJson(json.toString(), ProjectSnapshot.class);
        if (snapshot == null || snapshot.project == null) {
            throw new IllegalArgumentException("Corrupt project.json");
        }

        Project project = snapshot.project;
        project.id = 0;
        project.templateType = snapshot.project.templateType;
        long newProjectId = repos.projects().insert(project);

        // Folders first, with old-id → new-id remapping (they form a tree).
        Map<Long, Long> folderIdMap = new HashMap<>();
        for (Folder folder : snapshot.folders) {
            long oldId = folder.id;
            folder.id = 0;
            folder.projectId = newProjectId;
            folder.parentId = folder.parentId == null ? null : folderIdMap.get(folder.parentId);
            long newId = repos.assets().insert(folder);
            folderIdMap.put(oldId, newId);
        }

        // Files: copy from the snapshot into app storage under fresh names.
        Map<String, String> copiedFiles = new HashMap<>();
        for (String relative : snapshot.referencedFiles()) {
            File source = new File(snapshotDir, relative);
            if (!source.exists()) {
                continue;
            }
            String subDir = relative.startsWith("shots/") ? "shots" : "assets";
            File copied = copyInto(context, source, subDir, new File(relative).getName());
            if (copied != null) {
                copiedFiles.put(relative, copied.getAbsolutePath());
            }
        }

        for (Shot shot : snapshot.shots) {
            shot.id = 0;
            shot.projectId = newProjectId;
            if (shot.imagePath != null) {
                String copied = copiedFiles.get("shots/" + new File(shot.imagePath).getName());
                shot.imagePath = copied;
            }
            repos.shots().insert(shot);
        }

        for (ChecklistItem item : snapshot.checklist) {
            item.id = 0;
            item.projectId = newProjectId;
            repos.checklist().insert(item);
        }

        for (Asset asset : snapshot.assets) {
            asset.id = 0;
            asset.projectId = newProjectId;
            asset.folderId = asset.folderId == null ? null : folderIdMap.get(asset.folderId);
            if (asset.path != null) {
                String copied = copiedFiles.get("assets/" + new File(asset.path).getName());
                asset.path = copied;
            }
            repos.assets().insert(asset);
        }

        return newProjectId;
    }

    private File copyInto(Context context, File source, String subDir, String name) {
        File dir = new File(context.getFilesDir(), subDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File target = new File(dir, System.currentTimeMillis() + "_" + name);
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            return target;
        } catch (Exception e) {
            return null;
        }
    }
}
