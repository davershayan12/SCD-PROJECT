package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.creatorhub.data.model.Status;
import com.creatorhub.pattern.command.StatusTransitions;
import com.creatorhub.pattern.builder.ProjectBuilder;
import com.creatorhub.data.model.Project;

import org.junit.Test;

/** Unit tests for the status transition logic (Phase 2). */
public class StatusTransitionsTest {

    @Test
    public void nextMovesThroughAllStages() {
        assertEquals(Status.SHOOT, StatusTransitions.next(Status.IDEA));
        assertEquals(Status.EDIT, StatusTransitions.next(Status.SHOOT));
        assertEquals(Status.PUBLISH, StatusTransitions.next(Status.EDIT));
    }

    @Test
    public void nextAtEndStaysAtPublish() {
        assertEquals(Status.PUBLISH, StatusTransitions.next(Status.PUBLISH));
    }

    @Test
    public void canMoveForwardMatchesStages() {
        assertTrue(StatusTransitions.canMoveForward(Status.IDEA));
        assertTrue(StatusTransitions.canMoveForward(Status.EDIT));
        assertFalse(StatusTransitions.canMoveForward(Status.PUBLISH));
        assertFalse(StatusTransitions.canMoveForward(null));
    }

    @Test
    public void canMoveBackwardMatchesStages() {
        assertFalse(StatusTransitions.canMoveBackward(Status.IDEA));
        assertTrue(StatusTransitions.canMoveBackward(Status.SHOOT));
        assertTrue(StatusTransitions.canMoveBackward(Status.PUBLISH));
    }

    @Test(expected = IllegalArgumentException.class)
    public void nextRejectsNull() {
        StatusTransitions.next(null);
    }

    @Test
    public void builderRejectsEmptyTitle() {
        try {
            new ProjectBuilder().title("   ").build();
            org.junit.Assert.fail("Expected an exception for a blank title");
        } catch (IllegalStateException expected) {
            // A project always needs a title.
        }
    }

    @Test
    public void builderProducesCompleteProject() {
        Project project = new ProjectBuilder()
                .title("Kitchen reel")
                .platform("Reels")
                .deadline(1_000L)
                .status(Status.SHOOT)
                .build();

        assertEquals("Kitchen reel", project.title);
        assertEquals("Reels", project.platform);
        assertEquals(1_000L, (long) project.deadline);
        assertEquals(Status.SHOOT, project.status);
    }
}
