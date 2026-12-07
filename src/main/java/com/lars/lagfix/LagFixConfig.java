package com.lars.lagfix;

import net.minecraftforge.common.ForgeConfigSpec;

public final class LagFixConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue SLICE_SIZE;
    public static final ForgeConfigSpec.IntValue MAX_BACKOFF_TICKS;
    public static final ForgeConfigSpec.IntValue LEVEL_EMITTER_BUCKETS;
    public static final ForgeConfigSpec.IntValue STORAGE_TERMINAL_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FILTERED_EMPTY_SKIP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MULTI_HANDLER_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CREATE_TIME_SLICING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LEVEL_EMITTER_STAGGER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STORAGE_TERMINAL_THROTTLE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Tom's Simple Storage + Create LagFix Configuration")
         .push("general");

        ENABLE_FILTERED_EMPTY_SKIP = b
            .comment("Skip running isInFilter() on empty storage slots in FilteredInventoryHandler.")
            .define("enableFilteredEmptySkip", true);

        ENABLE_MULTI_HANDLER_CACHE = b
            .comment("Use O(1) sequential chest cache + O(log N) binary search in MultiItemHandler.")
            .define("enableMultiHandlerCache", true);

        ENABLE_CREATE_TIME_SLICING = b
            .comment("Time-slice Create ItemHelper.extract scans across ticks with slot bookmarking and backoff.")
            .define("enableCreateTimeSlicing", true);

        SLICE_SIZE = b
            .comment("Maximum number of Tom's Storage slots Create will scan per tick before bookmarking and resuming next tick.")
            .defineInRange("sliceSize", 256, 32, 4096);

        MAX_BACKOFF_TICKS = b
            .comment("Maximum backoff cooldown (in ticks) for Create chutes/funnels/packagers after a full empty network sweep.")
            .defineInRange("maxBackoffTicks", 40, 4, 200);

        ENABLE_LEVEL_EMITTER_STAGGER = b
            .comment("Stagger Tom's Storage Level Emitters across multiple ticks instead of scanning all on the same tick.")
            .define("enableLevelEmitterStagger", true);

        LEVEL_EMITTER_BUCKETS = b
            .comment("Number of 10-tick buckets to stagger Level Emitters across (4 = every 40 ticks / 2 seconds, 2 = every 1 second).")
            .defineInRange("levelEmitterBuckets", 4, 1, 20);

        ENABLE_STORAGE_TERMINAL_THROTTLE = b
            .comment("Throttle StorageTerminalBlockEntity.updateServer() while preserving wireless beacon detection ticks.")
            .define("enableStorageTerminalThrottle", true);

        STORAGE_TERMINAL_INTERVAL = b
            .comment("Tick interval for Storage Terminal server updates (default 4 = 5x/sec).")
            .defineInRange("storageTerminalInterval", 4, 1, 20);

        b.pop();
        SPEC = b.build();
    }

    private LagFixConfig() {}

    public static int getSliceSize() {
        return SPEC.isLoaded() ? SLICE_SIZE.get() : 256;
    }

    public static int getMaxBackoffTicks() {
        return SPEC.isLoaded() ? MAX_BACKOFF_TICKS.get() : 40;
    }

    public static int getLevelEmitterBuckets() {
        return SPEC.isLoaded() ? LEVEL_EMITTER_BUCKETS.get() : 4;
    }

    public static int getStorageTerminalInterval() {
        return SPEC.isLoaded() ? STORAGE_TERMINAL_INTERVAL.get() : 4;
    }

    public static boolean isFilteredEmptySkipEnabled() {
        return !SPEC.isLoaded() || ENABLE_FILTERED_EMPTY_SKIP.get();
    }

    public static boolean isMultiHandlerCacheEnabled() {
        return !SPEC.isLoaded() || ENABLE_MULTI_HANDLER_CACHE.get();
    }

    public static boolean isCreateTimeSlicingEnabled() {
        return !SPEC.isLoaded() || ENABLE_CREATE_TIME_SLICING.get();
    }

    public static boolean isLevelEmitterStaggerEnabled() {
        return !SPEC.isLoaded() || ENABLE_LEVEL_EMITTER_STAGGER.get();
    }

    public static boolean isStorageTerminalThrottleEnabled() {
        return !SPEC.isLoaded() || ENABLE_STORAGE_TERMINAL_THROTTLE.get();
    }
}
