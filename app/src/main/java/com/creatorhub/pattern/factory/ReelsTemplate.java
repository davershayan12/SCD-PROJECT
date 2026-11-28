package com.creatorhub.pattern.factory;

import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Shot;

import java.util.ArrayList;
import java.util.List;

/** Short vertical social video template. */
public class ReelsTemplate implements ProjectTemplate {

    @Override
    public String name() {
        return "Reels";
    }

    @Override
    public List<Shot> createShots(long projectId) {
        List<Shot> shots = new ArrayList<>();
        String[] descriptions = {"Hook (0-2s)", "Quick tip 1", "Quick tip 2", "Quick tip 3", "Loop back to hook"};
        String[] angles = {"Close-up", "Medium", "Medium", "Medium", "Close-up"};
        int[] durations = {2, 6, 6, 6, 3};
        for (int i = 0; i < descriptions.length; i++) {
            Shot shot = new Shot();
            shot.projectId = projectId;
            shot.orderIndex = i;
            shot.description = descriptions[i];
            shot.cameraAngle = angles[i];
            shot.location = "On the go";
            shot.durationSec = durations[i];
            shots.add(shot);
        }
        return shots;
    }

    @Override
    public List<ChecklistItem> createChecklist(long projectId) {
        List<ChecklistItem> items = new ArrayList<>();
        String[] labels = {"Vertical 9:16 clips", "Trending audio", "On-screen captions font"};
        ChecklistCategory[] categories = {ChecklistCategory.FOOTAGE, ChecklistCategory.MUSIC,
                ChecklistCategory.FONTS};
        for (int i = 0; i < labels.length; i++) {
            ChecklistItem item = new ChecklistItem(categories[i], labels[i]);
            item.projectId = projectId;
            item.orderIndex = i;
            items.add(item);
        }
        return items;
    }
}
