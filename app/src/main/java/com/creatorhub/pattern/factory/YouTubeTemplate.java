package com.creatorhub.pattern.factory;

import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Shot;

import java.util.ArrayList;
import java.util.List;

/** Long-form YouTube video template. */
public class YouTubeTemplate implements ProjectTemplate {

    @Override
    public String name() {
        return "YouTube";
    }

    @Override
    public List<Shot> createShots(long projectId) {
        List<Shot> shots = new ArrayList<>();
        String[] descriptions = {
                "Hook: strong first 10 seconds",
                "Channel intro",
                "Main point 1 with b-roll",
                "Main point 2 with b-roll",
                "Call to action: subscribe",
                "Outro card"};
        String[] angles = {"Medium", "Medium", "Wide", "Close-up", "Medium", "Wide"};
        int[] durations = {10, 8, 60, 60, 15, 10};
        for (int i = 0; i < descriptions.length; i++) {
            Shot shot = new Shot();
            shot.projectId = projectId;
            shot.orderIndex = i;
            shot.description = descriptions[i];
            shot.cameraAngle = angles[i];
            shot.location = "Studio";
            shot.durationSec = durations[i];
            shots.add(shot);
        }
        return shots;
    }

    @Override
    public List<ChecklistItem> createChecklist(long projectId) {
        List<ChecklistItem> items = new ArrayList<>();
        String[] labels = {"Record main footage", "Record b-roll", "Intro music", "End screen graphics",
                "Thumbnail image", "Upload permissions cleared"};
        ChecklistCategory[] categories = {ChecklistCategory.FOOTAGE, ChecklistCategory.FOOTAGE,
                ChecklistCategory.MUSIC, ChecklistCategory.GRAPHICS, ChecklistCategory.GRAPHICS,
                ChecklistCategory.PERMISSIONS};
        for (int i = 0; i < labels.length; i++) {
            ChecklistItem item = new ChecklistItem(categories[i], labels[i]);
            item.projectId = projectId;
            item.orderIndex = i;
            items.add(item);
        }
        return items;
    }
}
