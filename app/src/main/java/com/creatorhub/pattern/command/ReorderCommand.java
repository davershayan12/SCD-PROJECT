package com.creatorhub.pattern.command;

import com.creatorhub.viewmodel.ShotViewModel;

/**
 * Moving a storyboard frame; undoing moves it back.
 */
public class ReorderCommand implements Command {

    private final ShotViewModel viewModel;
    private final int from;
    private final int to;

    public ReorderCommand(ShotViewModel viewModel, int from, int to) {
        this.viewModel = viewModel;
        this.from = from;
        this.to = to;
    }

    @Override
    public void execute() {
        viewModel.reorder(from, to);
    }

    @Override
    public void undo() {
        viewModel.reorder(to, from);
    }

    @Override
    public String label() {
        return "Move frame " + (from + 1) + " to " + (to + 1);
    }
}
