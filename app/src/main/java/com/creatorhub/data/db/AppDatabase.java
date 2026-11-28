package com.creatorhub.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Folder;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;

/**
 * Singleton (double-checked locking): exactly one database instance for the
 * whole app.
 */
@Database(
        entities = {
                Project.class,
                Shot.class,
                ChecklistItem.class,
                Folder.class,
                Asset.class},
        version = 1,
        exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "creator_hub.db";

    private static volatile AppDatabase instance;

    public abstract ProjectDao projectDao();

    public abstract ShotDao shotDao();

    public abstract ChecklistItemDao checklistItemDao();

    public abstract FolderDao folderDao();

    public abstract AssetDao assetDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
