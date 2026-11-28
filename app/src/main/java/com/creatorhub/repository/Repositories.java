package com.creatorhub.repository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Shared single background thread for all database writes. */
public final class Repositories {

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private Repositories() {
    }

    public static ExecutorService executor() {
        return IO;
    }

    public static void runAsync(Runnable task) {
        IO.execute(task);
    }
}
