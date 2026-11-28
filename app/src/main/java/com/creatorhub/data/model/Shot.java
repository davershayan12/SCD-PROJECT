package com.creatorhub.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One shot in a project's shot list. {@link #orderIndex} defines the position
 * in the list and in the storyboard (Phase 7).
 */
@Entity(
        tableName = "shots",
        foreignKeys = @ForeignKey(
                entity = Project.class,
                parentColumns = "id",
                childColumns = "project_id",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("project_id")})
public class Shot {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "project_id")
    public long projectId;

    @ColumnInfo(name = "order_index")
    public int orderIndex;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "camera_angle")
    public String cameraAngle;

    @ColumnInfo(name = "location")
    public String location;

    @ColumnInfo(name = "done")
    public boolean done;

    /** Storyboard duration in seconds (Phase 7). */
    @ColumnInfo(name = "duration_sec")
    public int durationSec;

    /** Storyboard caption (Phase 7). */
    @ColumnInfo(name = "caption")
    public String caption;

    /** Image captured for the storyboard frame (Phase 7). */
    @ColumnInfo(name = "image_path")
    public String imagePath;

    public Shot() {
        this.durationSec = 5;
    }
}
