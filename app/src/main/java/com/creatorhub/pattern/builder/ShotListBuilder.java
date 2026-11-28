package com.creatorhub.pattern.builder;

import com.creatorhub.data.model.Shot;

/**
 * Builder pattern for shot lists: shots are assembled one by one and the
 * builder keeps the order index correct.
 */
public class ShotListBuilder {

    private final long projectId;
    private final java.util.List<Shot> shots = new java.util.ArrayList<>();

    public ShotListBuilder(long projectId) {
        this.projectId = projectId;
    }

    public ShotListBuilder addShot(String description, String cameraAngle, String location, int durationSec) {
        Shot shot = new Shot();
        shot.projectId = projectId;
        shot.orderIndex = shots.size();
        shot.description = description;
        shot.cameraAngle = cameraAngle;
        shot.location = location;
        shot.durationSec = Math.max(1, durationSec);
        shots.add(shot);
        return this;
    }

    public ShotListBuilder addShot(String description) {
        return addShot(description, "Medium", "Studio", 5);
    }

    public int size() {
        return shots.size();
    }

    /** @return the finished list with correct order indexes. */
    public java.util.List<Shot> build() {
        for (int i = 0; i < shots.size(); i++) {
            shots.get(i).orderIndex = i;
        }
        return new java.util.ArrayList<>(shots);
    }
}
