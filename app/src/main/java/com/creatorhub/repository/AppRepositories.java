package com.creatorhub.repository;

import android.content.Context;

import com.creatorhub.data.db.AppDatabase;

/**
 * Simple dependency container: builds each repository once and hands the
 * interface to ViewModels, so the UI never sees Room directly
 * (Dependency Inversion).
 */
public final class AppRepositories {

    private static volatile AppRepositories instance;

    private final ProjectRepository projectRepository;
    private final ShotRepository shotRepository;
    private final ChecklistRepository checklistRepository;
    private final AssetRepository assetRepository;

    private AppRepositories(Context context) {
        AppDatabase db = AppDatabase.get(context);
        this.projectRepository = RoomProjectRepository.create(db);
        this.shotRepository = RoomShotRepository.create(db);
        this.checklistRepository = RoomChecklistRepository.create(db);
        this.assetRepository = RoomAssetRepository.create(db);
    }

    public static AppRepositories get(Context context) {
        if (instance == null) {
            synchronized (AppRepositories.class) {
                if (instance == null) {
                    instance = new AppRepositories(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    /** Test hook: point the container at an in-memory database instance. */
    public static void setInstance(AppDatabase db) {
        instance = new AppRepositories(db);
    }

    /** Test hook: forget the container so the next get() rebuilds it. */
    public static void reset() {
        instance = null;
    }

    private AppRepositories(AppDatabase db) {
        this.projectRepository = RoomProjectRepository.create(db);
        this.shotRepository = RoomShotRepository.create(db);
        this.checklistRepository = RoomChecklistRepository.create(db);
        this.assetRepository = RoomAssetRepository.create(db);
    }

    public ProjectRepository projects() {
        return projectRepository;
    }

    public ShotRepository shots() {
        return shotRepository;
    }

    public ChecklistRepository checklist() {
        return checklistRepository;
    }

    public AssetRepository assets() {
        return assetRepository;
    }
}
