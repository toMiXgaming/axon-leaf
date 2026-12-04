package org.dreeam.leaf.util;

import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.dreeam.leaf.config.modules.opt.EntityLimits;

/** AxonLeaf: sprawdzenie limitu bytów na chunk, wołane z ServerLevel#addEntity. */
public final class AxonEntityLimiter {

    private AxonEntityLimiter() {
    }

    /** @return true, jeśli ten byt należy odrzucić (chunk jest już pełen). */
    public static boolean shouldReject(final ServerLevel level, final Entity entity, final SpawnReason reason) {
        if (!EntityLimits.enabled || EntityLimits.maxMobsPerChunk <= 0 || reason == null) {
            return false;
        }
        if (!(entity instanceof Mob mob)) {
            return false;
        }
        switch (reason) {
            case NATURAL, SPAWNER, BREEDING, EGG, DISPENSE_EGG, TRAP, REINFORCEMENTS -> { }
            default -> {
                return false;
            }
        }
        if (mob.hasCustomName() || mob.isPersistenceRequired() || !entity.getTags().isEmpty()) {
            return false;
        }
        final ChunkEntitySlices slices = level.moonrise$getEntityLookup().getChunk(entity.chunkPosition().x, entity.chunkPosition().z);
        if (slices == null) {
            return false;
        }
        int count = 0;
        for (final Entity other : slices.getAllEntities()) {
            if (other instanceof LivingEntity && !(other instanceof net.minecraft.world.entity.player.Player)) {
                count++;
                if (count >= EntityLimits.maxMobsPerChunk) {
                    return true;
                }
            }
        }
        return false;
    }
}
