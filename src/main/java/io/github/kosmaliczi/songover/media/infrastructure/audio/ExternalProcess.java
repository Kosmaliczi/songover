package io.github.kosmaliczi.songover.media.infrastructure.audio;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Component
class ExternalProcess {

    private static final int KILL_TIMEOUT_SECONDS = 5;
    private static final Executor OUTPUT_READER = task -> Thread.ofVirtual().name("process-output").start(task);

    Result run(String name, List<String> command, Duration timeout) {
        Process process;
        try {
            process = new ProcessBuilder(command).start();
        } catch (IOException ex) {
            throw new IllegalStateException("Could not start " + name + " at '" + command.getFirst() + "'", ex);
        }

        CompletableFuture<String> stdout = readAsync(process.getInputStream());
        CompletableFuture<String> stderr = readAsync(process.getErrorStream());
        try {
            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                kill(process);
                throw new IllegalStateException(name + " timed out after " + timeout);
            }
        } catch (InterruptedException ex) {
            kill(process);
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for " + name, ex);
        }
        return new Result(process.exitValue(), stdout.join(), stderr.join());
    }

    private void kill(Process process) {
        process.destroyForcibly();
        process.onExit()
                .completeOnTimeout(process, KILL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .join();
    }

    private CompletableFuture<String> readAsync(InputStream stream) {
        return CompletableFuture.supplyAsync(() -> {
            try (stream) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }, OUTPUT_READER);
    }

    record Result(int exitCode, String stdout, String stderr) {

        boolean failed() {
            return exitCode != 0;
        }
    }
}
