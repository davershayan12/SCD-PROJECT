package com.creatorhub.pattern.command;

import com.creatorhub.data.model.Shot;
import com.creatorhub.viewmodel.ShotViewModel;

/**
 * Deleting a storyboard frame; undo restores it at its old position.
 */
public class DeleteFrameCommand implements Command {

    private final ShotViewModel viewModel;
    private final Shot shot;
    private final int position;

    public DeleteFrameCommand(ShotViewModel viewModel, Shot shot, int position) {
        this.viewModel = viewModel;
        this.shot = shot;
        this.position = position;
    }

    @Override
    public void execute() {
        viewModel.delete(shot);
    }

    @Override
    public void undo() {
        viewModel.restore(shot, position);
    }

    @Override
    public String label() {
        return "Delete frame " + (position + 1);
    }
}
