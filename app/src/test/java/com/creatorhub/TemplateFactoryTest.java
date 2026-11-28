package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.builder.ShotListBuilder;
import com.creatorhub.pattern.factory.ProjectTemplate;
import com.creatorhub.pattern.factory.ReelsTemplate;
import com.creatorhub.pattern.factory.ShortFilmTemplate;
import com.creatorhub.pattern.factory.TemplateFactory;
import com.creatorhub.pattern.factory.YouTubeTemplate;

import org.junit.Test;

import java.util.List;

/** Factory and Builder tests (Phase 3). */
public class TemplateFactoryTest {

    @Test
    public void factoryReturnsTheRightTemplateType() {
        assertSame(YouTubeTemplate.class, TemplateFactory.create("YouTube").getClass());
        assertSame(YouTubeTemplate.class, TemplateFactory.create("youtube").getClass());
        assertSame(ReelsTemplate.class, TemplateFactory.create("Reels").getClass());
        assertSame(ShortFilmTemplate.class, TemplateFactory.create("Short film").getClass());
        assertSame(YouTubeTemplate.class, TemplateFactory.create("unknown").getClass());
        assertSame(YouTubeTemplate.class, TemplateFactory.create(null).getClass());
    }

    @Test
    public void youtubeTemplateGeneratesExpectedShots() {
        List<Shot> shots = new YouTubeTemplate().createShots(42L);
        assertEquals(6, shots.size());
        for (int i = 0; i < shots.size(); i++) {
            assertEquals(42L, shots.get(i).projectId);
            assertEquals(i, shots.get(i).orderIndex);
        }
        assertEquals("Hook: strong first 10 seconds", shots.get(0).description);
        assertTrue(shots.get(0).durationSec > 0);
    }

    @Test
    public void eachTemplateGeneratesAChecklist() {
        assertTrue(new YouTubeTemplate().createChecklist(1L).size() >= 5);
        assertTrue(new ReelsTemplate().createChecklist(1L).size() >= 3);
        assertTrue(new ShortFilmTemplate().createChecklist(1L).size() >= 4);
    }

    @Test
    public void shotListBuilderKeepsOrderAndIndex() {
        List<Shot> shots = new ShotListBuilder(7L)
                .addShot("Establishing shot", "Wide", "Exterior", 12)
                .addShot("Interview")
                .addShot("Cutaway", "Close-up", "Interior", 3)
                .build();

        assertEquals(3, shots.size());
        assertEquals(7L, shots.get(0).projectId);
        for (int i = 0; i < shots.size(); i++) {
            assertEquals(i, shots.get(i).orderIndex);
        }
        assertEquals(12, shots.get(0).durationSec);
        assertEquals(5, shots.get(1).durationSec);
    }

    @Test
    public void shotListBuilderClampsDurationToOneSecond() {
        List<Shot> shots = new ShotListBuilder(1L)
                .addShot("Flash frame", "Close-up", "Studio", 0)
                .build();
        assertEquals(1, shots.get(0).durationSec);
    }
}
