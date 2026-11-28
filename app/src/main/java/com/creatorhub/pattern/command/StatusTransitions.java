package com.creatorhub.pattern.command;

import com.creatorhub.data.model.Status;

/**
 * Single Responsibility: all rules for moving a project between pipeline
 * stages live here, so Activities contain no business logic.
 */
public final class StatusTransitions {

    private StatusTransitions() {
    }

    /** @return the stage after {@code current}, or {@code current} at the end. */
    public static Status next(Status current) {
        if (current == null) {
            throw new IllegalArgumentException("Current stage is required");
        }
        return current.next();
    }

    /** @return true when the project can still move forward. */
    public static boolean canMoveForward(Status current) {
        return current != null && current != Status.PUBLISH;
    }

    /** @return true when the project can move backwards. */
    public static boolean canMoveBackward(Status current) {
        return current != null && current != Status.IDEA;
    }
}
