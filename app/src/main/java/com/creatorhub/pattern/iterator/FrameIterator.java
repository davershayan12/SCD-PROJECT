package com.creatorhub.pattern.iterator;

import com.creatorhub.data.model.Shot;

import java.util.List;

/**
 * Iterator pattern: steps through storyboard frames in order, forwards and
 * backwards, without exposing the underlying list.
 */
public class FrameIterator {

    private final List<Shot> frames;
    private int index = 0;

    public FrameIterator(List<Shot> frames) {
        this.frames = frames == null ? java.util.Collections.<Shot>emptyList() : frames;
    }

    public boolean hasNext() {
        return index < frames.size() - 1;
    }

    public boolean hasPrevious() {
        return index > 0;
    }

    public Shot next() {
        if (!hasNext()) {
            throw new java.util.NoSuchElementException("No next frame");
        }
        return frames.get(++index);
    }

    public Shot previous() {
        if (!hasPrevious()) {
            throw new java.util.NoSuchElementException("No previous frame");
        }
        return frames.get(--index);
    }

    public Shot current() {
        if (frames.isEmpty()) {
            throw new java.util.NoSuchElementException("No frames");
        }
        return frames.get(index);
    }

    public int position() {
        return index;
    }

    public int size() {
        return frames.size();
    }
}
