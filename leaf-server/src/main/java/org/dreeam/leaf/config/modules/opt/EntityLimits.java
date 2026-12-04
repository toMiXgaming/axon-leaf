package org.dreeam.leaf.config.modules.opt;

import org.dreeam.leaf.config.ConfigModules;
import org.dreeam.leaf.config.EnumConfigCategory;

/**
 * AxonLeaf: limity bytów na chunk dla "farmowych" źródeł spawnu (naturalny, spawner, rozmnażanie, jajka).
 * Nie dotyka graczy, NPC, nazwanych/trwałych bytów ani spawnu z pluginów/komend.
 */
public class EntityLimits extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.PERF.getBaseKeyName() + ".entity-limits";
    }

    public static boolean enabled = true;
    public static int maxMobsPerChunk = 60;

    @Override
    public void onLoaded() {
        enabled = config.getBoolean(getBasePath() + ".enabled", enabled, config.pickStringRegionBased("""
                Limits farm-like mob spawns (natural, spawner, breeding, eggs) per chunk.
                Never affects players, named/persistent mobs or spawns from plugins and commands.""",
            """
                限制每个区块内刷怪塔式的生物生成数量."""));
        maxMobsPerChunk = config.getInt(getBasePath() + ".max-mobs-per-chunk", maxMobsPerChunk, config.pickStringRegionBased("""
                Max living entities in one chunk before further farm-like spawns are refused. 0 = unlimited.""",
            """
                单个区块内生物数量上限. 0 = 不限制."""));
    }
}
