package org.dreeam.leaf.command.subcommands;

import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionDefault;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.dreeam.leaf.command.LeafCommand;
import org.dreeam.leaf.command.PermissionedLeafSubcommand;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.format.NamedTextColor.*;

/**
 * AxonLeaf: /leaf perf - szybki podgląd wydajności: TPS, MSPT, RAM, byty na świat
 * i najcięższe chunki. Uruchamiane na głównym wątku, więc bezpieczne dla Bukkit API.
 */
@DefaultQualifier(NonNull.class)
public final class PerfCommand extends PermissionedLeafSubcommand {

    public static final String LITERAL_ARGUMENT = "perf";
    public static final String PERM = LeafCommand.BASE_PERM + "." + LITERAL_ARGUMENT;
    private static final int TOP_CHUNKS = 5;

    public PerfCommand() {
        super(PERM, PermissionDefault.OP);
    }

    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        final double[] tps = Bukkit.getTPS();
        final double mspt = MinecraftServer.getServer().getAverageTickTimeNanos() / 1_000_000.0;
        final Runtime rt = Runtime.getRuntime();
        final long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        final long maxMb = rt.maxMemory() / (1024 * 1024);

        sender.sendMessage(Component.text("━━━ AxonLeaf perf ━━━", GOLD));
        sender.sendMessage(Component.text(String.format("TPS 1m/5m/15m: %.2f / %.2f / %.2f", tps[0], tps[1], tps[2]), tps[0] >= 19.0 ? GREEN : tps[0] >= 15.0 ? YELLOW : RED));
        sender.sendMessage(Component.text(String.format("MSPT (średnio): %.2f ms", mspt), mspt < 40 ? GREEN : mspt < 50 ? YELLOW : RED));
        sender.sendMessage(Component.text(String.format("RAM: %d / %d MB, graczy: %d", usedMb, maxMb, Bukkit.getOnlinePlayers().size()), GRAY));

        record ChunkCount(String world, int x, int z, int count) { }
        final List<ChunkCount> chunks = new ArrayList<>();
        for (final World world : Bukkit.getWorlds()) {
            int players = 0, living = 0, items = 0, other = 0;
            for (final Chunk chunk : world.getLoadedChunks()) {
                final Entity[] entities = chunk.getEntities();
                chunks.add(new ChunkCount(world.getName(), chunk.getX(), chunk.getZ(), entities.length));
                for (final Entity e : entities) {
                    if (e instanceof Player) players++;
                    else if (e instanceof LivingEntity) living++;
                    else if (e instanceof Item) items++;
                    else other++;
                }
            }
            sender.sendMessage(Component.text(String.format("%s: chunków %d, moby %d, itemy %d, inne %d, gracze %d",
                world.getName(), world.getLoadedChunks().length, living, items, other, players), WHITE));
        }

        chunks.sort(Comparator.comparingInt(ChunkCount::count).reversed());
        sender.sendMessage(Component.text("Najcięższe chunki (liczba bytów):", GOLD));
        for (int i = 0; i < Math.min(TOP_CHUNKS, chunks.size()); i++) {
            final ChunkCount c = chunks.get(i);
            if (c.count() == 0) break;
            sender.sendMessage(Component.text(String.format(" %s [%d, %d] -> %d (blok %d, %d)",
                c.world(), c.x(), c.z(), c.count(), c.x() * 16, c.z() * 16), GRAY));
        }
        return true;
    }
}
