package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.command.Command;
import com.creatorhub.pattern.command.CommandHistory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Command pattern tests (Phase 7): reorder and delete frames with undo/redo. */
public class CommandHistoryTest {

    /** In-memory list backend standing in for ShotViewModel, for fast tests. */
    static class ListCommand implements Command {
        final List<String> target;
        final String item;
        final int from;
        final int to;
        final boolean delete;

        ListCommand(List<String> target, String item, int from, int to, boolean delete) {
            this.target = target;
            this.item = item;
            this.from = from;
            this.to = to;
            this.delete = delete;
        }

        @Override
        public void execute() {
            if (delete) {
                target.remove(item);
            } else {
                target.remove(from);
                target.add(to, item);
            }
        }

        @Override
        public void undo() {
            if (delete) {
                target.add(from, item);
            } else {
                target.remove(to);
                target.add(from, item);
            }
        }

        @Override
        public String label() {
            return (delete ? "Delete " : "Move ") + item;
        }
    }

    @Test
    public void undoAndRedoReorder() {
        List<String> frames = new ArrayList<>(List.of("A", "B", "C"));
        CommandHistory history = new CommandHistory();

        history.execute(new ListCommand(frames, "A", 0, 2, false));
        assertEquals(List.of("B", "C", "A"), frames);

        assertTrue(history.undo());
        assertEquals(List.of("A", "B", "C"), frames);

        assertTrue(history.redo());
        assertEquals(List.of("B", "C", "A"), frames);
    }

    @Test
    public void undoRestoresDeletedFrameAtItsPosition() {
        List<String> frames = new ArrayList<>(List.of("A", "B", "C"));
        CommandHistory history = new CommandHistory();

        history.execute(new ListCommand(frames, "B", 1, 1, true));
        assertEquals(List.of("A", "C"), frames);

        assertTrue(history.undo());
        assertEquals(List.of("A", "B", "C"), frames);
        assertEquals(1, frames.indexOf("B"));
    }

    @Test
    public void newCommandClearsRedoStack() {
        List<String> frames = new ArrayList<>(List.of("A", "B"));
        CommandHistory history = new CommandHistory();

        history.execute(new ListCommand(frames, "A", 0, 1, false));
        assertTrue(history.canUndo());
        assertTrue(history.canRedo());

        assertTrue(history.undo());
        assertTrue(history.canRedo());

        history.execute(new ListCommand(frames, "A", 0, 1, false));
        assertFalse(history.canRedo());
    }

    @Test
    public void emptyHistoryCannotUndoOrRedo() {
        CommandHistory history = new CommandHistory();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
        assertFalse(history.undo());
        assertFalse(history.redo());
    }

    @Test
    public void multipleCommandsUndoInReverseOrder() {
        List<String> frames = new ArrayList<>(List.of("A", "B", "C"));
        CommandHistory history = new CommandHistory();

        history.execute(new ListCommand(frames, "A", 0, 1, false));   // B A C
        history.execute(new ListCommand(frames, "C", 2, 0, false));   // C B A
        assertEquals(List.of("C", "B", "A"), frames);

        history.undo(); // undoes the move of C
        assertEquals(List.of("B", "A", "C"), frames);

        history.undo(); // undoes the move of A
        assertEquals(List.of("A", "B", "C"), frames);
    }
}
