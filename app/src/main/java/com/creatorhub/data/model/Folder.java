package com.creatorhub.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * A library folder. {@code parentId} points at the containing folder, which
 * makes the library a tree: the Composite pattern (Phase 5).
 */
@Entity(
        tableName = "folders",
        foreignKeys = {
                @ForeignKey(
                        entity = Project.class,
                        parentColumns = "id",
                        childColumns = "project_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(
                        entity = Folder.class,
                        parentColumns = "id",
                        childColumns = "parent_id",
                        onDelete = ForeignKey.CASCADE)},
        indices = {@Index("project_id"), @Index("parent_id")})
public class Folder {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "project_id")
    public long projectId;

    /** Null for a top-level folder. */
    @ColumnInfo(name = "parent_id")
    public Long parentId;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Folder(long projectId, Long parentId, String name) {
        this.projectId = projectId;
        this.parentId = parentId;
        this.name = name;
        this.createdAt = System.currentTimeMillis();
    }
}
