package com.mycompany.simasec.Utils;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.concurrent.Task;

/**
 * Utilitas eksekusi background thread agar JavaFX Application Thread tetap responsif.
 */
public final class AsyncUtil {

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "simasec-worker");
        t.setDaemon(true);
        return t;
    });

    private AsyncUtil() {
    }

    public static <T> void runAsync(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(e -> {
            if (onSuccess != null) {
                onSuccess.accept(task.getValue());
            }
        });
        task.setOnFailed(e -> {
            if (onError != null) {
                onError.accept(task.getException());
            }
        });
        EXECUTOR.submit(task);
    }

    public static void runBg(Runnable work, Runnable onSuccess, Consumer<Throwable> onError) {
        runAsync(() -> {
            work.run();
            return null;
        }, v -> {
            if (onSuccess != null) {
                onSuccess.run();
            }
        }, onError);
    }

    public static void runUi(Runnable uiAction) {
        if (Platform.isFxApplicationThread()) {
            uiAction.run();
        } else {
            Platform.runLater(uiAction);
        }
    }
}
