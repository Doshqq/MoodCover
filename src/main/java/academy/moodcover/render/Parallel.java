package academy.moodcover.render;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** Runs independent worker tasks on a fixed thread pool and waits for all of them to finish. */
public final class Parallel {

    private Parallel() {}

    /** Runs {@code task} once per worker index {@code [0, workers)} and returns the results in index order. */
    public static <T> List<T> run(int workers, IntFunction<T> task) {
        List<Future<T>> futures = new ArrayList<>(workers);
        try (ExecutorService executor = Executors.newFixedThreadPool(workers)) {
            for (int i = 0; i < workers; i++) {
                int index = i;
                futures.add(executor.submit(() -> task.apply(index)));
            }
            List<T> results = new ArrayList<>(workers);
            for (Future<T> future : futures) {
                results.add(await(future));
            }
            return results;
        }
    }

    /** Runs {@code task} once per worker index {@code [0, workers)} for side effects only. */
    public static void runEach(int workers, IntConsumer task) {
        run(workers, index -> {
            task.accept(index);
            return null;
        });
    }

    private static <T> T await(Future<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Render worker interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Render worker failed", e.getCause());
        }
    }
}
