package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.iterator.FrameIterator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Iterator pattern test (Phase 7, present mode). */
public class FrameIteratorTest {

    private List<Shot> threeShots() {
        List<Shot> shots = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Shot shot = new Shot();
            shot.description = "Frame " + i;
            shots.add(shot);
        }
        return shots;
    }

    @Test
    public void stepsForwardInOrder() {
        FrameIterator iterator = new FrameIterator(threeShots());
        assertEquals(3, iterator.size());
        assertEquals("Frame 0", iterator.current().description);
        assertTrue(iterator.hasNext());
        assertEquals("Frame 1", iterator.next().description);
        assertEquals("Frame 2", iterator.next().description);
        assertFalse(iterator.hasNext());
    }

    @Test
    public void stepsBackwardInReverseOrder() {
        FrameIterator iterator = new FrameIterator(threeShots());
        iterator.next();
        iterator.next();
        assertTrue(iterator.hasPrevious());
        assertEquals("Frame 1", iterator.previous().description);
        assertEquals("Frame 0", iterator.previous().description);
        assertFalse(iterator.hasPrevious());
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void nextBeyondTheEndThrows() {
        FrameIterator iterator = new FrameIterator(threeShots());
        iterator.next();
        iterator.next();
        iterator.next();
    }

    @Test
    public void emptyListHasNoFrames() {
        FrameIterator iterator = new FrameIterator(null);
        assertEquals(0, iterator.size());
        assertFalse(iterator.hasNext());
    }
}
