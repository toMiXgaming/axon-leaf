package org.dreeam.leaf.config.modules.misc;

import org.dreeam.leaf.config.ConfigModules;
import org.dreeam.leaf.config.EnumConfigCategory;

/** AxonLeaf: automatyczny raport, co robił główny wątek podczas zbyt długiego ticka. */
public class LagReport extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.MISC.getBaseKeyName() + ".lag-report";
    }

    public static boolean enabled = true;
    public static int thresholdMs = 250;
    public static int maxFiles = 30;

    @Override
    public void onLoaded() {
        enabled = config.getBoolean(getBasePath() + ".enabled", enabled, config.pickStringRegionBased("""
                Writes a stack trace of the main thread to logs/axon-lag/ when a single tick takes too long.""",
            """
                当单个 tick 耗时过长时, 将主线程堆栈写入 logs/axon-lag/."""));
        thresholdMs = config.getInt(getBasePath() + ".threshold-ms", thresholdMs, config.pickStringRegionBased("""
                Tick duration (ms) above which a report is written.""",
            """
                超过该耗时 (毫秒) 时写入报告."""));
        maxFiles = config.getInt(getBasePath() + ".max-files", maxFiles, config.pickStringRegionBased("""
                Maximum number of report files kept; the oldest are deleted.""",
            """
                保留的报告文件最大数量, 最旧的会被删除."""));
    }
}
