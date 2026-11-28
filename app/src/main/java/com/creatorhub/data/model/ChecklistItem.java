package com.creatorhub.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** One tickable item in a project's production checklist (Phase 4). */
@Entity(
        tableName = "checklist_items",
        foreignKeys = @ForeignKey(
                entity = Project.class,
                parentColumns = "id",
                childColumns = "project_id",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("project_id")})
public class ChecklistItem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "project_id")
    public long projectId;

    @ColumnInfo(name = "category")
    public ChecklistCategory category;

    @ColumnInfo(name = "label")
    public String label;

    @ColumnInfo(name = "done")
    public boolean done;

    @ColumnInfo(name = "order_index")
    public int orderIndex;

    public ChecklistItem(ChecklistCategory category, String label) {
        this.category = category;
        this.label = label;
    }
}
