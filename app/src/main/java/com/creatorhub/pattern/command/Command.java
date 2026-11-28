package com.creatorhub.pattern.command;

/** Command pattern: an undoable user action with execute() and undo(). */
public interface Command {

    void execute();

    void undo();

    /** Human-readable label for logs and the demo. */
    String label();
}
