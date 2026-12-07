package com.lars.lagfix;

public interface TimeSliceTracker {
    int lagfix$getCursor();
    void lagfix$setCursor(int cursor);
    boolean lagfix$isMidSweep();
    void lagfix$setMidSweep(boolean midSweep);
}
