package com.creatorhub.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * A file inside a project library. The file itself is copied into app storage
 * on import (Phase 5) and {@link #path} always points at that local copy.
 */
@Entity(
        tableName = "assets",
        foreignKeys = {
                @ForeignKey(
                        entity = Project.class,
                        parentColumns = "id",
                        childColumns = "project_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(
                        entity = Folder.class,
                        parentColumns = "id",
                        childColumns = "folder_id",
                        onDelete = ForeignKey.SET_NULL)},
        indices = {@Index("project_id"), @Index("folder_id")})
public class Asset {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "project_id")
    public long projectId;

    /** Null when the asset sits at the library root. */
    @ColumnInfo(name = "folder_id")
    public Long folderId;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "type")
    public AssetType type;

    /** Absolute path of the copied file inside app storage. */
    @ColumnInfo(name = "path")
    public String path;

    @ColumnInfo(name = "size")
    public long size;

    @ColumnInfo(name = "tag")
    public AssetTag tag;

    /** Optional note, e.g. who the asset is for. */
    @ColumnInfo(name = "note")
    public String note;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Asset() {
        this.createdAt = System.currentTimeMillis();
    }
}
