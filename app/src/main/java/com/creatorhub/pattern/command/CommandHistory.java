package com.creatorhub.pattern.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * CommandHistory: two stacks that power undo and redo for the storyboard.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /** Executes the command and clears the redo stack (standard editor rule). */
    public void execute(Command command) {
        command.execute();
        redoStack.clear();
        undoStack.push(command);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return true;
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
