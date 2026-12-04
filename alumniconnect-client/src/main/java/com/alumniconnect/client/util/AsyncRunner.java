package com.alumniconnect.client.util;

import javafx.application.Platform;
import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class AsyncRunner {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "alumniconnect-api-worker");
        t.setDaemon(true);
        return t;
    });

    private AsyncRunner() {}

    public static <T> void run(Callable<T> backgroundWork,
                               Consumer<T> onSuccess,
                               Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return backgroundWork.call();
            }
        };
        task.setOnSucceeded(e -> {
            if (onSuccess != null) {
                onSuccess.accept(task.getValue());
            }
        });
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            if (onError != null) {
                onError.accept(ex);
            } else {
                Platform.runLater(() -> AlertUtils.showError("Operation Failed", extractMessage(ex)));
            }
        });
        EXECUTOR.submit(task);
    }

    public static String extractMessage(Throwable ex) {
        if (ex == null) return "Unknown error";
        Throwable cur = ex;
        while (cur.getCause() != null && cur.getCause() != cur) {
            if (cur instanceof ApiException) {
                return cur.getMessage();
            }
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.getClass().getSimpleName();
    }

    public static void shutdown() {
        EXECUTOR.shutdownNow();
    }
}
