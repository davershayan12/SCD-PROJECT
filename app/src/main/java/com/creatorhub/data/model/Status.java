package com.creatorhub.data.model;

/**
 * Production pipeline stages. Order matters: the status board moves projects
 * forward with {@link com.creatorhub.pattern.command.StatusTransitions}.
 */
public enum Status {
    IDEA,
    SHOOT,
    EDIT,
    PUBLISH;

    /** @return the next stage, or this stage when already at the end. */
    public Status next() {
        Status[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : this;
    }

    /** @return the previous stage, or this stage when already at the start. */
    public Status previous() {
        return ordinal() - 1 >= 0 ? values()[ordinal() - 1] : this;
    }
}
