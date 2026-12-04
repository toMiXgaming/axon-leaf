package org.dreeam.leaf.util;

import net.minecraft.server.MinecraftServer;
import org.dreeam.leaf.config.modules.misc.LagReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * AxonLeaf: wątek-obserwator. Gdy ten sam tick trwa dłużej niż próg, zapisuje stos głównego wątku
 * (maks. jeden plik na tick). Nie ingeruje w tick, tylko czyta jego stan.
 */
public final class AxonLagReporter {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static boolean started;

    private AxonLagReporter() {
    }

    public static synchronized void start(final MinecraftServer server) {
        if (started || !LagReport.enabled) {
            return;
        }
        started = true;
        final Thread watcher = new Thread(() -> run(server), "Axon Lag Reporter");
        watcher.setDaemon(true);
        watcher.start();
    }

    private static void run(final MinecraftServer server) {
        final Path dir = Path.of("logs", "axon-lag");
        int lastTick = -1;
        long tickStart = System.nanoTime();
        boolean reported = false;
        while (server.isRunning()) {
            try {
                Thread.sleep(10L);
            } catch (final InterruptedException e) {
                return;
            }
            final int tick = server.getTickCount();
            final long now = System.nanoTime();
            if (tick != lastTick) {
                lastTick = tick;
                tickStart = now;
                reported = false;
                continue;
            }
            final long elapsedMs = (now - tickStart) / 1_000_000L;
            if (!reported && elapsedMs >= LagReport.thresholdMs) {
                reported = true;
                write(dir, server.serverThread, tick, elapsedMs);
            }
        }
    }

    private static void write(final Path dir, final Thread main, final int tick, final long elapsedMs) {
        try {
            Files.createDirectories(dir);
            final StringBuilder sb = new StringBuilder();
            sb.append("AxonLeaf lag report, tick ").append(tick).append(", trwa już ").append(elapsedMs).append(" ms\n\n");
            for (final StackTraceElement e : main.getStackTrace()) {
                sb.append("  at ").append(e).append('\n');
            }
            Files.writeString(dir.resolve("lag-" + LocalDateTime.now().format(STAMP) + "-tick" + tick + ".txt"),
                sb.toString(), StandardCharsets.UTF_8);
            prune(dir);
        } catch (final IOException ignored) {
            // raport lagów nigdy nie może zepsuć serwera
        }
    }

    private static void prune(final Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            final var sorted = files.sorted(Comparator.comparing(Path::getFileName)).toList();
            for (int i = 0; i < sorted.size() - LagReport.maxFiles; i++) {
                Files.deleteIfExists(sorted.get(i));
            }
        }
    }
}
