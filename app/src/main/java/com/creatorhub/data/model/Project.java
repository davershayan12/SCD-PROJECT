package com.creatorhub.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** A planned video production, from idea to publish. */
@Entity(tableName = "projects")
public class Project {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "title")
    public String title;

    /** e.g. "YouTube", "Reels", "Short film" */
    @ColumnInfo(name = "platform")
    public String platform;

    /** Deadline in epoch millis, or null when not set. */
    @ColumnInfo(name = "deadline")
    public Long deadline;

    @ColumnInfo(name = "thumbnail_path")
    public String thumbnailPath;

    @ColumnInfo(name = "status")
    public Status status;

    /** Per-project script notes (Phase 4), edited with auto-save. */
    @ColumnInfo(name = "script_notes")
    public String scriptNotes;

    /** Template that created this project, e.g. "YouTube" (Phase 3). */
    @ColumnInfo(name = "template_type")
    public String templateType;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public Project() {
        this.status = Status.IDEA;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }

    public void touch() {
        updatedAt = System.currentTimeMillis();
    }
}
