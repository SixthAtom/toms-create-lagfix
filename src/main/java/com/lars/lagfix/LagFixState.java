package com.lars.lagfix;

import com.tom.storagemod.util.FilteredInventoryHandler;
import com.tom.storagemod.util.IProxy;
import com.tom.storagemod.util.MultiItemHandler;
import net.minecraftforge.items.IItemHandler;

public final class LagFixState {
    private static final ThreadLocal<TimeSliceTracker> ACTIVE_TRACKER = new ThreadLocal<>();

    private LagFixState() {}

    public static boolean isTomsHandler(IItemHandler inv) {
        return inv instanceof IProxy
            || inv instanceof MultiItemHandler
            || inv instanceof FilteredInventoryHandler;
    }

    public static void setActiveTracker(TimeSliceTracker tracker) {
        ACTIVE_TRACKER.set(tracker);
    }

    public static TimeSliceTracker getActiveTracker() {
        return ACTIVE_TRACKER.get();
    }

    public static void clearActiveTracker() {
        ACTIVE_TRACKER.remove();
    }
}
