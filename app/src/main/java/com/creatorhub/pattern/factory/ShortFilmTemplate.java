package com.creatorhub.pattern.factory;

import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Shot;

import java.util.ArrayList;
import java.util.List;

/** Narrative short film template. */
public class ShortFilmTemplate implements ProjectTemplate {

    @Override
    public String name() {
        return "Short film";
    }

    @Override
    public List<Shot> createShots(long projectId) {
        List<Shot> shots = new ArrayList<>();
        String[] descriptions = {"Establishing shot", "Character intro", "Inciting incident",
                "Rising action", "Climax", "Resolution"};
        String[] angles = {"Wide", "Medium", "Close-up", "Wide", "Close-up", "Wide"};
        String[] locations = {"Exterior", "Interior", "Interior", "Interior", "Interior", "Exterior"};
        int[] durations = {15, 30, 30, 45, 30, 20};
        for (int i = 0; i < descriptions.length; i++) {
            Shot shot = new Shot();
            shot.projectId = projectId;
            shot.orderIndex = i;
            shot.description = descriptions[i];
            shot.cameraAngle = angles[i];
            shot.location = locations[i];
            shot.durationSec = durations[i];
            shots.add(shot);
        }
        return shots;
    }

    @Override
    public List<ChecklistItem> createChecklist(long projectId) {
        List<ChecklistItem> items = new ArrayList<>();
        String[] labels = {"Location scouting", "Actor release forms", "Score / soundtrack", "Props list"};
        ChecklistCategory[] categories = {ChecklistCategory.PERMISSIONS, ChecklistCategory.PERMISSIONS,
                ChecklistCategory.MUSIC, ChecklistCategory.GRAPHICS};
        for (int i = 0; i < labels.length; i++) {
            ChecklistItem item = new ChecklistItem(categories[i], labels[i]);
            item.projectId = projectId;
            item.orderIndex = i;
            items.add(item);
        }
        return items;
    }
}
